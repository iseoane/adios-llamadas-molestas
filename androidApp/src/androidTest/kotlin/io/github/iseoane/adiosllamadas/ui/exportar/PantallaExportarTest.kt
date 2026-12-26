// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.exportar

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.then
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.exportacion.Exportacion
import io.github.iseoane.adiosllamadas.exportacion.FormatoExportacion
import io.github.iseoane.adiosllamadas.exportacion.PeriodoExportacion
import io.github.iseoane.adiosllamadas.ui.tema.TemaAdiosLlamadas
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

private const val BOTON = "Compartir"

class PantallaExportarTest {
    @get:Rule
    val compose = createComposeRule()

    private val periodos = mutableListOf<PeriodoExportacion>()
    private val formatos = mutableListOf<FormatoExportacion>()
    private var compartidos = 0

    private fun mostrar(
        fase: () -> Fase = { Fase.Elegir },
        escalaLetra: Float = 1f,
        pantalla: DpSize? = null,
    ) = compose.setContent {
        val letra = DeviceConfigurationOverride.FontScale(escalaLetra)
        val aparato = pantalla?.let { DeviceConfigurationOverride.ForcedSize(it) then letra } ?: letra
        DeviceConfigurationOverride(aparato) {
            TemaAdiosLlamadas {
                PantallaExportar(
                    PeriodoExportacion.TREINTA_DIAS,
                    FormatoExportacion.PDF,
                    fase(),
                    AccionesExportar({ periodos += it }, { formatos += it }, { compartidos++ }, volver = {}),
                )
            }
        }
    }

    private fun ver(texto: String) = compose.onNodeWithText(texto, substring = true).performScrollTo()
        .assertIsDisplayed()

    private fun boton() = compose.onNodeWithText(BOTON).performScrollTo()

    @Test
    fun vieneMarcadoElMesYSePuedeElegirOtraCosa() {
        mostrar()

        compose.onNodeWithText("Últimos 30 días").assertIsSelected()
        compose.onNodeWithText("Últimos 7 días").assertIsNotSelected().assertHeightIsAtLeast(56.dp).performClick()
        compose.onNodeWithText("Todas").performScrollTo().performClick()
        compose.onNodeWithText("Para leer o imprimir (PDF)").performScrollTo().assertIsSelected()
        compose.onNodeWithText("Para una hoja de cálculo (CSV)").performScrollTo().assertIsNotSelected().performClick()
        boton().assertHeightIsAtLeast(56.dp).performClick()

        assertEquals(listOf(PeriodoExportacion.SIETE_DIAS, PeriodoExportacion.TODAS), periodos)
        assertEquals(listOf(FormatoExportacion.CSV), formatos)
        assertEquals(1, compartidos)
    }

    @Test
    fun antesDeCompartirDiceQueLlevaElFicheroYQuePuedeSalirDelMovil() {
        mostrar()

        ver("No lleva las llamadas de quien estaba en tus contactos")
        ver("puede salir de tu móvil")
    }

    @Test
    fun mientrasPreparaLoDiceYNoSeVuelveAPedir() {
        mostrar({ Fase.Preparando })

        compose.onNodeWithText("Preparando el fichero…").performScrollTo().assertIsDisplayed().assertIsNotEnabled()
        compose.onNodeWithText(BOTON).assertDoesNotExist()
    }

    @Test
    fun sinLlamadasElAvisoQuedaALaVistaSinDesplazar() {
        var fase by mutableStateOf<Fase>(Fase.Elegir)
        mostrar({ fase }, escalaLetra = 2f, pantalla = DpSize(360.dp, 640.dp))
        boton()

        fase = Fase.SinLlamadas

        val aviso = compose.onNodeWithText("No se ha creado ningún fichero.", substring = true)
        aviso.assertIsDisplayed()
        // Entero: lo que se ve mide lo mismo que el texto.
        aviso.assertHeightIsEqualTo(aviso.getUnclippedBoundsInRoot().let { it.bottom - it.top })
        compose.onNodeWithText(BOTON).assertIsDisplayed().assertIsEnabled()
    }

    @Test
    fun siFallaLoDiceYSePuedeRepetir() {
        mostrar({ Fase.Fallida })

        ver("No se ha podido crear el fichero.")
        boton().assertIsEnabled().performClick()
        assertEquals(1, compartidos)
    }

    @Test
    fun conElFicheroHechoNoDiceNadaMas() {
        mostrar({ Fase.PorCompartir(Exportacion.Creada(Uri.EMPTY, FormatoExportacion.PDF)) })

        compose.onNodeWithText("Preparando", substring = true).assertDoesNotExist()
        compose.onNodeWithText("No se ha", substring = true).assertDoesNotExist()
    }

    @Test
    fun conLaLetraAl200EnPantallaPequenaSeLeeYSeManejaTodo() {
        mostrar(escalaLetra = 2f, pantalla = DpSize(360.dp, 640.dp))

        ver("Guardar o compartir mis llamadas")
        compose.onNodeWithText("Todas").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithText("Para una hoja de cálculo (CSV)").performScrollTo().assertIsDisplayed().performClick()
        ver("puede salir de tu móvil")
        boton().assertIsDisplayed().assertHeightIsAtLeast(56.dp).performClick()
        assertEquals(1, compartidos)
    }
}
