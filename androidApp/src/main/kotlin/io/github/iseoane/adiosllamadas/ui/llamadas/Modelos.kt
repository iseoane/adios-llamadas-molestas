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
import io.github.iseoane.adiosllamadas.datos.OrigenSilencio
import io.github.iseoane.adiosllamadas.datos.RepositorioLlamadas
import io.github.iseoane.adiosllamadas.datos.RepositorioSilenciados
import io.github.iseoane.adiosllamadas.historial.Calendario
import io.github.iseoane.adiosllamadas.historial.Detalle
import io.github.iseoane.adiosllamadas.historial.Historial
import io.github.iseoane.adiosllamadas.historial.detalle
import io.github.iseoane.adiosllamadas.historial.historial
import io.github.iseoane.adiosllamadas.historial.numeroSilenciable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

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
) : ViewModel() {
    private val limite = guardado.getStateFlow(CLAVE_LIMITE, LLAMADAS_POR_TANDA)

    /** Nulo mientras no se ha leído. */
    val historial: StateFlow<Lectura<Historial>?> =
        combine(calendario, limite, ::Pair)
            .flatMapLatest { (dia, cuantas) -> leer { repositorio().historial(dia, cuantas) } }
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
    ) : EstadoDetalle
}

class ModeloDetalle(
    repositorio: () -> RepositorioLlamadas,
    private val silenciados: () -> RepositorioSilenciados,
    calendario: Flow<Calendario>,
    id: Long,
) : ViewModel() {
    /** Nulo mientras no se ha leído. */
    val estado: StateFlow<EstadoDetalle?> =
        combine(
            calendario,
            leer { repositorio().detalle(id) },
            leer { silenciados().activos },
        ) { dia, detalle, activos ->
            when {
                detalle !is Lectura.Hecha || activos !is Lectura.Hecha -> EstadoDetalle.NoSePuedeLeer

                detalle.valor == null -> EstadoDetalle.NoExiste

                else -> {
                    val silenciado = detalle.valor.llamada.datos.numeroSilenciable in activos.valor
                    EstadoDetalle.Cargado(dia, detalle.valor, silenciado)
                }
            }
        }.enPantalla(viewModelScope)

    /** El último cambio del silencio no se pudo guardar. */
    var sinGuardar by mutableStateOf(false)
        private set

    // Los cambios se guardan de uno en uno y en el orden en que se piden: gana el último.
    private val turno = Mutex()

    fun cambiarSilencio(
        numeroNacional: String,
        silenciar: Boolean,
    ) {
        viewModelScope.launch {
            turno.withLock {
                runCatching {
                    withContext(Dispatchers.IO) {
                        if (silenciar) {
                            val ahora = System.currentTimeMillis()
                            check(silenciados().silenciar(numeroNacional, OrigenSilencio.MANUAL, ahora))
                        } else {
                            silenciados().dejarDeSilenciar(numeroNacional)
                        }
                    }
                }.onSuccess { sinGuardar = false }
                    .onFailure {
                        // Solo el tipo del error.
                        Log.w(ETIQUETA_REGISTRO, "Fallo al cambiar el silencio: ${it.javaClass.name}")
                        sinGuardar = true
                    }
            }
        }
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
