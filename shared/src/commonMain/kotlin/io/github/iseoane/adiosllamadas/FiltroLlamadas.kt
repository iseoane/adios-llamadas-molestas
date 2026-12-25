// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.MarcaNumero
import io.github.iseoane.adiosllamadas.datos.Modo400
import io.github.iseoane.adiosllamadas.datos.ModoAplicado
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark

/**
 * Filtra las llamadas entrantes: consulta la agenda, el modo y las marcas del usuario, responde, avisa y
 * guarda el evento.
 *
 * [ambito] debe vivir tanto como la app, para que el guardado no se corte al destruirse quien pide el
 * filtrado. [estaEnAgenda] puede bloquear; devuelve nulo si no puede comprobarlo. [leerCopiaModo] tiene
 * que ser inmediata; si devuelve nulo, el modo se pide a [leerModo], que puede tardar. Con las marcas de
 * los números, [leerCopiaMarcas] y [leerMarcas], pasa lo mismo. [esConocido] dice si el usuario respondió
 * que lo conoce, y solo se pide después de responder. [alFallar] recibe
 * los errores de las consultas, de la respuesta, del aviso y del guardado, que no salen de aquí.
 */
@Suppress("LongParameterList") // Son sus dependencias, y las pruebas sustituyen cada una.
class FiltroLlamadas(
    private val ambito: CoroutineScope,
    private val despachadorLecturas: CoroutineDispatcher,
    private val estaEnAgenda: (String) -> Boolean?,
    private val leerCopiaModo: () -> Modo400?,
    private val leerModo: suspend () -> Modo400,
    private val leerCopiaMarcas: () -> Map<String, MarcaNumero>?,
    private val leerMarcas: suspend () -> Map<String, MarcaNumero>,
    private val leerAvisarDesconocidos: suspend () -> Boolean,
    private val esConocido: suspend (String) -> Boolean,
    private val guardar: suspend (DatosEvento) -> Long,
    private val avisador: Avisador,
    private val seguimiento: SeguimientoLlamadas,
    private val alFallar: (Throwable) -> Unit,
    private val plazo: Duration = PLAZO_LECTURAS,
) {
    private val decision = DecisionFiltrado()

    /**
     * Llama a [responder] exactamente una vez, al vencer el plazo si las consultas no han acabado, y
     * avisa y guarda el evento después, sin que ninguna de las dos cosas espere a la otra. Ante
     * cualquier fallo, la llamada suena, y si el que falla es [responder], se guarda como sonada.
     *
     * El plazo cuenta desde [llegada], así que incluye lo que se tarde en empezar a consultar.
     */
    fun filtrar(
        numeroOriginal: String?,
        instanteMs: Long,
        llegada: TimeMark,
        responder: (RespuestaFiltrado) -> Unit,
    ): Job = ambito.launch {
        val decidida =
            runCatching { decidir(numeroOriginal, instanteMs, llegada) }
                .onFailure(alFallar)
                .getOrDefault(Decision.SUENA_SIN_REGISTRO)
        // Antes de responder: el teléfono puede sonar antes de que responder vuelva.
        seguimiento.llegada(decidida.evento)
        val respondida = runCatching { responder(decidida.respuesta) }.onFailure(alFallar).isSuccess
        // Sin respuesta, el sistema deja sonar la llamada, y así se cuenta y se guarda.
        val respuesta = if (respondida) decidida.respuesta else RespuestaFiltrado.PERMITIR
        val evento = (if (respondida) decidida.evento else decidida.evento?.sinFrenar()) ?: return@launch
        if (!respondida) seguimiento.llegada(evento)
        val mostrado = async { avisar(evento, respuesta) }
        val id = runCatching { guardar(evento) }.onFailure(alFallar).getOrNull()
        id?.let { seguimiento.guardada(evento.instanteMs, it) }
        val aviso = mostrado.await()
        if (aviso != null && id != null) {
            runCatching { avisador.enlazar(aviso, id) }.onFailure(alFallar)
        }
    }

    private fun DatosEvento.sinFrenar(): DatosEvento {
        val resultado = ResultadoLlamada.DESCONOCIDO
        return copy(resultado = resultado, modoAplicado = ModoAplicado.NINGUNO)
    }

    /** Pide mostrar el aviso que toque y lo devuelve; nulo si no toca ninguno o si mostrarlo falla. */
    private suspend fun avisar(
        evento: DatosEvento,
        respuesta: RespuestaFiltrado,
    ): Aviso? {
        // El ajuste solo importa en las llamadas que suenan y no son de publicidad. Si él o la respuesta del
        // usuario no llegan a tiempo, no se avisa: el aviso es para mientras suena.
        val avisarDesconocidos =
            evento.categoria != Categoria.COMERCIAL &&
                respuesta != RespuestaFiltrado.SILENCIAR &&
                withTimeoutOrNull(plazo) { leer { avisaDeDesconocido(evento.numeroNacional) }.await() } == true
        val tipo = tipoDeAviso(evento, respuesta, avisarDesconocidos)
        val numero = formatearNumero(evento.numeroOriginal, evento.numeroNacional)
        if (tipo == null || numero == null) return null
        val aviso = Aviso(tipo, numero, evento.instanteMs)
        return runCatching { avisador.mostrar(aviso) }.onFailure(alFallar).map { aviso }.getOrNull()
    }

    private suspend fun avisaDeDesconocido(numeroNacional: String?): Boolean {
        if (!leerAvisarDesconocidos()) return false
        return numeroNacional == null || !esConocido(numeroNacional)
    }

    private suspend fun decidir(
        numeroOriginal: String?,
        instanteMs: Long,
        llegada: TimeMark,
    ): Decision {
        val numero = NormalizadorTelefono.normalizar(numeroOriginal)
        val llamada = LlamadaEntrante(numeroOriginal, numero, instanteMs)
        // Las lecturas cuelgan de [ambito] y no del plazo: una consulta bloqueada no se puede
        // cancelar, y esperarla retrasaría la respuesta.
        val lecturaAgenda = leer { numeroOriginal?.let(estaEnAgenda) }
        // En este mismo hilo y sin plazo: con el móvil ocupado, otro hilo puede tardar más en arrancar
        // que en leerla.
        var modo = runCatching(leerCopiaModo).onFailure(alFallar).getOrNull()
        val lecturaModo = if (modo == null) leer { leerModo() } else null
        // Sin número nacional no hay marca que buscar.
        val buscado = numero.nacional
        var marcas = buscado?.let { runCatching(leerCopiaMarcas).onFailure(alFallar).getOrNull() }
        val lecturaMarcas = if (buscado != null && marcas == null) leer { leerMarcas() } else null

        var enAgenda: Boolean? = null
        withTimeoutOrNull(plazo - llegada.elapsedNow()) {
            launch { enAgenda = lecturaAgenda.await() }
            lecturaModo?.let { launch { modo = it.await() } }
            lecturaMarcas?.let { launch { marcas = it.await() } }
        }
        val agenda =
            when (enAgenda) {
                true -> EstadoAgenda.EN_AGENDA
                false -> EstadoAgenda.FUERA
                null -> EstadoAgenda.SIN_COMPROBAR
            }
        return decision.decidir(llamada, agenda, modo, buscado?.let { marcas?.get(it) })
    }

    private fun <T> leer(lectura: suspend () -> T) = ambito.async(despachadorLecturas) {
        runCatching { lectura() }.onFailure(alFallar).getOrNull()
    }

    companion object {
        /** Deja margen bajo el segundo que Android da para responder. */
        val PLAZO_LECTURAS = 500.milliseconds
    }
}
