// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.iseoane.adiosllamadas.ETIQUETA_REGISTRO
import io.github.iseoane.adiosllamadas.datos.MarcaNumero
import io.github.iseoane.adiosllamadas.datos.Modo400
import io.github.iseoane.adiosllamadas.datos.RepositorioAjustes
import io.github.iseoane.adiosllamadas.datos.RepositorioLlamadas
import io.github.iseoane.adiosllamadas.datos.RepositorioRespuestas
import io.github.iseoane.adiosllamadas.datos.RepositorioSilenciados
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoRespuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoSaliente
import io.github.iseoane.adiosllamadas.formatearNumero
import io.github.iseoane.adiosllamadas.historial.Calendario
import io.github.iseoane.adiosllamadas.historial.Detalle
import io.github.iseoane.adiosllamadas.historial.Historial
import io.github.iseoane.adiosllamadas.historial.Pregunta
import io.github.iseoane.adiosllamadas.historial.admiteDevolucion
import io.github.iseoane.adiosllamadas.historial.cuentaLaDevolucion
import io.github.iseoane.adiosllamadas.historial.detalle
import io.github.iseoane.adiosllamadas.historial.historial
import io.github.iseoane.adiosllamadas.historial.numeroSilenciable
import io.github.iseoane.adiosllamadas.historial.preguntaSobre
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.time.Clock

private const val LLAMADAS_POR_TANDA = 50
private const val CLAVE_LIMITE = "limite"

// Lo que tarda de sobra en recrearse la actividad al girar el móvil, sin volver a leer.
private const val ESPERA_SIN_PANTALLA_MS = 5_000L

/** Lo que da una lectura de la base. */
sealed interface Lectura<out T> {
    data class Hecha<T>(
        val valor: T,
    ) : Lectura<T>

    data object Fallida : Lectura<Nothing>
}

/** Conserva lo cargado mientras el historial siga en la pila, para volver a la misma posición. */
@OptIn(ExperimentalCoroutinesApi::class)
class ModeloHistorial(
    repositorio: () -> RepositorioLlamadas,
    calendario: Flow<Calendario>,
    private val guardado: SavedStateHandle,
    private val reloj: Clock = Clock.System,
) : ViewModel() {
    private val limite = guardado.getStateFlow(CLAVE_LIMITE, LLAMADAS_POR_TANDA)

    /** Nulo mientras no se ha leído. */
    val historial: StateFlow<Lectura<Historial>?> =
        combine(calendario, limite, ::Pair)
            .flatMapLatest { (dia, cuantas) -> leer { repositorio().historial(dia, cuantas, reloj) } }
            .enPantalla(viewModelScope)

    fun cargarMas() {
        val leido = historial.value as? Lectura.Hecha ?: return
        guardado[CLAVE_LIMITE] = leido.valor.cargadas + LLAMADAS_POR_TANDA
    }
}

/** Lo que se sabe de la llamada que se está viendo. */
sealed interface EstadoDetalle {
    data object NoExiste : EstadoDetalle

    data object NoSePuedeLeer : EstadoDetalle

    data class Cargado(
        val calendario: Calendario,
        val detalle: Detalle,
        val silenciado: Boolean,
        val pregunta: Pregunta,
        /** Lo que la app hace ahora con los 400. */
        val modo400: Modo400,
        /** Si se puede decir que se devolvió esta llamada. */
        val admiteDevolucion: Boolean,
        /** Si lo dicho de la devolución se tendrá en cuenta. */
        val devolucionCuenta: Boolean,
    ) : EstadoDetalle
}

/** Por qué no se ha guardado lo último que dijo el usuario. */
enum class FalloRespuesta {
    NO_SE_PUDO_GUARDAR,
    FUERA_DE_PLAZO,
}

/** De dónde salen y dónde se guardan los datos del detalle. */
class FuentesDetalle(
    val llamadas: () -> RepositorioLlamadas,
    val silenciados: () -> RepositorioSilenciados,
    val respuestas: () -> RepositorioRespuestas,
    val ajustes: () -> RepositorioAjustes,
)

