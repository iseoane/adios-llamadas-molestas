// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.historial

import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/** El día en curso y la zona horaria del móvil, con los que se decide qué es «hoy». */
data class Calendario(
    val hoy: LocalDate,
    val zona: TimeZone,
) {
    fun momento(instanteMs: Long): LocalDateTime = Instant.fromEpochMilliseconds(instanteMs).toLocalDateTime(zona)

    fun cercania(fecha: LocalDate): Cercania = when (fecha.daysUntil(hoy)) {
        0 -> Cercania.HOY
        1 -> Cercania.AYER
        in 2 until DIAS_DE_UNA_SEMANA -> Cercania.ESTA_SEMANA
        else -> Cercania.OTRA
    }

    /** Primer instante de la semana que acaba hoy: hoy y los seis días anteriores. */
    fun inicioDeLaSemanaMs(): Long = inicioDeLosUltimosMs(DIAS_DE_UNA_SEMANA)

    /** Primer instante de los [dias] días que acaban hoy. */
    fun inicioDeLosUltimosMs(dias: Int): Long {
        val primerDia = hoy.minus(dias - 1, DateTimeUnit.DAY)
        return primerDia.atStartOfDayIn(zona).toEpochMilliseconds()
    }
}

/** Cuánto hace de una fecha. En [ESTA_SEMANA] el día de la semana basta para identificarla. */
enum class Cercania {
    HOY,
    AYER,
    ESTA_SEMANA,
    OTRA,
}

private const val DIAS_DE_UNA_SEMANA = 7

/** Las llamadas de un mismo día. */
data class Dia(
    val fecha: LocalDate,
    val llamadas: List<EventoLlamada>,
)

/** Agrupa [llamadas], que van de la más reciente a la más antigua, sin cambiar su orden. */
fun Calendario.agruparPorDia(llamadas: List<EventoLlamada>): List<Dia> = llamadas
    .groupBy { momento(it.datos.instanteMs).date }
    .map { (fecha, delDia) -> Dia(fecha, delDia) }
