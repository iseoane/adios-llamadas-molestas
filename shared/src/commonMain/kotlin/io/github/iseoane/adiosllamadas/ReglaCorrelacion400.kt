// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.pow
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds

private val SIN_CONTESTAR =
    setOf(ResultadoLlamada.PERDIDA, ResultadoLlamada.SILENCIADA, ResultadoLlamada.RECHAZADA)

/**
 * Relaciona un móvil o un fijo con los 400 recientes sin contestar. Sin ninguno no opina. [zona] es la
 * zona horaria del móvil.
 */
class ReglaCorrelacion400(
    private val zona: () -> TimeZone,
) : Regla {
    override val id = "correlacion_400"

    override fun evaluar(
        llamada: LlamadaEntrante,
        contexto: ContextoRegla,
    ): ResultadoRegla? {
        // De los números que no se puntúan no se consulta el historial.
        val historial = if (sePuntua(llamada.numero.tipo)) contexto.historialDe(llamada) else emptyList()
        val desdeMs = llamada.instanteMs - Plazos.VENTANA_CORRELACION.inWholeMilliseconds
        val comerciales =
            historial
                .filter { it.esEntrante && it.datos.tipoNumero == TipoNumero.COMERCIAL_400 }
                .filter { it.datos.instanteMs >= desdeMs }
                .sinConocidos(contexto)
        val previos = comerciales.filter { it.datos.resultado in SIN_CONTESTAR }
        if (previos.isEmpty()) return null

        val primeroMs = previos.minOf { it.datos.instanteMs }
        val otrosMoviles =
            historial
                .filter { it.esEntrante && it.datos.tipoNumero == TipoNumero.MOVIL }
                .filter { it.datos.instanteMs > primeroMs && it.datos.numeroNacional != llamada.numero.nacional }
                .sinConocidos(contexto)
        val zonaActual = zona()
        return Puntos()
            .apply {
                cercania(llamada, previos.maxOf { it.datos.instanteMs }, zonaActual)
                franja(llamada, previos, zonaActual)
                timbre(llamada, historial, previos)
                parada(previos, comerciales, otrosMoviles)
                varios(otrosMoviles)
            }.resultado()
    }

    private fun Puntos.cercania(
        llamada: LlamadaEntrante,
        ultimoMs: Long,
        zona: TimeZone,
    ) {
        val pasado = (llamada.instanteMs - ultimoMs).milliseconds
        val puntos = PesosCorrelacion.CERCANIA_400 * 0.5.pow(pasado / PesosCorrelacion.VIDA_MEDIA_CERCANIA)
        val dias = momento(ultimoMs, zona).date.daysUntil(momento(llamada.instanteMs, zona).date)
        anotar(Senal.CERCANIA_400, puntos, Motivos.comercialAnterior(dias))
    }

    private fun Puntos.franja(
        llamada: LlamadaEntrante,
        previos: List<EventoLlamada>,
        zona: TimeZone,
    ) {
        fun horaDelDia(instanteMs: Long) = momento(instanteMs, zona).time.toMillisecondOfDay().toLong()

        val ahora = horaDelDia(llamada.instanteMs)
        val parecida =
            previos.any {
                val diferencia = abs(ahora - horaDelDia(it.datos.instanteMs))
                val porMedianoche = 1.days.inWholeMilliseconds - diferencia
                min(diferencia, porMedianoche) <= PesosCorrelacion.MARGEN_FRANJA.inWholeMilliseconds
            }
        if (parecida) anotar(Senal.MISMA_FRANJA, PesosCorrelacion.MISMA_FRANJA, Motivos.HORA_PARECIDA)
    }

    // Solo dicen algo del que llama los timbres que nadie cortó contestando.
    private fun Puntos.timbre(
        llamada: LlamadaEntrante,
        historial: List<EventoLlamada>,
        previos: List<EventoLlamada>,
    ) {
        fun timbres(llamadas: List<EventoLlamada>) = llamadas
            .filter { it.esEntrante && it.datos.resultado == ResultadoLlamada.PERDIDA }
            .mapNotNull { it.datos.timbreMs }

        val delNumero = timbres(historial.filter { it.datos.numeroNacional == llamada.numero.nacional })
        val de400 = timbres(previos)
        val margen = PesosCorrelacion.MARGEN_TIMBRE.inWholeMilliseconds
        if (delNumero.any { propio -> de400.any { abs(propio - it) <= margen } }) {
            anotar(Senal.MISMO_TIMBRE, PesosCorrelacion.MISMO_TIMBRE, Motivos.MISMO_TIMBRE)
        }
    }

    // Tiene que haber llamado otro móvil: que uno insista no dice que los 400 hayan dado paso a otros números.
    private fun Puntos.parada(
        previos: List<EventoLlamada>,
        comerciales: List<EventoLlamada>,
        otrosMoviles: List<EventoLlamada>,
    ) {
        val primerMovilMs = otrosMoviles.minOfOrNull { it.datos.instanteMs } ?: return
        val han400 = previos.size >= PesosCorrelacion.COMERCIALES_PARA_PARAR
        if (han400 && comerciales.none { it.datos.instanteMs > primerMovilMs }) {
            anotar(Senal.EL_400_PARA, PesosCorrelacion.EL_400_PARA, Motivos.EL_400_PARA)
        }
    }

    private fun Puntos.varios(otrosMoviles: List<EventoLlamada>) {
        val cuantos = otrosMoviles.mapNotNull { it.datos.numeroNacional }.distinct().size
        if (cuantos == 0) return
        val puntos = min(PesosCorrelacion.MAXIMO_VARIOS_MOVILES, PesosCorrelacion.POR_OTRO_MOVIL * cuantos)
        anotar(Senal.VARIOS_MOVILES, puntos, Motivos.otrosMoviles(cuantos))
    }
}
