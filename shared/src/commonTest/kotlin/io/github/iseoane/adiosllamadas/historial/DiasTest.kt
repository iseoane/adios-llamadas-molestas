// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.historial

import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.TipoNumero
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.Direccion
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.ModoAplicado
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals

class DiasTest {
    private val madrid = TimeZone.of("Europe/Madrid")

    private fun ms(
        momento: String,
        zona: TimeZone = madrid,
    ) = LocalDateTime.parse(momento).toInstant(zona).toEpochMilliseconds()

    private fun llamada(
        id: Long,
        momento: String,
    ) = EventoLlamada(
        id,
        DatosEvento(
            numeroOriginal = "612345678",
            numeroNacional = "612345678",
            tipoNumero = TipoNumero.MOVIL,
            direccion = Direccion.ENTRANTE,
            instanteMs = ms(momento),
            timbreMs = null,
            resultado = ResultadoLlamada.PERDIDA,
            modoAplicado = ModoAplicado.NINGUNO,
            puntuacion = 0,
            categoria = Categoria.NINGUNA,
            motivos = emptyList(),
        ),
    )

    @Test
    fun agrupaPorElDiaDeLaZonaDelMovilAUnLadoYOtroDeLaMedianoche() {
        val llamadas =
            listOf(
                llamada(3, "2026-12-24T00:00:00"),
                llamada(2, "2026-12-23T23:59:59"),
                llamada(1, "2026-12-23T00:10:00"),
            )

        val dias = Calendario(LocalDate(2026, 12, 24), madrid).agruparPorDia(llamadas)

        assertEquals(listOf(LocalDate(2026, 12, 24), LocalDate(2026, 12, 23)), dias.map { it.fecha })
        assertEquals(listOf(listOf(3L), listOf(2L, 1L)), dias.map { dia -> dia.llamadas.map { it.id } })
    }

    @Test
    fun laMismaLlamadaCaeEnOtroDiaEnOtraZona() {
        val llamadas = listOf(llamada(1, "2026-12-24T00:30:00"))

        val dias = Calendario(LocalDate(2026, 12, 23), TimeZone.of("Atlantic/Canary")).agruparPorDia(llamadas)

        assertEquals(LocalDate(2026, 12, 23), dias.single().fecha)
    }

    @Test
    fun clasificaLaCercaniaDeUnaFecha() {
        val calendario = Calendario(LocalDate(2026, 12, 24), madrid)

        fun de(dia: Int) = calendario.cercania(LocalDate(2026, 12, dia))

        assertEquals(Cercania.HOY, de(24))
        assertEquals(Cercania.AYER, de(23))
        assertEquals(Cercania.ESTA_SEMANA, de(22))
        assertEquals(Cercania.ESTA_SEMANA, de(18))
        assertEquals(Cercania.OTRA, de(17))
        // Una fecha posterior a hoy solo puede venir de un cambio de reloj: se escribe entera.
        assertEquals(Cercania.OTRA, de(25))
    }

    @Test
    fun laSemanaEmpiezaALaMedianocheDeHaceSeisDias() {
        val calendario = Calendario(LocalDate(2026, 12, 24), madrid)

        assertEquals(ms("2026-12-18T00:00:00"), calendario.inicioDeLaSemanaMs())
    }

    @Test
    fun elCambioDeHoraNoMueveElInicioDeLaSemana() {
        // El 25 de octubre de 2026 tiene 25 horas en Madrid.
        val calendario = Calendario(LocalDate(2026, 10, 28), madrid)

        assertEquals(ms("2026-10-22T00:00:00"), calendario.inicioDeLaSemanaMs())
        assertEquals(Cercania.AYER, Calendario(LocalDate(2026, 10, 26), madrid).cercania(LocalDate(2026, 10, 25)))
    }
}
