// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.ResultadoSaliente
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.TimeZone
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

private val FIN_DE_SEMANA = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)

// Horas en punto locales. La noche es lo que queda fuera de la jornada.
private const val ABRE_POR_LA_MANANA = 9
private const val CIERRA_POR_LA_MANANA = 14
private const val ABRE_POR_LA_TARDE = 16
private const val CIERRA_POR_LA_TARDE = 21
private val MANANA = ABRE_POR_LA_MANANA until CIERRA_POR_LA_MANANA
private val TARDE = ABRE_POR_LA_TARDE until CIERRA_POR_LA_TARDE
private val DIA = ABRE_POR_LA_MANANA until CIERRA_POR_LA_TARDE

/**
 * Las señales de un móvil o un fijo que no dependen de un 400, a favor y en contra. [zona] es la zona
 * horaria del móvil.
 */
class ReglaGeneral(
    private val zona: () -> TimeZone,
) : Regla {
    override val id = "general"

    override fun evaluar(
        llamada: LlamadaEntrante,
        contexto: ContextoRegla,
    ): ResultadoRegla? {
        if (!sePuntua(llamada.numero.tipo)) return null
        val delNumero = contexto.historialDe(llamada).filter { it.datos.numeroNacional == llamada.numero.nacional }
        return Puntos()
            .apply {
                horario(llamada)
                intervalos(llamada, delNumero)
                conversacionODevolucion(delNumero)
            }.resultado()
    }

    private fun Puntos.horario(llamada: LlamadaEntrante) {
        val momento = momento(llamada.instanteMs, zona())
        val finDeSemana = momento.dayOfWeek in FIN_DE_SEMANA
        if (!finDeSemana && (momento.hour in MANANA || momento.hour in TARDE)) {
            anotar(Senal.HORARIO_LABORAL, PesosCorrelacion.HORARIO_LABORAL, Motivos.HORARIO_LABORAL)
        }
        if (finDeSemana || momento.hour !in DIA) {
            anotar(Senal.NOCHE_O_FIN_DE_SEMANA, PesosCorrelacion.NOCHE_O_FIN_DE_SEMANA)
        }
    }

    // Con las dos anteriores y esta hay dos intervalos que comparar.
    private fun Puntos.intervalos(
        llamada: LlamadaEntrante,
        delNumero: List<EventoLlamada>,
    ) {
        val anteriores = delNumero.filter { it.esEntrante }.map { it.datos.instanteMs }.sorted()
        if (anteriores.size < 2) return
        val (primera, segunda) = anteriores.takeLast(2)
        val antes = segunda - primera
        val despues = llamada.instanteMs - segunda
        val tolerancia =
            min(
                PesosCorrelacion.TOLERANCIA_INTERVALOS * max(antes, despues),
                PesosCorrelacion.TOLERANCIA_MAXIMA.inWholeMilliseconds.toDouble(),
            )
        val espaciadas = min(antes, despues) >= PesosCorrelacion.INTERVALO_MINIMO.inWholeMilliseconds
        if (espaciadas && abs(antes - despues) <= tolerancia) {
            anotar(Senal.INTERVALOS_REGULARES, PesosCorrelacion.INTERVALOS_REGULARES, Motivos.INTERVALOS_REGULARES)
        }
    }

    // Una conversación, recibida o devuelta, cuenta una vez, y con ella no suman las devoluciones sin éxito.
    private fun Puntos.conversacionODevolucion(delNumero: List<EventoLlamada>) {
        val minimo = Plazos.CONVERSACION_REAL.inWholeMilliseconds
        val resultados = delNumero.map { it.datos.resultadoSaliente }.toSet()
        val conversado =
            ResultadoSaliente.CONVERSACION in resultados || delNumero.any { (it.datos.duracionMs ?: 0) > minimo }
        val sinExito = Senal.DEVOLUCION_SIN_EXITO
        when {
            conversado -> anotar(Senal.CONVERSACION_REAL, PesosCorrelacion.CONVERSACION_REAL)

            ResultadoSaliente.SIN_TONO in resultados ->
                anotar(sinExito, PesosCorrelacion.DEVOLUCION_SIN_TONO, Motivos.DEVOLUCION_SIN_TONO)

            ResultadoSaliente.SIN_RESPUESTA in resultados ->
                anotar(sinExito, PesosCorrelacion.DEVOLUCION_SIN_RESPUESTA, Motivos.DEVOLUCION_SIN_RESPUESTA)
        }
    }
}
