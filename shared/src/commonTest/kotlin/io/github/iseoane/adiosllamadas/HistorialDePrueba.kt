// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.Direccion
import io.github.iseoane.adiosllamadas.datos.EtiquetaUsuario
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.ModoAplicado
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import io.github.iseoane.adiosllamadas.datos.ResultadoSaliente
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.time.Instant

internal val MADRID = TimeZone.of("Europe/Madrid")

internal const val COMERCIAL = "400123456"
internal const val MOVIL = "612345678"
internal const val OTRO_MOVIL = "600000001"
internal const val TERCER_MOVIL = "600000002"
internal const val FIJO = "912345678"
internal const val OTRO_FIJO = "910000001"

/** Un miércoles a las 10:00, en horario de oficina. */
internal const val AHORA = "2026-11-04T10:00"

internal fun ms(
    hora: String,
    zona: TimeZone = MADRID,
) = LocalDateTime.parse(hora).toInstant(zona).toEpochMilliseconds()

internal fun llamada(
    numero: String = MOVIL,
    hora: String = AHORA,
) = LlamadaEntrante(numero, NormalizadorTelefono.normalizar(numero), ms(hora))

internal fun evento(
    numero: String,
    hora: String,
    resultado: ResultadoLlamada = ResultadoLlamada.PERDIDA,
    timbreMs: Long? = null,
    duracionMs: Long? = null,
): EventoLlamada {
    val normalizado = NormalizadorTelefono.normalizar(numero)
    val datos =
        DatosEvento(
            numeroOriginal = numero,
            numeroNacional = normalizado.nacional,
            tipoNumero = normalizado.tipo,
            direccion = Direccion.ENTRANTE,
            instanteMs = ms(hora),
            timbreMs = timbreMs,
            resultado = resultado,
            modoAplicado = ModoAplicado.NINGUNO,
            puntuacion = 0,
            categoria = Categoria.NINGUNA,
            motivos = emptyList(),
            duracionMs = duracionMs,
        )
    return EventoLlamada(0, datos)
}

/** Una llamada de [numero] sobre la que el usuario dijo qué pasó al devolverla. */
internal fun devuelta(
    numero: String,
    hora: String,
    resultado: ResultadoSaliente,
): EventoLlamada {
    val llamada = evento(numero, hora)
    return llamada.copy(datos = llamada.datos.copy(resultadoSaliente = resultado))
}

internal class HistorialDePrueba(
    private val eventos: List<EventoLlamada>,
    private val respuestas: Map<String, Respuesta> = emptyMap(),
    private val marcadosPorOtros: Set<String> = emptySet(),
) : ContextoRegla {
    var consultas = 0
        private set

    override val ahora = Instant.fromEpochMilliseconds(ms(AHORA))

    override fun eventosDesde(desde: Instant): List<EventoLlamada> {
        consultas++
        return eventos
            .filter { it.datos.instanteMs >= desde.toEpochMilliseconds() }
            .sortedByDescending { it.datos.instanteMs }
    }

    override fun respuestaPara(llamada: LlamadaEntrante) = respuestas[llamada.numero.nacional]?.let {
        EtiquetaUsuario(1, 1, llamada.numero.nacional, it, 0, 0, soloLocal = false)
    }

    override fun enLista(llamada: LlamadaEntrante) = llamada.numero.nacional in marcadosPorOtros
}
