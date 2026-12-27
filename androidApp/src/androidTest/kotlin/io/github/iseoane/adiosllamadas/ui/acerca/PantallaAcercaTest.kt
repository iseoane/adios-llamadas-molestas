// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.acerca

import android.content.ActivityNotFoundException
import android.content.ContextWrapper
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import io.github.iseoane.adiosllamadas.ui.tema.TemaAdiosLlamadas
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

private const val REPOSITORIO = "https://github.com/iseoane/adios-llamadas-molestas"
private const val ENLACE = "Ver el código en internet"

class PantallaAcercaTest {
    @get:Rule
    val compose = createComposeRule()

    private val abiertos = mutableListOf<String?>()

    private fun mostrar(
        poner: (@Composable () -> Unit) -> Unit = compose::setContent,
        abrir: (Intent) -> Unit,
    ) = poner {
        val deLaApp = LocalContext.current
        val contexto =
            object : ContextWrapper(deLaApp) {
                override fun startActivity(intent: Intent) = abrir(intent)
            }
        CompositionLocalProvider(LocalContext provides contexto) {
            TemaAdiosLlamadas { RutaAcerca(alVolver = {}) }
        }
    }

    private fun ver(texto: String) {
        compose.onNode(hasScrollAction()).performScrollToNode(hasText(texto, substring = true))
        // Los dos avisos con licencia MIT comparten el texto.
        compose.onAllNodesWithText(texto, substring = true).onFirst().assertIsDisplayed()
    }

    private fun pulsarElEnlace() {
        ver(ENLACE)
        compose.onNodeWithText(ENLACE).performClick()
    }

    @Test
    fun diceLaVersionLaLicenciaYLosAvisos() {
        mostrar { abiertos += it.dataString }

        ver("Versión 0.1.0")
        ver("con la licencia GPLv3 o posterior")
        ver(REPOSITORIO)
        ver("Copyright (c) Microsoft Corporation.")
        ver("The above copyright notice and this permission notice shall be included")
        ver("THE SOFTWARE IS PROVIDED \"AS IS\"")
        ver("Copyright (c) 2013-2023 Cole Bemis")
        ver("Stephen Colebourne")
        ver("kotlinx.coroutines library.")
        ver("GNU GENERAL PUBLIC LICENSE")
        pulsarElEnlace()

        assertEquals(listOf<String?>(REPOSITORIO), abiertos)
    }

    @Test
    fun sinNavegadorLoDiceYNoSeCierra() {
        mostrar { throw ActivityNotFoundException() }

        pulsarElEnlace()

        ver("No hay ningún navegador en este móvil.")
    }

    @Test
    fun elAvisoDeQueNoHayNavegadorSigueTrasRecrearLaPantalla() {
        val recreacion = StateRestorationTester(compose)
        mostrar(recreacion::setContent) { throw ActivityNotFoundException() }

        pulsarElEnlace()
        recreacion.emulateSavedInstanceStateRestore()

        ver("No hay ningún navegador en este móvil.")
    }
}
