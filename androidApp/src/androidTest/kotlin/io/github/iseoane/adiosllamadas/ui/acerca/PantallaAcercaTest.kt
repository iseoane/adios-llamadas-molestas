// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.acerca

import android.content.ActivityNotFoundException
import android.content.ContextWrapper
import android.content.Intent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import io.github.iseoane.adiosllamadas.ui.tema.TemaAdiosLlamadas
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

private const val REPOSITORIO = "https://github.com/iseoane/adios-llamadas-molestas"

class PantallaAcercaTest {
    @get:Rule
    val compose = createComposeRule()

    private val abiertos = mutableListOf<String?>()

    private fun mostrar(abrir: (Intent) -> Unit) = compose.setContent {
        val deLaApp = LocalContext.current
        val contexto =
            object : ContextWrapper(deLaApp) {
                override fun startActivity(intent: Intent) = abrir(intent)
            }
        CompositionLocalProvider(LocalContext provides contexto) {
            TemaAdiosLlamadas { RutaAcerca(alVolver = {}) }
        }
    }

    private fun ver(texto: String) = compose.onNodeWithText(texto, substring = true).performScrollTo()
        .assertIsDisplayed()

    @Test
    fun diceLaVersionLaLicenciaYLosAvisos() {
        mostrar { abiertos += it.dataString }

        ver("Versión 0.1.0")
        ver("GPLv3")
        ver(REPOSITORIO)
        ver("Copyright (c) Microsoft Corporation.")
        ver("The above copyright notice and this permission notice shall be included")
        ver("THE SOFTWARE IS PROVIDED \"AS IS\"")
        ver("END OF TERMS AND CONDITIONS")
        compose.onNodeWithText("Ver el código en internet").performScrollTo().performClick()

        assertEquals(listOf<String?>(REPOSITORIO), abiertos)
    }

    @Test
    fun sinNavegadorLoDiceYNoSeCierra() {
        mostrar { throw ActivityNotFoundException() }

        compose.onNodeWithText("Ver el código en internet").performScrollTo().performClick()

        ver("No hay ningún navegador en este móvil.")
    }
}
