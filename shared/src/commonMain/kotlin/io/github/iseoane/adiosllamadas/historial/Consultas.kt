// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.historial

import io.github.iseoane.adiosllamadas.Plazos
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.RepositorioLlamadas
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.transformLatest
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

/** Lo que enseña el historial. Con [hayMas] quedan llamadas más antiguas por cargar. */
data class Historial(
    val calendario: Calendario,
    val dias: List<Dia>,
    val resumen: ResumenSemanal,
    val cargadas: Int,
    val hayMas: Boolean,
    /** La llamada por la que se pregunta «¿Quién era?», nula si por ninguna. */
    val pendiente: EventoLlamada? = null,
)

/** Las [limite] llamadas más recientes, agrupadas, el resumen de la semana y la pregunta pendiente. */
fun RepositorioLlamadas.historial(
    calendario: Calendario,
    limite: Int,
    reloj: Clock = Clock.System,
): Flow<Historial> = combine(
    recientes(limite),
    comercialesPorModoDesde(calendario.inicioDeLaSemanaMs()),
    porResponder(reloj),
) { llamadas, porModo, pendiente ->
    Historial(
        calendario = calendario,
        dias = calendario.agruparPorDia(llamadas),
        resumen = resumir(porModo),
        cargadas = llamadas.size,
        hayMas = llamadas.size == limite,
        pendiente = pendiente,
    )
}

// Vuelve a emitir al vencer el plazo, aunque no cambie nada guardado.
@OptIn(ExperimentalCoroutinesApi::class)
private fun RepositorioLlamadas.porResponder(reloj: Clock): Flow<EventoLlamada?> = flow {
    val desde = reloj.now() - Plazos.RESPUESTA
    emitAll(sinRespuestaDesde(desde.toEpochMilliseconds()))
}.transformLatest { llamadas ->
    var pendiente = llamadaPorResponder(llamadas, reloj.now())
    emit(pendiente)
    while (pendiente != null) {
        val vence = Instant.fromEpochMilliseconds(pendiente.datos.instanteMs) + Plazos.RESPUESTA
        delay(vence - reloj.now() + 1.milliseconds)
        pendiente = llamadaPorResponder(llamadas, reloj.now())
        emit(pendiente)
    }
}

/** Una llamada y las demás de su número, de la más reciente a la más antigua. */
data class Detalle(
    val llamada: EventoLlamada,
    val otras: List<EventoLlamada>,
)

/** Emite nulo si no hay ninguna llamada con ese [id]. */
@OptIn(ExperimentalCoroutinesApi::class)
fun RepositorioLlamadas.detalle(id: Long): Flow<Detalle?> = porId(id).flatMapLatest { llamada ->
    if (llamada == null) {
        flowOf(null)
    } else {
        otrasDelMismoNumero(llamada).map { Detalle(llamada, it) }
    }
}
