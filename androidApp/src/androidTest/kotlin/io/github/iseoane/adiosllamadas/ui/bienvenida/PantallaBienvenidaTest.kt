// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.bienvenida

import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.then
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.ui.PARRAFOS_DE_BLOQUEOS
import io.github.iseoane.adiosllamadas.ui.comprobarOrden
import io.github.iseoane.adiosllamadas.ui.tema.TemaAdiosLlamadas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private val TITULOS =
    listOf(
        "Adiós a las llamadas de publicidad",
        "Que suene tu gente",
        "Entérate de lo que frena",
        "Saber si contestaste",
        "Revisa otros bloqueos",
    )
private val BOTONES = listOf("Activar", "Permitir contactos", "Permitir avisos", "Permitir llamadas", "Empezar")

// Algo más que la pausa entre pulsaciones de la pantalla.
private const val PAUSA_MS = 1_100L

class PantallaBienvenidaTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var estado by mutableStateOf(todos(EstadoPaso.PENDIENTE))
    private val pulsados = mutableListOf<Paso>()
    private var terminadas = 0
    private val recreacion = StateRestorationTester(compose)

    private fun todos(estado: EstadoPaso) = EstadoBienvenida(estado, estado, estado, estado)

    private fun conRol() = todos(EstadoPaso.PENDIENTE).copy(filtrar = EstadoPaso.HECHO)

    private fun mostrar(
        inicial: EstadoBienvenida,
        escalaLetra: Float = 1f,
        avisar: (@Composable (PasoDeBienvenida) -> Unit)? = null,
    ) {
        estado = inicial
        recreacion.setContent {
            val pantalla = DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 640.dp))
            DeviceConfigurationOverride(pantalla then DeviceConfigurationOverride.FontScale(escalaLetra)) {
                TemaAdiosLlamadas {
                    PantallaBienvenida(
                        estado,
                        alPulsar = { pulsados += it },
                        alContinuar = { terminadas++ },
                        avisar = avisar,
                    )
                }
            }
        }
    }

    private fun pulsar(texto: String) {
        // La pausa cuenta desde que la pantalla ha cambiado, así que antes tiene que haber cambiado.
        compose.waitForIdle()
        Thread.sleep(PAUSA_MS)
        compose.onNodeWithText(texto).performScrollTo().performClick()
    }

    private fun conceder(
        inicial: EstadoBienvenida,
    ) = compose.runOnIdle { estado = inicial }

    private fun enElPaso(indice: Int) {
        compose.onNode(hasContentDescription("Paso ${indice + 1} de 5")).assertExists()
        compose.onNode(isHeading() and hasText(TITULOS[indice])).assertIsFocused()
    }

    private fun atras() = compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }

    private fun hayAtras() = compose.runOnIdle { compose.activity.onBackPressedDispatcher.hasEnabledCallbacks() }

    @Test
    fun elPrimerPasoEsObligatorio() {
        mostrar(todos(EstadoPaso.PENDIENTE))

        enElPaso(0)
        compose.onNodeWithText("Ahora no").assertDoesNotExist()
        compose.onNodeWithText("La app las silencia por ti.", substring = true).assertIsDisplayed()
        pulsar("Activar")

        assertEquals(listOf(Paso.FILTRAR), pulsados)
        enElPaso(0)
    }

    @Test
    fun alConcederSePasaSoloYAhoraNoDejaTerminarSoloConElRol() {
        mostrar(todos(EstadoPaso.PENDIENTE))

        conceder(conRol())
        enElPaso(1)
        pulsar("Permitir contactos")
        // Se niega: sigue en el paso.
        enElPaso(1)
        pulsar("Ahora no")
        enElPaso(2)
        pulsar("Permitir avisos")
        pulsar("Ahora no")
        pulsar("Permitir llamadas")
        pulsar("Ahora no")
        enElPaso(4)
        pulsar("Empezar")

        assertEquals(listOf(Paso.CONTACTOS, Paso.AVISOS, Paso.LLAMADAS), pulsados)
        assertEquals(1, terminadas)
    }

    @Test
    fun losConcedidosSeSaltan() {
        mostrar(conRol().copy(contactos = EstadoPaso.HECHO, avisos = EstadoPaso.HECHO))

        enElPaso(3)
        assertTrue(!hayAtras())
        conceder(todos(EstadoPaso.HECHO))
        enElPaso(4)
        assertTrue(!hayAtras())
    }

    @Test
    fun atrasVuelveAlPasoAnteriorSinConceder() {
        mostrar(conRol().copy(avisos = EstadoPaso.HECHO))

        enElPaso(1)
        assertTrue(!hayAtras())
        pulsar("Ahora no")
        enElPaso(3)
        pulsar("Ahora no")
        enElPaso(4)

        atras()
        enElPaso(3)
        atras()
        enElPaso(1)
        assertTrue(!hayAtras())
    }

    @Test
    fun alRecrearSeSigueEnElMismoPaso() {
        mostrar(conRol())
        pulsar("Ahora no")
        enElPaso(2)

        recreacion.emulateSavedInstanceStateRestore()

        compose.onNodeWithText(TITULOS[2]).assertIsDisplayed()
        atras()
        enElPaso(1)
    }

    @Test
    fun alRecrearNoSeMueveLoQueSeEstabaLeyendo() {
        mostrar(todos(EstadoPaso.HECHO), escalaLetra = 2f)
        enElPaso(4)
        compose.onNodeWithText("Empezar").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(TITULOS[4]).assertIsNotDisplayed()

        recreacion.emulateSavedInstanceStateRestore()

        compose.onNodeWithText("Empezar").assertIsDisplayed()
        compose.onNodeWithText(TITULOS[4]).assertIsNotDisplayed()
    }

    @Test
    fun sinElRolSeVuelveAlPrimero() {
        mostrar(conRol())
        pulsar("Ahora no")

        conceder(todos(EstadoPaso.PENDIENTE))

        enElPaso(0)
    }

    @Test
    fun dosPulsacionesSeguidasNoSaltanDosPasos() {
        mostrar(conRol())

        pulsar("Ahora no")
        compose.onNodeWithText("Ahora no").performClick()

        enElPaso(2)
    }

    @Test
    fun cadaPasoCabeEnLaPantallaConLetraNormal() {
        mostrar(todos(EstadoPaso.EN_AJUSTES))
        compose.onNodeWithText("Abrir ajustes").assertIsDisplayed()

        conceder(todos(EstadoPaso.EN_AJUSTES).copy(filtrar = EstadoPaso.HECHO))
        repeat(3) {
            compose.onNodeWithText(TITULOS[it + 1]).assertIsDisplayed()
            compose.onNodeWithText("Abrir ajustes").assertIsDisplayed()
            compose.onNodeWithText("Ahora no").assertIsDisplayed()
            pulsar("Ahora no")
        }
        PARRAFOS_DE_BLOQUEOS.forEach { compose.onNodeWithText(it, substring = true).assertIsDisplayed() }
        compose.onNodeWithText("Empezar").assertIsDisplayed()
    }

    @Test
    fun conLaLetraAl200SeLlegaATodo() {
        mostrar(conRol(), escalaLetra = 2f)

        (1..3).forEach {
            compose.onNodeWithText(BOTONES[it]).performScrollTo().assertIsDisplayed()
            pulsar("Ahora no")
        }
        PARRAFOS_DE_BLOQUEOS.forEach {
            compose.onNodeWithText(it, substring = true).performScrollTo().assertIsDisplayed()
        }
        compose.onNodeWithText("Empezar").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun lasZonasTactilesMidenAlMenos56Dp() {
        mostrar(conRol())

        (1..4).forEach { indice ->
            val botones = compose.onAllNodes(hasClickAction())
            val cuantos = botones.fetchSemanticsNodes().size
            assertEquals(if (indice == 4) 1 else 2, cuantos)
            repeat(cuantos) { botones[it].assertHeightIsAtLeast(56.dp) }
            if (indice < 4) pulsar("Ahora no")
        }
    }

    @Test
    fun explicaLosBloqueosAjenosEnOrdenYAntesDeEmpezar() {
        mostrar(todos(EstadoPaso.HECHO))

        compose.comprobarOrden(PARRAFOS_DE_BLOQUEOS + "Empezar")
    }

    @Test
    fun siSePreguntaEsElSextoPasoDetrasDeLosBloqueos() {
        mostrar(todos(EstadoPaso.HECHO), avisar = { paso ->
            paso.progreso()
            BackHandler(onBack = paso.alAtras)
            Text("Aquí se pregunta")
        })
        compose.onNode(hasContentDescription("Paso 5 de 6")).assertExists()
        compose.onNodeWithText("Empezar").assertDoesNotExist()

        pulsar("Seguir")

        compose.onNodeWithText("Aquí se pregunta").assertIsDisplayed()
        compose.onNode(hasContentDescription("Paso 6 de 6")).assertExists()
        atras()
        compose.onNode(hasContentDescription("Paso 5 de 6")).assertExists()
    }

    @Test
    fun unMovilSinRolLoDiceConPalabrasYNoDejaSeguir() {
        mostrar(todos(EstadoPaso.PENDIENTE).copy(filtrar = EstadoPaso.NO_DISPONIBLE))

        compose.onNodeWithText("Tu móvil no permite filtrar llamadas.").assertIsDisplayed()
        compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().let { assertEquals(0, it.size) }
    }
}
