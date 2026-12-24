// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.historial

import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.RepositorioLlamadas
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** Lo que enseña el historial. Con [hayMas] quedan llamadas más antiguas por cargar. */
data class Historial(
    val calendario: Calendario,
    val dias: List<Dia>,
    val resumen: ResumenSemanal,
    val cargadas: Int,
    val hayMas: Boolean,
)

/** Las [limite] llamadas más recientes, agrupadas, y el resumen de la semana. */
fun RepositorioLlamadas.historial(
    calendario: Calendario,
    limite: Int,
): Flow<Historial> = combine(
    recientes(limite),
    comercialesPorModoDesde(calendario.inicioDeLaSemanaMs()),
) { llamadas, porModo ->
    Historial(
        calendario = calendario,
        dias = calendario.agruparPorDia(llamadas),
        resumen = resumir(porModo),
        cargadas = llamadas.size,
        hayMas = llamadas.size == limite,
    )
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
