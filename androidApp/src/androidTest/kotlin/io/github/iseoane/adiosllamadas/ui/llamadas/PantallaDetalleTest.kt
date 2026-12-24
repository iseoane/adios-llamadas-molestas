// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.historial.Detalle
import io.github.iseoane.adiosllamadas.ui.tema.TemaAdiosLlamadas
import org.junit.Rule
import org.junit.Test

class PantallaDetalleTest {
    @get:Rule
    val compose = createComposeRule()

    private fun mostrar(
        llamada: EventoLlamada,
        otras: List<EventoLlamada> = emptyList(),
    ) = compose.setContent {
        TemaAdiosLlamadas {
            PantallaDetalle(EstadoDetalle.Cargado(CALENDARIO, Detalle(llamada, otras)), alVolver = {})
        }
    }

    private fun ver(texto: String) {
        compose.onNode(hasScrollAction()).performScrollToNode(hasText(texto, substring = true))
        compose.onNodeWithText(texto, substring = true).assertIsDisplayed()
    }

    @Test
    fun unaDePublicidadSilenciadaDiceQueHizoYPorQueSinCuantoSono() {
        val otras =
            listOf(
                publicidad(3, "2026-12-19T17:02:00"),
                publicidad(2, "2026-12-15T10:20:00"),
                publicidad(1, "2026-12-03T09:00:00"),
            )

        mostrar(publicidad(4, "2026-12-20T10:14:00"), otras)

        compose.onNodeWithText("Volver").assertHeightIsAtLeast(56.dp)
        ver("La app silenció esta llamada: tu móvil no sonó.")
        ver("Hoy, 20 de diciembre, a las 10:14")
        ver("Empieza por 400.")
        compose.onNodeWithText("Cuánto sonó").assertDoesNotExist()
        compose.onNodeWithText("¿No era publicidad?", substring = true).assertDoesNotExist()
        ver("Este número ha llamado 4 veces")
        ver("Ayer, 17:02")
        ver("Martes, 10:20")
        ver("3 de diciembre, 9:00")
    }

    @Test
    fun unDesconocidoSinMedidaDiceQueNoEstaDisponible() {
        mostrar(desconocida(1, "2026-12-18T01:05:00"))

        ver("Este número no estaba en tus contactos. La app dejó sonar la llamada.")
        ver("Viernes, 18 de diciembre, a la 1:05")
        ver("No disponible")
        ver("No hay más llamadas de este número en la app.")
        compose.onNodeWithText("Por qué es publicidad").assertDoesNotExist()
        compose.onNodeWithText("¿Quién era?", substring = true).assertDoesNotExist()
    }

    @Test
    fun siNoSePuedeLeerLoDiceYSePuedeVolver() {
        compose.setContent {
            TemaAdiosLlamadas { PantallaDetalle(EstadoDetalle.NoSePuedeLeer, alVolver = {}) }
        }

        ver("No se han podido leer tus llamadas.")
        compose.onNodeWithText("Volver").assertIsDisplayed()
    }
}
