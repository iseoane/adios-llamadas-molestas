// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.MarcaNumero
import io.github.iseoane.adiosllamadas.datos.Modo400
import kotlin.test.Test
import kotlin.test.assertEquals

class TipoAvisoTest {
    @Test
    fun elAvisoDeUn400DiceLoQueSeRespondio() {
        val esperados =
            mapOf(
                Modo400.SILENCIAR to TipoAviso.SILENCIADA,
                Modo400.RECHAZAR to TipoAviso.COLGADA,
                Modo400.AVISAR to TipoAviso.PUBLICIDAD,
            )
        val llamada = LlamadaEntrante("400123456", NormalizadorTelefono.normalizar("400123456"), 0)

        for ((modo, tipo) in esperados) {
            val decision = DecisionFiltrado().decidir(llamada, EstadoAgenda.FUERA, modo)
            assertEquals(tipo, tipoDeAviso(decision.evento, decision.respuesta, avisarDesconocidos = false))
        }
    }

    @Test
    fun elDeUnNumeroSilenciadoNoHablaDePublicidadYSaleSinElAjuste() {
        val llamada = LlamadaEntrante("612345678", NormalizadorTelefono.normalizar("612345678"), 0)
        val decision =
            DecisionFiltrado().decidir(llamada, EstadoAgenda.FUERA, Modo400.SILENCIAR, MarcaNumero.SILENCIADO_A_MANO)

        val tipo = tipoDeAviso(decision.evento, decision.respuesta, avisarDesconocidos = false)

        assertEquals(TipoAviso.SILENCIADA_POR_TI, tipo)
    }

    @Test
    fun elDeUnNumeroMarcadoDicePorQueLoMarco() {
        val llamada = LlamadaEntrante("612345678", NormalizadorTelefono.normalizar("612345678"), 0)
        val esperados =
            mapOf(
                MarcaNumero.PUBLICIDAD to TipoAviso.SILENCIADA_MARCADA_PUBLICIDAD,
                MarcaNumero.ESTAFA to TipoAviso.SILENCIADA_MARCADA_ESTAFA,
            )

        for ((marca, esperado) in esperados) {
            val decision = DecisionFiltrado().decidir(llamada, EstadoAgenda.FUERA, Modo400.SILENCIAR, marca)

            assertEquals(esperado, tipoDeAviso(decision.evento, decision.respuesta, avisarDesconocidos = false))
        }
    }
}
