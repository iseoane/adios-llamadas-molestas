// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.bienvenida

import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.ui.PARRAFOS_DE_BLOQUEOS
import io.github.iseoane.adiosllamadas.ui.comprobarOrden
import io.github.iseoane.adiosllamadas.ui.tema.TemaAdiosLlamadas
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PantallaBienvenidaTest {
    @get:Rule
    val compose = createComposeRule()

    private val pulsados = mutableListOf<Paso>()

    private fun mostrar(
        estado: EstadoBienvenida,
        escalaLetra: Float = 1f,
    ) = compose.setContent {
        DeviceConfigurationOverride(DeviceConfigurationOverride.FontScale(escalaLetra)) {
            TemaAdiosLlamadas {
                PantallaBienvenida(estado, alPulsar = { pulsados += it }, alContinuar = {})
            }
        }
    }

    private fun todos(estado: EstadoPaso) = EstadoBienvenida(estado, estado, estado, estado)

    @Test
    fun sinNadaConcedidoCadaBotonPideSuPasoYNoSePuedeContinuar() {
        mostrar(todos(EstadoPaso.PENDIENTE))

        compose.onNodeWithText("Continuar").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithText("Activar").performScrollTo().performClick()
        val permitir = compose.onAllNodesWithText("Permitir")
        repeat(permitir.fetchSemanticsNodes().size) { permitir[it].performScrollTo().performClick() }

        assertEquals(Paso.entries, pulsados)
    }

    @Test
    fun lasZonasTactilesMidenAlMenos56Dp() {
        mostrar(todos(EstadoPaso.PENDIENTE))

        val botones = compose.onAllNodes(hasClickAction())
        val cuantos = botones.fetchSemanticsNodes().size
        assertEquals(5, cuantos)
        repeat(cuantos) { botones[it].performScrollTo().assertHeightIsAtLeast(56.dp) }
    }

    @Test
    fun conLaLetraAl200SeLlegaATodo() {
        mostrar(todos(EstadoPaso.EN_AJUSTES), escalaLetra = 2f)

        val ajustes = compose.onAllNodesWithText("Abrir ajustes")
        repeat(4) { ajustes[it].performScrollTo().assertIsDisplayed() }
        PARRAFOS_DE_BLOQUEOS.forEach {
            compose.onNodeWithText(it, substring = true).performScrollTo().assertIsDisplayed()
        }
        compose.onNodeWithText("Continuar").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("La app no envía nada por su cuenta.").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun cadaPasoSeAnunciaComoEncabezadoConSuEstado() {
        mostrar(todos(EstadoPaso.PENDIENTE).copy(filtrar = EstadoPaso.HECHO))

        fun paso(
            titulo: String,
            estado: String,
        ) = compose.onNode(isHeading() and hasText(titulo) and hasStateDescription(estado)).assertExists()

        paso("Filtrar llamadas", "Hecho")
        paso("Contactos", "Pendiente")
        paso("Avisos", "Pendiente")
        paso("Llamadas contestadas", "Pendiente")
    }

    @Test
    fun conElRolSePuedeContinuar() {
        mostrar(todos(EstadoPaso.PENDIENTE).copy(filtrar = EstadoPaso.HECHO))

        compose.onNodeWithText("Continuar").performScrollTo().assertIsEnabled()
        compose.onNodeWithText("Hecho").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun explicaLosBloqueosAjenosEnOrdenYAntesDeContinuar() {
        mostrar(todos(EstadoPaso.PENDIENTE))

        compose.comprobarOrden(PARRAFOS_DE_BLOQUEOS + "Continuar")
    }

    @Test
    fun unMovilSinRolLoDiceConPalabras() {
        mostrar(todos(EstadoPaso.PENDIENTE).copy(filtrar = EstadoPaso.NO_DISPONIBLE))

        compose.onNodeWithText("Tu móvil no permite filtrar llamadas.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Activar").assertDoesNotExist()
    }
}
