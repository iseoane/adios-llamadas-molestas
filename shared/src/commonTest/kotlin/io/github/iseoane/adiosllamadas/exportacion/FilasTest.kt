// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.exportacion

import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.TipoNumero
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.Direccion
import io.github.iseoane.adiosllamadas.datos.ModoAplicado
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import io.github.iseoane.adiosllamadas.historial.Calendario
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlin.test.Test
import kotlin.test.assertEquals

class FilasTest {
    private val zona = TimeZone.of("Europe/Madrid")
    private val calendario = Calendario(LocalDate(2026, 12, 26), zona)

    private fun datos(
        tipo: TipoNumero = TipoNumero.MOVIL,
        nacional: String? = "612345678",
        original: String? = nacional,
    ) = DatosEvento(
        numeroOriginal = original,
        numeroNacional = nacional,
        tipoNumero = tipo,
        direccion = Direccion.ENTRANTE,
        // Las 23:30 UTC del 25 son las 0:30 del 26 en Madrid.
        instanteMs = LocalDate(2026, 12, 26).atStartOfDayIn(zona).toEpochMilliseconds() + 30 * 60_000,
        timbreMs = 1_000,
        resultado = ResultadoLlamada.PERDIDA,
        modoAplicado = ModoAplicado.NINGUNO,
        puntuacion = 80,
        categoria = Categoria.SOSPECHOSA,
        motivos = listOf("un motivo"),
    )

    @Test
    fun cadaColumnaSaleDeLoGuardadoConLaHoraDelMovil() {
        val fila = textosDePrueba.fila(calendario, datos(), Respuesta.ESTAFA)

        assertEquals(
            listOf("2026-12-26", "00:30", "612 345 678", "MOVIL", "NO_CONTESTADA", "NINGUNO", "ESTAFA"),
            fila.celdas,
        )
    }

    @Test
    fun sinRespuestaLaColumnaQuedaVaciaYUnExtranjeroSaleComoLlego() {
        val extranjero = datos(TipoNumero.INTERNACIONAL, nacional = null, original = "+33123456789")
        val fila = textosDePrueba.fila(calendario, extranjero, null)

        assertEquals("+33123456789", fila.numero)
        assertEquals("", fila.respuesta)
    }

    @Test
    fun enUn400ElConocidoSeDiceQueNoEraPublicidad() {
        val comercial = datos(TipoNumero.COMERCIAL_400, nacional = "400123456")

        assertEquals("NO_ERA", textosDePrueba.fila(calendario, comercial, Respuesta.CONOCIDO).respuesta)
        assertEquals("CONOCIDO", textosDePrueba.fila(calendario, datos(), Respuesta.CONOCIDO).respuesta)
    }

    @Test
    fun losPeriodosCuentanDiasEnterosIncluidoHoy() {
        fun inicio(dia: LocalDate) = dia.atStartOfDayIn(zona).toEpochMilliseconds()

        assertEquals(inicio(LocalDate(2026, 12, 20)), calendario.desdeMs(PeriodoExportacion.SIETE_DIAS))
        assertEquals(inicio(LocalDate(2026, 11, 27)), calendario.desdeMs(PeriodoExportacion.TREINTA_DIAS))
        assertEquals(Long.MIN_VALUE, calendario.desdeMs(PeriodoExportacion.TODAS))
    }

    @Test
    fun conElCambioDeHoraElPeriodoTambienEmpiezaAMedianoche() {
        // El 25 de octubre de 2026 tiene 25 horas.
        val noviembre = Calendario(LocalDate(2026, 11, 2), zona)

        assertEquals(
            LocalDate(2026, 10, 4).atStartOfDayIn(zona).toEpochMilliseconds(),
            noviembre.desdeMs(PeriodoExportacion.TREINTA_DIAS),
        )
    }
}
