// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.EtiquetaUsuario
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.Respuesta
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class ReglaRespuestaUsuarioTest {
    private val sinOpinion = ResultadoRegla(0, emptyList(), Categoria.NINGUNA)

    @Test
    fun publicidadPuntuaCienComoSospechosa() {
        assertEquals(
            ResultadoRegla(100, listOf("Marcaste este número como publicidad"), Categoria.SOSPECHOSA),
            evaluar(Respuesta.PUBLICIDAD),
        )
    }

    @Test
    fun estafaPuntuaCienComoEstafa() {
        assertEquals(
            ResultadoRegla(100, listOf("Marcaste este número como posible estafa"), Categoria.ESTAFA),
            evaluar(Respuesta.ESTAFA),
        )
    }

    @Test
    fun conocidoDescartaElNumeroAunqueOtrasReglasSumen() {
        assertEquals(sinOpinion, evaluar(Respuesta.CONOCIDO, SOSPECHA))
    }

    @Test
    fun noLoSeYSinRespuestaNoInfluyen() {
        for (respuesta in listOf(Respuesta.NO_LO_SE, null)) {
            assertEquals(sinOpinion, evaluar(respuesta), "$respuesta")
            assertEquals(30, evaluar(respuesta, SOSPECHA).puntuacion, "$respuesta")
        }
    }

    @Test
    fun sinNumeroNacionalNoOpina() {
        val llamada = LlamadaEntrante(null, NumeroNormalizado(null, null, TipoNumero.INTERNACIONAL), 0)

        assertEquals(null, ReglaRespuestaUsuario.evaluar(llamada, contexto(Respuesta.PUBLICIDAD)))
    }

    private fun evaluar(
        respuesta: Respuesta?,
        vararg otras: Regla,
    ): ResultadoRegla {
        val llamada = LlamadaEntrante("612345678", NormalizadorTelefono.normalizar("612345678"), 0)
        return MotorReglas(listOf(ReglaRespuestaUsuario, *otras)).evaluar(llamada, contexto(respuesta))
    }

    private fun contexto(respuesta: Respuesta?) = object : ContextoRegla {
        override val ahora = Instant.fromEpochMilliseconds(0)

        override fun eventosDesde(desde: Instant) = emptyList<EventoLlamada>()

        override fun respuestaPara(numeroNacional: String) = respuesta?.let {
            EtiquetaUsuario(1, 1, numeroNacional, it, 0, 0, soloLocal = false)
        }
    }

    private companion object {
        val SOSPECHA =
            object : Regla {
                override val id = "sospecha"

                override fun evaluar(
                    llamada: LlamadaEntrante,
                    contexto: ContextoRegla,
                ) = ResultadoRegla(30, listOf("Sospechosa"), Categoria.SOSPECHOSA)
            }
    }
}
