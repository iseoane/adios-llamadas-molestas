// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.avisar

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.then
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.envio.ResultadoActivar
import io.github.iseoane.adiosllamadas.ui.comprobarOrden
import io.github.iseoane.adiosllamadas.ui.tema.TemaAdiosLlamadas
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

// Algo más que la pausa entre pulsaciones de la pantalla.
private const val PAUSA_MS = 1_100L
private const val PREGUNTA = "¿Compartes con otros usuarios?"
private const val FRASE =
    "Compartiremos los números desconocidos que te llamen, para avisarles. Nunca tu nombre ni tus contactos."
private const val CODIGO = "Escribe tu código de invitación"

class PantallaAvisarTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val pedidos = mutableListOf<String?>()
    private var respuesta = CompletableDeferred<ResultadoActivar>()
    private var terminadas = 0
    private var salidas = 0
    private val recreacion = StateRestorationTester(compose)

    private val modelo =
        ModeloAvisar(
            PeticionesAvisar(
                activar = {
                    pedidos += it
                    respuesta.await()
                },
                desactivar = {},
                borrados = { 0 },
            ),
            ambito = CoroutineScope(Dispatchers.Main.immediate),
            alDecidir = {},
            alFallar = {},
        )

    private fun mostrar(escalaLetra: Float = 1f) = recreacion.setContent {
        val pantalla = DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 640.dp))
        DeviceConfigurationOverride(pantalla then DeviceConfigurationOverride.FontScale(escalaLetra)) {
            TemaAdiosLlamadas {
                val marco =
                    MarcoAvisar(R.string.empezar, alTerminar = { terminadas++ }, alAtras = { salidas++ })
                PantallaAvisar(modelo, marco)
            }
        }
    }

    private fun pulsar(texto: String) {
        compose.waitForIdle()
        Thread.sleep(PAUSA_MS)
        compose.onNodeWithText(texto).performScrollTo().performClick()
    }

    private fun contestar(resultado: ResultadoActivar) = compose.runOnIdle {
        val pendiente = respuesta
        respuesta = CompletableDeferred()
        pendiente.complete(resultado)
    }

    private fun conTitulo(texto: String) = compose.onNode(isHeading() and hasText(texto)).assertIsFocused()

    private fun atras() = compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }

    private fun pedirCodigo() {
        pulsar("Sí, compartir")
        contestar(ResultadoActivar.HACE_FALTA_CODIGO)
        conTitulo(CODIGO)
    }

    @Test
    fun laPreguntaCabeEnteraConSuOrdenYSinOpcionElegida() {
        mostrar()

        conTitulo(PREGUNTA)
        val textos = listOf(PREGUNTA, FRASE, "Qué se comparte", "Sí, compartir", "Ahora no")
        textos.forEach { compose.onNodeWithText(it).assertIsDisplayed() }
        compose.comprobarOrden(textos)
        val si = compose.onNodeWithText("Sí, compartir").getUnclippedBoundsInRoot()
        val no = compose.onNodeWithText("Ahora no").getUnclippedBoundsInRoot()
        assertEquals(si.right - si.left, no.right - no.left)
        assertEquals(si.bottom - si.top, no.bottom - no.top)
        val botones = compose.onAllNodes(hasClickAction())
        repeat(botones.fetchSemanticsNodes().size) { botones[it].assertHeightIsAtLeast(56.dp) }
        assertEquals(emptyList<String?>(), pedidos)
    }

    @Test
    fun queSeComparteCuentaLoQueSiYLoQueNuncaYVuelveALaPregunta() {
        mostrar()
        pulsar("Qué se comparte")

        conTitulo("Qué se comparte")
        compose.comprobarOrden(
            listOf(
                "Se comparte",
                "El número, el día y la hora",
                "Cuánto sonó y si hablaste poco o mucho",
                "Si parecía publicidad o estafa",
                "Nunca",
                "Tu nombre ni tu número",
                "Tus contactos",
            ),
        )
        pulsar("Volver")

        conTitulo(PREGUNTA)
        atras()
        compose.runOnIdle { assertEquals(1, salidas) }
    }

    @Test
    fun alGirarMientrasEsperaNiSeRepiteNiSeBorraLoEscrito() {
        mostrar()
        pedirCodigo()
        compose.onNode(hasSetTextAction()).performTextInput("k7qm 2xpa")
        pulsar("Seguir")

        recreacion.emulateSavedInstanceStateRestore()

        // Mientras espera, el campo no se puede cambiar.
        compose.onNode(hasSetTextAction()).assertDoesNotExist()
        compose.onNodeWithText("k7qm 2xpa").assertIsDisplayed()
        compose.onNodeWithText("Un momento…").assertIsNotEnabled()
        compose.runOnIdle { assertEquals(listOf(null, "K7QM2XPA"), pedidos) }

        contestar(ResultadoActivar.ACTIVADO)

        conTitulo("Gracias por compartir")
        compose.onNodeWithText("Puedes dejarlo en Ajustes.").assertIsDisplayed()
        pulsar("Empezar")
        compose.runOnIdle { assertEquals(1, terminadas) }
    }

    @Test
    fun cadaFalloSeDiceConSuTexto() {
        mostrar()
        pulsar("Sí, compartir")
        contestar(ResultadoActivar.REPETIR_MAS_TARDE)
        compose.onNodeWithText("Ahora no se puede. Inténtalo más tarde.").assertIsDisplayed()

        pedirCodigo()
        compose.onNode(hasSetTextAction() and hasContentDescription(CODIGO)).performTextInput("K7QM")
        compose.onNode(hasSetTextAction() and hasContentDescription(CODIGO)).assertDoesNotExist()
        pulsar("Seguir")

        compose.onNodeWithText("No vale. Revísalo.").assertIsDisplayed()
        pulsar("Ahora no")
        compose.runOnIdle { assertEquals(1, terminadas) }
    }

    @Test
    fun conLaLetraAl200SeLlegaATodo() {
        mostrar(escalaLetra = 2f)

        listOf(FRASE, "Qué se comparte", "Sí, compartir", "Ahora no").forEach {
            compose.onNodeWithText(it).performScrollTo().assertIsDisplayed()
        }
        pedirCodigo()
        listOf("Seguir", "Ahora no").forEach { compose.onNodeWithText(it).performScrollTo().assertIsDisplayed() }
    }
}
