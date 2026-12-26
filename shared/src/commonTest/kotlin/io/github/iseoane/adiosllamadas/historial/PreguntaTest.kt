// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.historial

import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.TipoNumero
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.Direccion
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.ModoAplicado
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

private val LLAMADA = Instant.fromEpochMilliseconds(1_000_000)

class PreguntaTest {
    private fun evento(
        tipo: TipoNumero = TipoNumero.MOVIL,
        nacional: String? = "612345678",
        original: String? = nacional,
        duracionMs: Long? = 60_000,
    ) = EventoLlamada(
        1,
        DatosEvento(
            numeroOriginal = original,
            numeroNacional = nacional,
            tipoNumero = tipo,
            direccion = Direccion.ENTRANTE,
            instanteMs = LLAMADA.toEpochMilliseconds(),
            timbreMs = null,
            resultado = ResultadoLlamada.CONTESTADA,
            modoAplicado = ModoAplicado.NINGUNO,
            puntuacion = 0,
            categoria = Categoria.NINGUNA,
            motivos = emptyList(),
            duracionMs = duracionMs,
        ),
    )

    private fun preguntar(
        evento: EventoLlamada,
        ahora: Instant = LLAMADA + 1.hours,
        noSonPublicidad: Set<String> = emptySet(),
    ) = preguntaSobre(evento, respuesta = null, noSonPublicidad, ahora)

    @Test
    fun deUnDesconocidoSePreguntaQuienEraHastaUnDiaDespues() {
        val hasta = (LLAMADA + 24.hours).toEpochMilliseconds()

        assertEquals(
            Pregunta.QuienEra(null, Respuesta.entries.toSet(), contestada = true, hasta),
            preguntar(evento()),
        )
        assertEquals(
            Pregunta.QuienEra(null, emptySet(), contestada = true, hasta),
            preguntar(evento(), ahora = LLAMADA + 24.hours + 1.milliseconds),
        )
    }

    @Test
    fun sinContestarSoloSeOfreceQueEsAlguienConocido() {
        val pregunta = preguntar(evento(duracionMs = null)) as Pregunta.QuienEra

        assertEquals(setOf(Respuesta.CONOCIDO), pregunta.opciones)
        assertEquals(false, pregunta.contestada)
    }

    @Test
    fun elHistorialPreguntaPorLaContestadaMasRecienteDentroDelPlazo() {
        val reciente = evento()
        val anterior = EventoLlamada(2, reciente.datos.copy(instanteMs = reciente.datos.instanteMs - 1))

        assertEquals(reciente, llamadaPorResponder(listOf(reciente, anterior), LLAMADA + 24.hours))
        assertEquals(null, llamadaPorResponder(listOf(reciente, anterior), LLAMADA + 24.hours + 1.milliseconds))
    }

    @Test
    fun elHistorialNoPreguntaPorUnaCortaNiPorUnaSinContestarNiPorUnOculto() {
        val corta = evento(duracionMs = 4_999)
        val sinContestar = evento(duracionMs = null)
        val oculto = evento(TipoNumero.OCULTO, nacional = null, original = null)
        val contestada = evento(duracionMs = 5_000)
        val ahora = LLAMADA + 1.hours

        assertEquals(null, llamadaPorResponder(listOf(corta, sinContestar, oculto), ahora))
        assertEquals(contestada, llamadaPorResponder(listOf(corta, contestada), ahora))
    }

    @Test
    fun deUn400SePreguntaSiNoEraPublicidad() {
        val de400 = evento(TipoNumero.COMERCIAL_400, "400123456")

        assertEquals(Pregunta.Publicidad(avisado = false), preguntar(de400))
        assertEquals(Pregunta.Publicidad(avisado = true), preguntar(de400, noSonPublicidad = setOf("400123456")))
    }

    @Test
    fun deUnNumeroQueNoSePuedeReconocerNoSePreguntaNada() {
        val oculto = evento(TipoNumero.OCULTO, nacional = null, original = null)
        val sinCifras = evento(TipoNumero.DESCONOCIDO, nacional = null, original = "#")

        assertEquals(Pregunta.Ninguna, preguntar(oculto))
        assertEquals(Pregunta.Ninguna, preguntar(sinCifras))
    }

    @Test
    fun deUnExtranjeroYDeUnNumeroCortoSiSePregunta() {
        val extranjero = evento(TipoNumero.INTERNACIONAL, nacional = null, original = "+10000000000")
        val corto = evento(TipoNumero.DESCONOCIDO, nacional = null, original = "0000")

        assertEquals(true, preguntar(extranjero) is Pregunta.QuienEra)
        assertEquals(true, preguntar(corto) is Pregunta.QuienEra)
    }
}