private data class LlamadaVista(
    val detalle: Detalle?,
    /** Lo último que dijo el usuario de su número. */
    val marca: Respuesta?,
)

private data class Guardado(
    val llamada: LlamadaVista,
    val silenciados: Map<String, MarcaNumero>,
    val respuesta: Respuesta?,
    val noSonPublicidad: Set<String>,
    val modo400: Modo400,
)

@OptIn(ExperimentalCoroutinesApi::class)
class ModeloDetalle(
    private val fuentes: FuentesDetalle,
    calendario: Flow<Calendario>,
    private val id: Long,
    private val reloj: Clock = Clock.System,
    // Recibe el número, formateado, cuando se guarda una respuesta sobre él.
    private val alResponder: (String, Respuesta) -> Unit = { _, _ -> },
) : ViewModel() {
    // Cambia para volver a mirar el plazo sin que haya cambiado nada guardado.
    private val revision = MutableStateFlow(0)

    private val guardado =
        leer {
            combine(
                llamadaVista(),
                fuentes.silenciados().activos,
                fuentes.respuestas().respuestaDe(id),
                fuentes.respuestas().numerosQueNoSonPublicidad,
                fuentes.ajustes().modo400,
                ::Guardado,
            )
        }

    /** Nulo mientras no se ha leído. */
    val estado: StateFlow<EstadoDetalle?> =
        combine(calendario, guardado, revision) { dia, leido, _ -> dia to leido }
            .transformLatest { (dia, leido) ->
                val estado = estadoDe(dia, leido)
                emit(estado)
                // Al vencer el plazo con la pantalla delante, la pregunta deja de ofrecerse.
                val pregunta = (estado as? EstadoDetalle.Cargado)?.pregunta
                if (pregunta is Pregunta.QuienEra && pregunta.opciones.isNotEmpty()) {
                    delay(pregunta.hastaMs - reloj.now().toEpochMilliseconds() + 1)
                    emit(estadoDe(dia, leido))
                }
            }.enPantalla(viewModelScope)

    /** El último cambio del silencio no se pudo guardar. */
    var sinGuardar by mutableStateOf(false)
        private set

    /** Lo que le pasó a la última respuesta que no se guardó. */
    var falloRespuesta by mutableStateOf<FalloRespuesta?>(null)
        private set

    /** El último cambio de la devolución no se pudo guardar. */
    var sinGuardarDevolucion by mutableStateOf(false)
        private set

    // Los cambios se guardan de uno en uno y en el orden en que se piden: gana el último.
    private val turno = Mutex()

    fun cambiarSilencio(
        numeroNacional: String,
        silenciar: Boolean,
    ) = guardar(
        "cambiar el silencio",
        alEmpezar = { sinGuardar = false },
        cambio = {
            if (silenciar) {
                check(fuentes.silenciados().silenciar(numeroNacional, reloj.now().toEpochMilliseconds()))
            } else {
                fuentes.silenciados().dejarDeSilenciar(numeroNacional)
            }
        },
        alTerminar = { sinGuardar = it.isFailure },
    )

    fun responder(respuesta: Respuesta) = guardar(
        "guardar la respuesta",
        alEmpezar = { falloRespuesta = null },
        cambio = { fuentes.respuestas().responder(id, respuesta) },
        alTerminar = { resultado ->
            falloRespuesta =
                when (resultado.getOrNull()) {
                    null -> FalloRespuesta.NO_SE_PUDO_GUARDAR
                    ResultadoRespuesta.NoPermitida -> FalloRespuesta.FUERA_DE_PLAZO
                    is ResultadoRespuesta.Guardada -> null
                }
            if (falloRespuesta == FalloRespuesta.FUERA_DE_PLAZO) revision.value++
            if (falloRespuesta == null) numeroMostrado()?.let { alResponder(it, respuesta) }
        },
    )

    private fun numeroMostrado(): String? {
        val datos = (estado.value as? EstadoDetalle.Cargado)?.detalle?.llamada?.datos
        return datos?.let { formatearNumero(it.numeroOriginal, it.numeroNacional) }
    }

    fun noEraPublicidad() = guardar(
        "guardar que no era publicidad",
        alEmpezar = { falloRespuesta = null },
        cambio = { check(fuentes.respuestas().noEraPublicidad(id)) },
        alTerminar = { falloRespuesta = FalloRespuesta.NO_SE_PUDO_GUARDAR.takeIf { _ -> it.isFailure } },
    )

    fun anotarDevolucion(resultado: ResultadoSaliente?) = guardar(
        "anotar la devolución",
        alEmpezar = { sinGuardarDevolucion = false },
        cambio = { fuentes.llamadas().anotarDevolucion(id, resultado) },
        alTerminar = { sinGuardarDevolucion = it.isFailure },
    )

    // [alEmpezar] quita el fallo anterior: si sigue a la vista, parece que tampoco se ha guardado esto.
    private fun <T> guardar(
        que: String,
        alEmpezar: () -> Unit,
        cambio: suspend () -> T,
        alTerminar: (Result<T>) -> Unit,
    ) {
        alEmpezar()
        viewModelScope.launch {
            turno.withLock {
                val resultado = runCatching { withContext(Dispatchers.IO) { cambio() } }
                // Solo el tipo del error.
                resultado.onFailure { Log.w(ETIQUETA_REGISTRO, "Fallo al $que: ${it.javaClass.name}") }
                alTerminar(resultado)
            }
        }
    }

    private fun llamadaVista(): Flow<LlamadaVista> = fuentes.llamadas().detalle(id).flatMapLatest { detalle ->
        val numero = detalle?.llamada?.datos?.numeroNacional
        val marca = if (numero == null) flowOf(null) else fuentes.llamadas().marcaDe(numero)
        marca.map { LlamadaVista(detalle, it) }
    }

    private fun estadoDe(
        dia: Calendario,
        leido: Lectura<Guardado>,
    ): EstadoDetalle = when (leido) {
        Lectura.Fallida -> EstadoDetalle.NoSePuedeLeer
        is Lectura.Hecha -> cargado(dia, leido.valor) ?: EstadoDetalle.NoExiste
    }

    private fun cargado(
        dia: Calendario,
        guardado: Guardado,
    ) = guardado.llamada.detalle?.let { detalle ->
        EstadoDetalle.Cargado(
            calendario = dia,
            detalle = detalle,
            silenciado = detalle.llamada.datos.numeroSilenciable in guardado.silenciados,
            pregunta = preguntaSobre(detalle.llamada, guardado.respuesta, guardado.noSonPublicidad, reloj.now()),
            modo400 = guardado.modo400,
            admiteDevolucion = admiteDevolucion(detalle.llamada.datos, guardado.llamada.marca),
            devolucionCuenta = detalle.cuentaLaDevolucion(reloj.now()),
        )
    }
}

// La base se abre al pedir el repositorio, así que se pide fuera del hilo principal. Si no se puede
// leer, la pantalla lo dice en vez de cerrarse la app o dar el historial por vacío.
internal fun <T> leer(consulta: () -> Flow<T>): Flow<Lectura<T>> = flow { emitAll(consulta()) }
    .map<T, Lectura<T>> { Lectura.Hecha(it) }
    .flowOn(Dispatchers.IO)
    // Solo el tipo del error: su mensaje puede llevar un número.
    .catch {
        Log.w(ETIQUETA_REGISTRO, "Fallo al leer la base: ${it.javaClass.name}")
        emit(Lectura.Fallida)
    }

internal fun <T> Flow<T>.enPantalla(ambito: CoroutineScope): StateFlow<T?> {
    val mientrasSeMira = SharingStarted.WhileSubscribed(ESPERA_SIN_PANTALLA_MS)
    return stateIn(ambito, mientrasSeMira, null)
}
