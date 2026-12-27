// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ayuda

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.then
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.MarcaMovil
import io.github.iseoane.adiosllamadas.ui.tema.TemaAdiosLlamadas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PantallaAyudaTest {
    @get:Rule
    val compose = createComposeRule()

    private var aperturas = 0
    private var salidas = 0

    private fun mostrar(
        marca: MarcaMovil = MarcaMovil.OTRA,
        enBienvenida: Boolean = true,
        sinAjustes: Boolean = false,
        escalaLetra: Float = 1f,
    ) = compose.setContent {
        val aparato =
            DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 640.dp)) then
                DeviceConfigurationOverride.FontScale(escalaLetra)
        DeviceConfigurationOverride(aparato) {
            TemaAdiosLlamadas {
                PantallaAyuda(marca, sinAjustes, { aperturas++ }, enBienvenida) { salidas++ }
            }
        }
    }

    private fun ver(texto: String) = compose.onNodeWithText(texto, substring = true).performScrollTo()
        .assertIsDisplayed()

    private fun noSale(texto: String) = compose.onNodeWithText(texto, substring = true).assertDoesNotExist()

    private fun arriba(texto: String) = compose.onNodeWithText(texto, substring = true).fetchSemanticsNode()
        .positionInRoot.y

    private fun pasosDe(
        marca: MarcaMovil,
        propio: String,
    ) {
        mostrar(marca)

        ver(propio)
        ver("Abrir esta app en los ajustes del móvil")
        noSale("Hecho")
    }

    @Test
    fun samsungLlevaSusPasos() = pasosDe(MarcaMovil.SAMSUNG, "Límites de uso en segundo plano")

    @Test
    fun xiaomiLlevaSusPasos() = pasosDe(MarcaMovil.XIAOMI, "después en «Permisos»")

    @Test
    fun oppoLlevaSusPasos() = pasosDe(MarcaMovil.OPPO, "Administración de batería de aplicaciones")

    @Test
    fun motorolaLlevaSusPasos() = pasosDe(MarcaMovil.MOTOROLA, "Gestionar aplicaciones en segundo plano")

    @Test
    fun honorLlevaSusPasos() = pasosDe(MarcaMovil.HONOR, "Inicio de aplicaciones")

    @Test
    fun otraMarcaLlevaLosGenerales() = pasosDe(MarcaMovil.OTRA, "Uso de batería de la aplicación")

    @Test
    fun vaPrimeroParaQueSirveLuegoLosPasosElBotonYLaSalida() {
        mostrar()

        val orden =
            listOf(
                "Evitar que el móvil pare la app",
                "ahorrar batería",
                "Pulsa el botón de abajo",
                "«Inicio automático»",
                "Abrir esta app en los ajustes del móvil",
                "Ahora no",
            ).map(::arriba)

        assertEquals(orden.sorted(), orden)
        compose.onNodeWithText("Evitar que el móvil pare la app")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
    }

    @Test
    fun elNumeroYElPasoSeLeenJuntos() {
        mostrar()

        val paso = compose.onNodeWithText("Pulsa el botón de abajo", substring = true).fetchSemanticsNode()

        assertTrue(paso.config[SemanticsProperties.Text].map { it.text }.first() == "1")
    }

    @Test
    fun alTerminarLaBienvenidaSeSaltaConAhoraNo() {
        mostrar(enBienvenida = true)

        noSale("Volver")
        ver("Ahora no").performClick()

        assertEquals(1, salidas)
    }

    @Test
    fun desdeAjustesSeVuelve() {
        mostrar(enBienvenida = false)

        noSale("Ahora no")
        ver("Volver").performClick()

        assertEquals(1, salidas)
    }

    @Test
    fun elBotonPideLosAjustesDeLaApp() {
        mostrar()

        noSale("No se han podido abrir")
        ver("Abrir esta app en los ajustes del móvil").performClick()

        assertEquals(1, aperturas)
        assertEquals(0, salidas)
    }

    @Test
    fun siNoSePuedenAbrirLosAjustesSeDice() {
        mostrar(sinAjustes = true)

        ver("No se han podido abrir los ajustes desde aquí")
    }

    @Test
    fun conLaLetraAlDobleSeLlegaATodoYLosBotonesCrecen() {
        mostrar(MarcaMovil.HONOR, escalaLetra = 2f)

        ver("Optimización de batería")
        ver("Abrir esta app en los ajustes del móvil")
        compose.onNodeWithText("Abrir esta app en los ajustes del móvil").assertHeightIsAtLeast(56.dp)
        ver("Ahora no")
        compose.onNodeWithText("Ahora no").assertHeightIsAtLeast(56.dp)
    }
}
