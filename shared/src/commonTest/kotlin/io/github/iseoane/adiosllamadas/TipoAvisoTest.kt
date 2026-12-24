// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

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
}
