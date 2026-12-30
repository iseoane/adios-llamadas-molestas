// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.EtiquetaUsuario
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.Respuesta
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class ReglaRespuestaUsuarioTest {
    private val sinOpinion = Evaluacion.SIN_OPINION

    @Test
    fun publicidadPuntuaCienComoSospechosa() {
        assertEquals(
            Evaluacion(
                100,
                listOf("Marcaste este número como publicidad"),
                Categoria.SOSPECHOSA,
                nivel = NivelAviso.ROJO,
            ),
            evaluar(Respuesta.PUBLICIDAD),
        )
    }

    @Test
    fun estafaPuntuaCienComoEstafa() {
        assertEquals(
            Evaluacion(
                100,
                listOf("Marcaste este número como posible estafa"),
                Categoria.ESTAFA,
                nivel = NivelAviso.ROJO,
            ),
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

    private fun evaluar(
        respuesta: Respuesta?,
        vararg otras: Regla,
    ): Evaluacion {
        val llamada = LlamadaEntrante("612345678", NormalizadorTelefono.normalizar("612345678"), 0)
        return MotorReglas(listOf(ReglaRespuestaUsuario, *otras)).evaluar(llamada, contexto(respuesta))
    }

    private fun contexto(respuesta: Respuesta?) = object : ContextoRegla {
        override val ahora = Instant.fromEpochMilliseconds(0)

        override fun eventosDesde(desde: Instant) = emptyList<EventoLlamada>()

        override fun enLista(llamada: LlamadaEntrante) = false

        override fun respuestaPara(llamada: LlamadaEntrante) = respuesta?.let {
            EtiquetaUsuario(1, 1, llamada.numero.nacional, it, 0, 0, soloLocal = false)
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
