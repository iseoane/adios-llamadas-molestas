// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.Modo400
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
 * Filtra las llamadas entrantes: consulta la agenda y el modo, responde, avisa y guarda el evento.
 *
 * [ambito] debe vivir tanto como la app, para que el guardado no se corte al destruirse quien pide el
 * filtrado. [estaEnAgenda] puede bloquear; devuelve nulo si no puede comprobarlo. [alFallar] recibe
 * los errores de las consultas, de la respuesta, del aviso y del guardado, que no salen de aquí.
 */
@Suppress("LongParameterList") // Son sus dependencias, y las pruebas sustituyen cada una.
class FiltroLlamadas(
    private val ambito: CoroutineScope,
    private val despachadorLecturas: CoroutineDispatcher,
    private val estaEnAgenda: (String) -> Boolean?,
    private val leerModo: suspend () -> Modo400,
    private val leerAvisarDesconocidos: suspend () -> Boolean,
    private val guardar: suspend (DatosEvento) -> Long,
    private val avisador: Avisador,
    private val alFallar: (Throwable) -> Unit,
    private val plazo: Duration = PLAZO_LECTURAS,
) {
    private val decision = DecisionFiltrado()

    /**
     * Llama a [responder] exactamente una vez, al vencer el plazo si las consultas no han acabado, y
     * avisa y guarda el evento después, sin que ninguna de las dos cosas espere a la otra. Ante
     * cualquier fallo, la llamada suena.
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
        val respondida = runCatching { responder(decidida.respuesta) }.onFailure(alFallar).isSuccess
        val evento = decidida.evento ?: return@launch
        // Sin respuesta, el sistema deja sonar la llamada.
        val respuesta = if (respondida) decidida.respuesta else RespuestaFiltrado.PERMITIR
        val mostrado = async { avisar(evento, respuesta) }
        val id = runCatching { guardar(evento) }.onFailure(alFallar).getOrNull()
        val aviso = mostrado.await()
        if (aviso != null && id != null) {
            runCatching { avisador.enlazar(aviso, id) }.onFailure(alFallar)
        }
    }

    /** Pide mostrar el aviso que toque y lo devuelve; nulo si no toca ninguno o si mostrarlo falla. */
    private suspend fun avisar(
        evento: DatosEvento,
        respuesta: RespuestaFiltrado,
    ): Aviso? {
        // El ajuste solo importa en las llamadas que no son de publicidad. Si no llega a tiempo, no se
        // avisa: el aviso es para mientras suena.
        val avisarDesconocidos =
            evento.categoria != Categoria.COMERCIAL &&
                withTimeoutOrNull(plazo) { leer { leerAvisarDesconocidos() }.await() } == true
        val tipo = tipoDeAviso(evento, respuesta, avisarDesconocidos)
        val numero = formatearNumero(evento.numeroOriginal, evento.numeroNacional)
        if (tipo == null || numero == null) return null
        val aviso = Aviso(tipo, numero, evento.instanteMs)
        return runCatching { avisador.mostrar(aviso) }.onFailure(alFallar).map { aviso }.getOrNull()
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
        val lecturaModo = leer { leerModo() }

        var enAgenda: Boolean? = null
        var modo: Modo400? = null
        withTimeoutOrNull(plazo - llegada.elapsedNow()) {
            launch { enAgenda = lecturaAgenda.await() }
            launch { modo = lecturaModo.await() }
        }
        val agenda =
            when (enAgenda) {
                true -> EstadoAgenda.EN_AGENDA
                false -> EstadoAgenda.FUERA
                null -> EstadoAgenda.SIN_COMPROBAR
            }
        return decision.decidir(llamada, agenda, modo)
    }

    private fun <T> leer(lectura: suspend () -> T) = ambito.async(despachadorLecturas) {
        runCatching { lectura() }.onFailure(alFallar).getOrNull()
    }

    companion object {
        /** Deja margen bajo el segundo que Android da para responder. */
        val PLAZO_LECTURAS = 500.milliseconds
    }
}
