// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.historial

import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.Motivos
import io.github.iseoane.adiosllamadas.TipoNumero
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.Direccion
import io.github.iseoane.adiosllamadas.datos.ModoAplicado
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import kotlin.test.Test
import kotlin.test.assertEquals

class LoOcurridoTest {
    private fun evento(
        resultado: ResultadoLlamada,
        modo: ModoAplicado,
        categoria: Categoria = Categoria.COMERCIAL,
        timbreMs: Long? = null,
    ) = DatosEvento(
        numeroOriginal = "400123456",
        numeroNacional = "400123456",
        tipoNumero = TipoNumero.COMERCIAL_400,
        direccion = Direccion.ENTRANTE,
        instanteMs = 0,
        timbreMs = timbreMs,
        resultado = resultado,
        modoAplicado = modo,
        puntuacion = 100,
        categoria = categoria,
        motivos = emptyList(),
    )

    @Test
    fun soloSePuedeSilenciarUnNumeroNacionalQueNoSea400() {
        val llamada = evento(ResultadoLlamada.PERDIDA, ModoAplicado.NINGUNO, Categoria.NINGUNA)

        fun de(
            tipo: TipoNumero,
            nacional: String?,
        ) = llamada.copy(tipoNumero = tipo, numeroNacional = nacional).numeroSilenciable

        assertEquals("612345678", de(TipoNumero.MOVIL, "612345678"))
        assertEquals("912345678", de(TipoNumero.GEOGRAFICO, "912345678"))
        assertEquals(null, de(TipoNumero.COMERCIAL_400, "400123456"))
        assertEquals(null, de(TipoNumero.OCULTO, null))
        assertEquals(null, de(TipoNumero.INTERNACIONAL, null))
        assertEquals(null, de(TipoNumero.DESCONOCIDO, null))
    }

    @Test
    fun elDesenlaceSaleDelResultado() {
        val desenlaces = ResultadoLlamada.entries.associateWith { evento(it, ModoAplicado.SILENCIAR).desenlace }

        assertEquals(
            mapOf(
                ResultadoLlamada.CONTESTADA to Desenlace.CONTESTADA,
                ResultadoLlamada.PERDIDA to Desenlace.NO_CONTESTADA,
                ResultadoLlamada.SILENCIADA to Desenlace.NO_SONO,
                ResultadoLlamada.RECHAZADA to Desenlace.COLGADA,
                ResultadoLlamada.DESCONOCIDO to Desenlace.SONO,
            ),
            desenlaces,
        )
    }

    @Test
    fun unSilencioDeUnNumeroMarcadoDicePorQue() {
        fun de(motivo: String) = evento(ResultadoLlamada.SILENCIADA, ModoAplicado.SILENCIAR, Categoria.NINGUNA)
            .copy(motivos = listOf(motivo))
            .actuacion

        assertEquals(Actuacion.SILENCIO_MARCADO_PUBLICIDAD, de(Motivos.SILENCIADO_PUBLICIDAD))
        assertEquals(Actuacion.SILENCIO_MARCADO_ESTAFA, de(Motivos.SILENCIADO_ESTAFA))
        assertEquals(Actuacion.SILENCIO_POR_TI, de(Motivos.SILENCIADO_A_MANO))
    }

    @Test
    fun soloSeAfirmaSiHabloCuandoSeSabe() {
        fun de(
            resultado: ResultadoLlamada,
            timbreMs: Long? = null,
            duracionMs: Long? = null,
        ) = evento(resultado, ModoAplicado.NINGUNO, timbreMs = timbreMs).copy(duracionMs = duracionMs).conversacion

        assertEquals(Conversacion.Hablada(61), de(ResultadoLlamada.CONTESTADA, duracionMs = 61_200))
        assertEquals(Conversacion.SinSaber, de(ResultadoLlamada.CONTESTADA))
        assertEquals(Conversacion.SinContestar, de(ResultadoLlamada.PERDIDA))
        assertEquals(Conversacion.SinContestar, de(ResultadoLlamada.SILENCIADA, timbreMs = 9_000))
        assertEquals(Conversacion.SinSaber, de(ResultadoLlamada.SILENCIADA))
        assertEquals(Conversacion.SinSaber, de(ResultadoLlamada.DESCONOCIDO))
    }

    @Test
    fun laActuacionSaleDelModoAplicadoYLaCategoria() {
        fun de(
            modo: ModoAplicado,
            categoria: Categoria = Categoria.COMERCIAL,
        ) = evento(ResultadoLlamada.DESCONOCIDO, modo, categoria).actuacion

        assertEquals(Actuacion.SILENCIO, de(ModoAplicado.SILENCIAR))
        assertEquals(Actuacion.SILENCIO_POR_TI, de(ModoAplicado.SILENCIAR, Categoria.NINGUNA))
        assertEquals(Actuacion.COLGO, de(ModoAplicado.RECHAZAR))
        assertEquals(Actuacion.AVISO, de(ModoAplicado.AVISAR))
        assertEquals(Actuacion.NO_PUDO_FRENAR, de(ModoAplicado.NINGUNO))
        assertEquals(Actuacion.DEJO_SONAR, de(ModoAplicado.NINGUNO, Categoria.NINGUNA))
    }

    @Test
    fun elTimbreSoloSeCuentaSiElMovilSono() {
        fun de(
            modo: ModoAplicado,
            timbreMs: Long?,
        ) = evento(ResultadoLlamada.CONTESTADA, modo, timbreMs = timbreMs).timbre

        assertEquals(Timbre.NoSono, de(ModoAplicado.SILENCIAR, 9_000))
        assertEquals(Timbre.NoSono, de(ModoAplicado.RECHAZAR, null))
        assertEquals(Timbre.SinMedir, de(ModoAplicado.AVISAR, null))
        assertEquals(Timbre.Medido(27), de(ModoAplicado.NINGUNO, 26_600))
        assertEquals(Timbre.Medido(1), de(ModoAplicado.NINGUNO, 200))
    }

    @Test
    fun elResumenSoloCuentaComoFrenadasLasSilenciadasYColgadas() {
        val porModo =
            mapOf(
                ModoAplicado.SILENCIAR to 3,
                ModoAplicado.RECHAZAR to 2,
                ModoAplicado.AVISAR to 1,
                ModoAplicado.NINGUNO to 1,
            )

        assertEquals(ResumenSemanal(frenadas = 5, sonaron = 2), resumir(porModo))
        assertEquals(ResumenSemanal(frenadas = 0, sonaron = 0), resumir(emptyMap()))
    }
}
