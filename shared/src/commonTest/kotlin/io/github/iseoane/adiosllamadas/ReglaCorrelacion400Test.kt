// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ReglaCorrelacion400Test {
    // Un 400 cuatro horas antes: solo cuenta su cercanía.
    private val comercial = evento(COMERCIAL, "2026-11-04T06:00")

    @Test
    fun sinUn400PrevioSinContestarNoOpina() {
        val sinPrevio =
            listOf(
                emptyList(),
                listOf(evento(OTRO_MOVIL, "2026-11-04T06:00")),
                listOf(evento(COMERCIAL, "2026-11-04T06:00", ResultadoLlamada.CONTESTADA)),
                listOf(evento(COMERCIAL, "2026-11-04T06:00", ResultadoLlamada.DESCONOCIDO)),
                listOf(evento(COMERCIAL, "2026-11-04T10:00")),
            )

        sinPrevio.forEach { assertNull(evaluar(it), "$it") }
    }

    @Test
    fun valenLosPerdidosSilenciadosYRechazados() {
        listOf(ResultadoLlamada.PERDIDA, ResultadoLlamada.SILENCIADA, ResultadoLlamada.RECHAZADA).forEach {
            val resultado = evaluar(listOf(evento(COMERCIAL, "2026-11-04T06:00", it)))

            assertEquals(setOf(Senal.CERCANIA_400), resultado?.senales, "$it")
        }
    }

    @Test
    fun un400QueNoEraPublicidadNoSirve() {
        val respuestas = mapOf(COMERCIAL to Respuesta.CONOCIDO)

        assertNull(evaluar(listOf(comercial), respuestas = respuestas))
    }

    @Test
    fun laVentanaEsDeSetentaYDosHorasJustas() {
        assertEquals(
            setOf(Senal.CERCANIA_400, Senal.MISMA_FRANJA),
            evaluar(listOf(evento(COMERCIAL, "2026-11-01T10:00")))?.senales,
        )
        assertNull(evaluar(listOf(evento(COMERCIAL, "2026-11-01T09:59:59"))))
    }

    @Test
    fun laCercaniaSeReduceALaMitadCadaDiaDesdeElMasReciente() {
        // 30 × 0,5^(12/24) = 21,2 y 30 × 0,5^(4/24) = 26,7.
        assertEquals(21, evaluar(listOf(evento(COMERCIAL, "2026-11-03T22:00")))?.puntuacion)
        assertEquals(27, evaluar(listOf(comercial, evento(COMERCIAL, "2026-11-03T22:00")))?.puntuacion)
        // Con la misma hora suman además los 15 de la franja: a las 24 h quedan 15 de cercanía.
        assertEquals(30, evaluar(listOf(evento(COMERCIAL, "2026-11-03T10:00")))?.puntuacion)
    }

    @Test
    fun elMotivoCuentaLosDiasRespectoALaLlamada() {
        val casos =
            mapOf(
                "2026-11-04T06:00" to "Recibiste una llamada 400 el mismo día, antes de esta llamada",
                "2026-11-03T22:00" to "Recibiste una llamada 400 el día antes de esta llamada",
                "2026-11-01T18:00" to "Recibiste una llamada 400 tres días antes de esta llamada",
            )

        casos.forEach { (hora, motivo) ->
            assertEquals(listOf(motivo), evaluar(listOf(evento(COMERCIAL, hora)))?.motivos, hora)
        }
    }

    @Test
    fun laMismaFranjaAdmiteCuarentaYCincoMinutos() {
        val dentro = listOf("2026-11-03T09:15", "2026-11-03T10:45")
        val fuera = listOf("2026-11-03T09:14:59", "2026-11-03T10:45:01")

        dentro.forEach { assertEquals(true, Senal.MISMA_FRANJA in senalesDe(it), it) }
        fuera.forEach { assertEquals(false, Senal.MISMA_FRANJA in senalesDe(it), it) }
    }

    @Test
    fun laFranjaDaLaVueltaEnMedianoche() {
        val historial = listOf(evento(COMERCIAL, "2026-11-02T23:40"))

        val resultado = evaluar(historial, llamada(hora = "2026-11-04T00:20"))

        assertEquals(true, resultado?.senales?.contains(Senal.MISMA_FRANJA))
    }

    @Test
    fun laFranjaEsLaHoraDelMovilTambienTrasElCambioDeHora() {
        // Entre las dos llamadas acaba el horario de verano: a las 12:00 en Madrid hay una hora de más en UTC.
        val historial = listOf(evento(COMERCIAL, "2026-10-24T12:00"))
        val entrante = llamada(hora = "2026-10-26T12:00")

        assertEquals(true, evaluar(historial, entrante)?.senales?.contains(Senal.MISMA_FRANJA))
        assertEquals(false, evaluar(historial, entrante, zona = TimeZone.UTC)?.senales?.contains(Senal.MISMA_FRANJA))
    }

    @Test
    fun elMismoTimbreAdmiteTresSegundos() {
        fun conTimbres(propio: Long?) = listOf(
            evento(COMERCIAL, "2026-11-04T06:00", timbreMs = 20_000),
            evento(MOVIL, "2026-11-02T18:00", timbreMs = propio),
        )

        listOf(17_000L, 23_000L).forEach {
            assertEquals(true, Senal.MISMO_TIMBRE in evaluar(conTimbres(it))!!.senales, "$it")
        }
        listOf(16_999L, 23_001L, null).forEach {
            assertEquals(false, Senal.MISMO_TIMBRE in evaluar(conTimbres(it))!!.senales, "$it")
        }
    }

    @Test
    fun soloValenTimbresQueNadieContesto() {
        val contestada =
            listOf(
                evento(COMERCIAL, "2026-11-04T06:00", timbreMs = 20_000),
                evento(MOVIL, "2026-11-02T18:00", ResultadoLlamada.CONTESTADA, timbreMs = 20_000),
            )
        val comercialSilenciado =
            listOf(
                evento(COMERCIAL, "2026-11-04T06:00", ResultadoLlamada.SILENCIADA, timbreMs = 20_000),
                evento(MOVIL, "2026-11-02T18:00", timbreMs = 20_000),
            )
        val timbreDeOtroNumero =
            listOf(
                evento(COMERCIAL, "2026-11-04T06:00", timbreMs = 20_000),
                evento(OTRO_MOVIL, "2026-11-02T18:00", timbreMs = 20_000),
            )

        listOf(contestada, comercialSilenciado, timbreDeOtroNumero).forEach {
            assertEquals(false, Senal.MISMO_TIMBRE in evaluar(it)!!.senales, "$it")
        }
    }

    @Test
    fun el400ParaCuandoHuboDosYNingunoDesdeElPrimerOtroNumero() {
        val dos = listOf(evento(COMERCIAL, "2026-11-04T05:00"), comercial)

        listOf(OTRO_MOVIL, FIJO).forEach {
            val resultado = evaluar(dos + evento(it, "2026-11-04T07:00"))!!

            assertEquals(true, Senal.EL_400_PARA in resultado.senales, it)
        }
    }

    @Test
    fun el400NoHaParado() {
        val dos = listOf(evento(COMERCIAL, "2026-11-04T05:00"), comercial)
        val movil = evento(OTRO_MOVIL, "2026-11-04T07:00")
        val casos =
            listOf(
                listOf(comercial, movil),
                // La llamada que se evalúa no cuenta como el primer otro número.
                dos,
                // Ni una llamada anterior del mismo número: puede ser un repartidor que insiste.
                dos + evento(MOVIL, "2026-11-04T07:00"),
                dos + evento(OTRO_FIJO, "2026-11-04T07:00") + evento(COMERCIAL, "2026-11-04T08:00"),
                dos + movil + evento(COMERCIAL, "2026-11-04T08:00", ResultadoLlamada.CONTESTADA),
                listOf(evento(COMERCIAL, "2026-11-04T05:00"), evento(OTRO_MOVIL, "2026-11-04T05:30"), comercial),
            )

        casos.forEach { assertEquals(false, Senal.EL_400_PARA in evaluar(it)!!.senales, "$it") }
    }

    @Test
    fun cadaOtroNumeroDistintoSumaHastaQuince() {
        // Sobre los 26,7 de cercanía.
        assertEquals(34, puntosCon(OTRO_MOVIL))
        assertEquals(34, puntosCon(OTRO_FIJO))
        assertEquals(34, puntosCon(OTRO_MOVIL, OTRO_MOVIL))
        assertEquals(34, puntosCon(OTRO_FIJO, OTRO_FIJO))
        assertEquals(42, puntosCon(OTRO_MOVIL, TERCER_MOVIL))
        assertEquals(42, puntosCon(OTRO_MOVIL, OTRO_FIJO))
        assertEquals(42, puntosCon(OTRO_MOVIL, TERCER_MOVIL, OTRO_FIJO))
    }

    @Test
    fun tampocoCuentaElFijoQueLlama() {
        val historial = listOf(comercial, evento(FIJO, "2026-11-04T07:00"))

        assertEquals(setOf(Senal.CERCANIA_400), evaluar(historial, llamada(FIJO))?.senales)
    }

    @Test
    fun noCuentanElQueLlamaLosConocidosNiLosAnterioresAl400() {
        val historial =
            listOf(
                comercial,
                evento(MOVIL, "2026-11-04T07:00"),
                evento(OTRO_MOVIL, "2026-11-04T07:00"),
                evento(OTRO_FIJO, "2026-11-04T07:00"),
                evento(TERCER_MOVIL, "2026-11-04T05:00"),
                evento(FIJO, "2026-11-04T05:00"),
            )
        val conocidos = mapOf(OTRO_MOVIL to Respuesta.CONOCIDO, OTRO_FIJO to Respuesta.CONOCIDO)

        val resultado = evaluar(historial, respuestas = conocidos)

        assertEquals(setOf(Senal.CERCANIA_400), resultado?.senales)
    }

    @Test
    fun noCuentanLosGratuitosDeTarifaEspecialExtranjerosNiOcultos() {
        val numeros = listOf("800123456", "900123456", "807123456", "+33123456789", "")

        numeros.forEach { assertEquals(27, puntosCon(it), it) }
    }

    @Test
    fun elMotivoCuentaLosOtrosNumerosSinLlamarMovilAUnFijo() {
        fun motivoCon(vararg numeros: String) = evaluar(
            listOf(comercial) + numeros.map { evento(it, "2026-11-04T07:00") },
        )!!.motivos.last()

        assertEquals("Después de una llamada 400 te llamó también otro número desconocido", motivoCon(OTRO_FIJO))
        assertEquals(
            "Después de una llamada 400 te llamaron también otros 2 números desconocidos",
            motivoCon(OTRO_MOVIL, OTRO_FIJO),
        )
    }

    @Test
    fun soloPuntuaMovilesYFijos() {
        val otros = listOf("800123456", "900123456", "807123456", "+33123456789", "400999999")

        otros.forEach { assertNull(evaluar(listOf(comercial), llamada(it)), it) }
        assertEquals(27, evaluar(listOf(comercial), llamada(FIJO))?.puntuacion)
    }

    private fun puntosCon(vararg numeros: String) = evaluar(
        listOf(comercial) + numeros.map { evento(it, "2026-11-04T07:00") },
    )!!.puntuacion

    private fun senalesDe(horaDel400: String) = evaluar(listOf(evento(COMERCIAL, horaDel400)))!!.senales

    private fun evaluar(
        historial: List<EventoLlamada>,
        entrante: LlamadaEntrante = llamada(),
        respuestas: Map<String, Respuesta> = emptyMap(),
        zona: TimeZone = MADRID,
    ) = ReglaCorrelacion400 { zona }.evaluar(entrante, HistorialDePrueba(historial, respuestas))
}
