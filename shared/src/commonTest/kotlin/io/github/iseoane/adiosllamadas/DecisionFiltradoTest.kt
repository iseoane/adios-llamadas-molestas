// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.Modo400
import io.github.iseoane.adiosllamadas.datos.ModoAplicado
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class DecisionFiltradoTest {
    private val decision = DecisionFiltrado()

    @Test
    fun cadaModoDecideLaRespuestaYElEventoDeUn400() {
        val esperado =
            listOf(
                Caso(
                    Modo400.SILENCIAR,
                    RespuestaFiltrado.SILENCIAR,
                    ModoAplicado.SILENCIAR,
                    ResultadoLlamada.SILENCIADA,
                ),
                Caso(Modo400.RECHAZAR, RespuestaFiltrado.COLGAR, ModoAplicado.RECHAZAR, ResultadoLlamada.RECHAZADA),
                Caso(Modo400.AVISAR, RespuestaFiltrado.PERMITIR, ModoAplicado.AVISAR, ResultadoLlamada.DESCONOCIDO),
                // Modo que no se ha podido leer.
                Caso(null, RespuestaFiltrado.PERMITIR, ModoAplicado.NINGUNO, ResultadoLlamada.DESCONOCIDO),
            )
        for (agenda in listOf(EstadoAgenda.FUERA, EstadoAgenda.SIN_COMPROBAR)) {
            for (caso in esperado) {
                val decidida = decidir("400123456", agenda, caso.modo)
                val evento = assertNotNull(decidida.evento)

                assertEquals(caso.respuesta, decidida.respuesta, "$agenda ${caso.modo}")
                assertEquals(caso.aplicado, evento.modoAplicado, "$agenda ${caso.modo}")
                assertEquals(caso.resultado, evento.resultado, "$agenda ${caso.modo}")
                assertEquals(Categoria.COMERCIAL, evento.categoria)
                assertEquals(100, evento.puntuacion)
                assertEquals(listOf(Motivos.PREFIJO_COMERCIAL), evento.motivos)
                assertNull(evento.timbreMs)
                assertEquals(INSTANTE, evento.instanteMs)
            }
        }
    }

    @Test
    fun unDesconocidoSuenaYSeRegistraSinModo() {
        for (numero in listOf("612345678", "+33123456789", "912345678")) {
            val decidida = decidir(numero, EstadoAgenda.FUERA, Modo400.RECHAZAR)
            val evento = assertNotNull(decidida.evento, numero)

            assertEquals(RespuestaFiltrado.PERMITIR, decidida.respuesta, numero)
            assertEquals(Categoria.NINGUNA, evento.categoria, numero)
            assertEquals(ModoAplicado.NINGUNO, evento.modoAplicado, numero)
            assertEquals(ResultadoLlamada.DESCONOCIDO, evento.resultado, numero)
            assertEquals(numero, evento.numeroOriginal)
        }
    }

    @Test
    fun laAgendaYElNumeroOcultoSuenanSinRegistro() {
        val casos =
            listOf(
                "612345678" to EstadoAgenda.EN_AGENDA,
                "400123456" to EstadoAgenda.EN_AGENDA,
                "612345678" to EstadoAgenda.SIN_COMPROBAR,
                null to EstadoAgenda.FUERA,
                "" to EstadoAgenda.SIN_COMPROBAR,
            )
        for ((numero, agenda) in casos) {
            assertEquals(
                Decision.SUENA_SIN_REGISTRO,
                decidir(numero, agenda, Modo400.RECHAZAR),
                "$numero $agenda",
            )
        }
    }

    private fun decidir(
        numero: String?,
        agenda: EstadoAgenda,
        modo: Modo400?,
    ) = decision.decidir(
        LlamadaEntrante(numero, NormalizadorTelefono.normalizar(numero), INSTANTE),
        agenda,
        modo,
    )

    private data class Caso(
        val modo: Modo400?,
        val respuesta: RespuestaFiltrado,
        val aplicado: ModoAplicado,
        val resultado: ResultadoLlamada,
    )

    private companion object {
        const val INSTANTE = 1_000L
    }
}
