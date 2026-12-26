// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import io.github.iseoane.adiosllamadas.datos.ResultadoSaliente
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ReglaGeneralTest {
    // Un miércoles a las 15:00: ni horario de oficina ni noche.
    private val mediodia = "2026-11-04T15:00"

    @Test
    fun elHorarioDeOficinaSumaDiez() {
        listOf("09:00", "13:59", "16:00", "20:59").forEach {
            val resultado = evaluar(hora = "2026-11-04T$it")

            assertEquals(10, resultado?.puntuacion, it)
            assertEquals(listOf("Llamó un día de diario, en horario de trabajo"), resultado?.motivos, it)
        }
        listOf("14:00", "15:59").forEach { assertNull(evaluar(hora = "2026-11-04T$it"), it) }
    }

    @Test
    fun laNocheYElFinDeSemanaRestanDiezUnaVezYSinMotivo() {
        // El 7 y el 8 de noviembre de 2026 son sábado y domingo.
        val horas =
            listOf("2026-11-04T08:59", "2026-11-04T21:00", "2026-11-04T00:00", "2026-11-07T10:00", "2026-11-08T23:00")

        horas.forEach {
            val resultado = evaluar(hora = it)

            assertEquals(-10, resultado?.puntuacion, it)
            assertEquals(setOf(Senal.NOCHE_O_FIN_DE_SEMANA), resultado?.senales, it)
            assertEquals(emptyList(), resultado?.motivos, it)
        }
    }

    @Test
    fun elHorarioEsElDeLaZonaDelMovil() {
        // Las 15:30 en Madrid son las 14:30 en UTC y las 09:30 en Nueva York.
        val entrante = llamada(hora = "2026-11-04T15:30")

        assertNull(ReglaGeneral { TimeZone.UTC }.evaluar(entrante, HistorialDePrueba(emptyList())))
        val enNuevaYork = ReglaGeneral { TimeZone.of("America/New_York") }
        assertEquals(10, enNuevaYork.evaluar(entrante, HistorialDePrueba(emptyList()))?.puntuacion)
    }

    @Test
    fun elDiaDelCambioDeHoraSeSigueLaHoraLocal() {
        // El 29 de marzo de 2027 es el lunes siguiente al cambio al horario de verano.
        assertEquals(10, evaluar(hora = "2027-03-29T09:00")?.puntuacion)
        assertEquals(-10, evaluar(hora = "2027-03-29T08:59")?.puntuacion)
    }

    @Test
    fun repetirAIntervalosParecidosSumaDiez() {
        // Intervalos de 85 y 100 minutos, y de 100 y 85: el límite es el 15 % del más largo.
        listOf("11:55" to "13:20", "11:55" to "13:35").forEach { (primera, segunda) ->
            val resultado = evaluar(historial = llamadasDelDia(primera, segunda))

            assertEquals(setOf(Senal.INTERVALOS_REGULARES), resultado?.senales, "$primera $segunda")
            assertEquals(10, resultado?.puntuacion)
        }
    }

    @Test
    fun sinDosAnterioresOConIntervalosDistintosNoSuma() {
        assertNull(evaluar(historial = llamadasDelDia("13:20")))
        assertNull(evaluar(historial = llamadasDelDia("11:56", "13:20")))
        assertNull(evaluar(historial = listOf("11:40", "13:20").map { evento(OTRO_MOVIL, "2026-11-04T$it") }))
    }

    @Test
    fun insistirALosPocosMinutosNoEsRegular() {
        // Las 15:00 menos dos intervalos iguales de 1, 5 y 29 minutos.
        listOf("14:58" to "14:59", "14:50" to "14:55", "14:02" to "14:31").forEach { (primera, segunda) ->
            assertNull(evaluar(historial = llamadasDelDia(primera, segunda)), "$primera $segunda")
        }
        assertEquals(10, evaluar(historial = llamadasDelDia("14:00", "14:30"))?.puntuacion)
    }

    @Test
    fun losIntervalosLargosDifierenComoMuchoCuatroHoras() {
        // Cada dos horas que se retrasa la segunda, los dos intervalos de siete días se separan cuatro.
        fun conSegunda(hora: String) = evaluar(
            historial = listOf("2026-11-11T15:00", hora).map { evento(MOVIL, it) },
            hora = "2026-11-25T15:00",
        )

        assertEquals(10, conSegunda("2026-11-18T17:00")?.puntuacion)
        assertNull(conSegunda("2026-11-18T17:01"))
    }

    @Test
    fun devolverLaLlamadaSinExitoSumaUnaVez() {
        fun puntosCon(vararg resultados: ResultadoSaliente) = evaluar(
            historial = resultados.map { devuelta(MOVIL, "2026-11-03T12:00", it) },
        )?.puntuacion

        assertEquals(10, puntosCon(ResultadoSaliente.SIN_TONO))
        assertEquals(5, puntosCon(ResultadoSaliente.SIN_RESPUESTA))
        assertEquals(10, puntosCon(ResultadoSaliente.SIN_RESPUESTA, ResultadoSaliente.SIN_TONO))
        assertNull(puntosCon(ResultadoSaliente.DESCONOCIDO))
    }

    @Test
    fun unaConversacionDeMasDeUnMinutoRestaCuarenta() {
        fun contestada(ms: Long) = listOf(
            evento(MOVIL, "2026-11-03T12:00", ResultadoLlamada.CONTESTADA, duracionMs = ms),
        )
        val alDevolverla = listOf(devuelta(MOVIL, "2026-11-03T12:00", ResultadoSaliente.CONVERSACION))

        assertNull(evaluar(historial = contestada(60_000)))
        assertEquals(-40, evaluar(historial = contestada(60_001))?.puntuacion)
        assertEquals(-40, evaluar(historial = alDevolverla)?.puntuacion)
        assertEquals(-40, evaluar(historial = alDevolverla + contestada(90_000))?.puntuacion)
    }

    @Test
    fun conUnaConversacionNoSumaLaDevolucionSinExito() {
        val sinTono = devuelta(MOVIL, "2026-11-03T12:00", ResultadoSaliente.SIN_TONO)
        val recibida = evento(MOVIL, "2026-10-31T12:00", ResultadoLlamada.CONTESTADA, duracionMs = 61_000)
        val alDevolverla = devuelta(MOVIL, "2026-10-31T12:00", ResultadoSaliente.CONVERSACION)

        listOf(recibida, alDevolverla).forEach {
            val resultado = evaluar(historial = listOf(sinTono, it))

            assertEquals(setOf(Senal.CONVERSACION_REAL), resultado?.senales)
            assertEquals(emptyList(), resultado?.motivos)
        }
    }

    @Test
    fun loDeHaceMasDeTreintaDiasNoCuenta() {
        fun sinTono(hora: String) = listOf(devuelta(MOVIL, hora, ResultadoSaliente.SIN_TONO))

        // El 25 de octubre tiene una hora más: treinta días antes de las 15:00 son las 16:00.
        assertEquals(10, evaluar(historial = sinTono("2026-10-05T16:00"))?.puntuacion)
        assertNull(evaluar(historial = sinTono("2026-10-05T15:59")))
    }

    @Test
    fun soloPuntuaMovilesYFijos() {
        val entrantes = listOf("800123456", "807123456", "+33123456789", COMERCIAL)

        entrantes.forEach {
            assertNull(ReglaGeneral { MADRID }.evaluar(llamada(it), HistorialDePrueba(emptyList())), it)
        }
    }

    private fun llamadasDelDia(vararg horas: String) = horas.map { evento(MOVIL, "2026-11-04T$it") }

    private fun evaluar(
        historial: List<EventoLlamada> = emptyList(),
        hora: String = mediodia,
    ) = ReglaGeneral { MADRID }.evaluar(llamada(hora = hora), HistorialDePrueba(historial))
}
