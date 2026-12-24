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
 * Filtra las llamadas entrantes: consulta la agenda y el modo, responde y guarda el evento.
 *
 * [ambito] debe vivir tanto como la app, para que el guardado no se corte al destruirse quien pide el
 * filtrado. [estaEnAgenda] puede bloquear; devuelve nulo si no puede comprobarlo. [alFallar] recibe
 * los errores de las consultas, de la respuesta y del guardado, que no salen de aquí.
 */
@Suppress("LongParameterList") // Son sus dependencias, y las pruebas sustituyen cada una.
class FiltroLlamadas(
    private val ambito: CoroutineScope,
    private val despachadorLecturas: CoroutineDispatcher,
    private val estaEnAgenda: (String) -> Boolean?,
    private val leerModo: suspend () -> Modo400,
    private val guardar: suspend (DatosEvento) -> Unit,
    private val alFallar: (Throwable) -> Unit,
    private val plazo: Duration = PLAZO_LECTURAS,
) {
    private val decision = DecisionFiltrado()

    /**
     * Llama a [responder] exactamente una vez, al vencer el plazo si las consultas no han acabado, y
     * guarda el evento después. Ante cualquier fallo, la llamada suena.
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
        runCatching { responder(decidida.respuesta) }.onFailure(alFallar)
        decidida.evento?.let { evento -> runCatching { guardar(evento) }.onFailure(alFallar) }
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
