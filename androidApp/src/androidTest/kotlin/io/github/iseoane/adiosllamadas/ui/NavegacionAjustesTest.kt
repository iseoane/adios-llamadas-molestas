// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui

import android.view.KeyEvent
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.test.platform.app.InstrumentationRegistry
import io.github.iseoane.adiosllamadas.AplicacionAdiosLlamadas
import io.github.iseoane.adiosllamadas.datos.Modo400
import io.github.iseoane.adiosllamadas.ui.bienvenida.PreferenciasBienvenida
import io.github.iseoane.adiosllamadas.ui.tema.TemaAdiosLlamadas
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

private const val GUARDADO_MS = 500L

/** Las idas y vueltas entre Ajustes, sus apartados y lo que se abre desde ellos. */
class NavegacionAjustesTest {
    @get:Rule
    val compose = createComposeRule()

    private val instrumentacion = InstrumentationRegistry.getInstrumentation()
    private val contexto = instrumentacion.targetContext
    private val ajustes = (contexto.applicationContext as AplicacionAdiosLlamadas).dependencias.repositorioAjustes
    private lateinit var navegador: NavHostController
    private var salidas = 0

    @Before
    fun montar() {
        runBlocking { ajustes.guardarModo400(Modo400.SILENCIAR) }
        compose.setContent {
            navegador = rememberNavController()
            TemaAdiosLlamadas {
                NavHost(navegador, startDestination = AJUSTES) {
                    pantallasDeAjustes(navegador, PreferenciasBienvenida(contexto), alSalir = { salidas++ })
                }
            }
        }
    }

    @After
    fun dejarComoEstaba() = runBlocking { ajustes.guardarModo400(Modo400.SILENCIAR) }

    private fun pulsar(texto: String) = compose.onNodeWithText(texto).performScrollTo().performClick()

    private fun estoyEn(ruta: String) {
        compose.waitForIdle()
        assertEquals(ruta, navegador.currentDestination?.route)
    }

    private fun atras() = instrumentacion.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)

    // La segunda pulsación llega con la pantalla todavía cambiando.
    private fun pulsarVolverDosVeces() {
        compose.mainClock.autoAdvance = false
        compose.onNodeWithText("Volver").performClick()
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeByFrame()
        val botones = compose.onAllNodesWithText("Volver")
        repeat(botones.fetchSemanticsNodes().size) { botones[it].performClick() }
        compose.mainClock.autoAdvance = true
    }

    @Test
    fun volverYAtrasVuelvenALaListaDesdeCadaApartado() {
        listOf(
            "Publicidad" to "publicidad",
            "Desconocidos" to "desconocidos",
            "Silenciados" to "silenciados",
            "¿No te avisa?" to "no_te_avisa",
            "Más" to "mas",
        ).forEach { (apartado, ruta) ->
            pulsar(apartado)
            estoyEn("ajustes/$ruta")
            pulsar("Volver")
            estoyEn(AJUSTES)

            pulsar(apartado)
            estoyEn("ajustes/$ruta")
            atras()
            estoyEn(AJUSTES)
        }
        assertEquals(0, salidas)
    }

    @Test
    fun exportarYAcercaDeVuelvenAMas() {
        pulsar("Más")
        listOf("Guardar o compartir mis llamadas" to "exportar", "Acerca de la app" to "acerca")
            .forEach { (boton, ruta) ->
                pulsar(boton)
                estoyEn(ruta)
                pulsar("Volver")
                estoyEn("ajustes/mas")

                pulsar(boton)
                estoyEn(ruta)
                atras()
                estoyEn("ajustes/mas")
            }
    }

    @Test
    fun laAyudaVuelveANoTeAvisa() {
        pulsar("¿No te avisa?")
        pulsar("Evitar que el móvil pare la app")
        estoyEn("ayuda")

        pulsar("Volver")

        estoyEn("ajustes/no_te_avisa")
    }

    @Test
    fun alVolverLaListaDiceElValorRecienElegido() {
        compose.onNodeWithText("Publicidad").assertTextContains("Silenciarla")
        pulsar("Publicidad")
        pulsar("Colgarlas")

        pulsar("Volver")

        compose.waitUntil(5_000) { compose.onAllNodesWithText("Colgarla").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Publicidad").assertTextContains("Colgarla")
    }

    @Test
    fun laSegundaPulsacionSobreUnaFilaNoCambiaNadaEnLaPantallaQueSeAbre() {
        compose.mainClock.autoAdvance = false
        compose.onNodeWithText("Publicidad").performClick()
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeByFrame()
        compose.onNodeWithText("Colgarlas").performClick()
        compose.mainClock.autoAdvance = true
        estoyEn("ajustes/publicidad")
        // Lo que tardaría en guardarse, si se hubiera atendido.
        Thread.sleep(GUARDADO_MS)

        assertEquals(Modo400.SILENCIAR, runBlocking { ajustes.leerModo400() })
    }

    @Test
    fun dosPulsacionesSeguidasDeVolverNoSeSaltanPantallas() {
        pulsar("Más")
        pulsar("Acerca de la app")
        estoyEn("acerca")

        pulsarVolverDosVeces()
        estoyEn("ajustes/mas")

        pulsarVolverDosVeces()
        estoyEn(AJUSTES)
        assertEquals(0, salidas)
    }
}
