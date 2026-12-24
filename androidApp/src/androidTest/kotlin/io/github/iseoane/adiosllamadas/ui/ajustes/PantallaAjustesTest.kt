// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.then
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.datos.Modo400
import io.github.iseoane.adiosllamadas.ui.bienvenida.EstadoBienvenida
import io.github.iseoane.adiosllamadas.ui.bienvenida.EstadoPaso
import io.github.iseoane.adiosllamadas.ui.bienvenida.Paso
import io.github.iseoane.adiosllamadas.ui.llamadas.Lectura
import io.github.iseoane.adiosllamadas.ui.tema.TemaAdiosLlamadas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PantallaAjustesTest {
    @get:Rule
    val compose = createComposeRule()

    private val modos = mutableListOf<Modo400>()
    private val interruptor = mutableListOf<Boolean>()
    private val pedidos = mutableListOf<Paso>()

    private val todoConcedido =
        EstadoBienvenida(EstadoPaso.HECHO, EstadoPaso.HECHO, EstadoPaso.HECHO, EstadoPaso.HECHO)

    private fun mostrar(
        permisos: EstadoBienvenida = todoConcedido,
        ajustes: Lectura<Ajustes> = Lectura.Hecha(Ajustes(Modo400.RECHAZAR, avisarDesconocidos = false)),
        sinGuardar: Set<Ajuste> = emptySet(),
        escalaLetra: Float = 1f,
        pantalla: DpSize? = null,
    ) = compose.setContent {
        val letra = DeviceConfigurationOverride.FontScale(escalaLetra)
        val aparato = pantalla?.let { DeviceConfigurationOverride.ForcedSize(it) then letra } ?: letra
        DeviceConfigurationOverride(aparato) {
            TemaAdiosLlamadas {
                PantallaAjustes(
                    ajustes,
                    sinGuardar,
                    permisos,
                    AccionesAjustes(
                        elegirModo = { modos += it },
                        avisarDeDesconocidos = { interruptor += it },
                        pedirPermiso = { pedidos += it },
                        volver = {},
                        verAcerca = {},
                    ),
                )
            }
        }
    }

    private fun ver(texto: String) = compose.onNodeWithText(texto, substring = true).performScrollTo()
        .assertIsDisplayed()

    private fun noSale(texto: String) = compose.onNodeWithText(texto, substring = true).assertDoesNotExist()

    @Test
    fun marcaElModoGuardadoYPideElQueSeElige() {
        mostrar()

        compose.onNodeWithText("Colgarlas").assertIsSelected().assertHeightIsAtLeast(56.dp)
        compose.onNodeWithText("Silenciarlas").assertIsNotSelected().performClick()
        compose.onNodeWithText("Solo avisarme").performScrollTo().performClick()
        compose.onNodeWithText("Avisarme también de ellos").performScrollTo().assertIsOff().performClick()

        assertEquals(listOf(Modo400.SILENCIAR, Modo400.AVISAR), modos)
        assertEquals(listOf(true), interruptor)
    }

    @Test
    fun conTodoConcedidoDiceQueEstaProtegidoYNoOfreceAyudar() {
        mostrar()

        ver("Protección activada")
        noSale("Falta algún permiso")
        noSale("Ayudar a otras personas")
    }

    @Test
    fun cadaPermisoQueFaltaSeExplicaYSePuedeConceder() {
        mostrar(
            todoConcedido.copy(
                contactos = EstadoPaso.PENDIENTE,
                avisos = EstadoPaso.EN_AJUSTES,
                llamadas = EstadoPaso.PENDIENTE,
            ),
        )

        noSale("Protección activada")
        ver("No te avisará: faltan los avisos y el permiso de contactos.")
        ver("Solo se guardan las llamadas 400.")
        ver("No verás lo que frena la app.")
        ver("No sabrás si contestaste.")
        ver("Permítelo en los ajustes del móvil.")
        compose.onNodeWithText("Abrir ajustes").performScrollTo().performClick()
        val permitir = compose.onAllNodesWithText("Permitir")
        repeat(2) { permitir[it].performScrollTo().assertHeightIsAtLeast(56.dp).performClick() }

        assertEquals(listOf(Paso.AVISOS, Paso.CONTACTOS, Paso.LLAMADAS), pedidos)
    }

    @Test
    fun sinElRolDiceQueNoProtegeYPermiteActivarlo() {
        mostrar(todoConcedido.copy(filtrar = EstadoPaso.PENDIENTE))

        noSale("Protección activada")
        ver("La app no puede frenar llamadas.")
        compose.onNodeWithText("Activar").performScrollTo().performClick()

        assertEquals(listOf(Paso.FILTRAR), pedidos)
    }

    @Test
    fun siNoSePuedenLeerNoEnsenaNingunModoNiDiceQueProtege() {
        mostrar(ajustes = Lectura.Fallida)

        ver("No se han podido leer tus ajustes.")
        noSale("Silenciarlas")
        noSale("Avisarme también de ellos")
        noSale("Protección activada")
        ver("Acerca de la app")
    }

    @Test
    fun siUnCambioNoSeGuardaLoDice() {
        mostrar(sinGuardar = setOf(Ajuste.MODO_400))

        ver("No se ha podido guardar el cambio.")
    }

    @Test
    fun conLaLetraAl200SeLlegaATodo() {
        mostrar(todoConcedido.copy(contactos = EstadoPaso.EN_AJUSTES), escalaLetra = 2f)

        ver("Silenciarlas")
        ver("No te avisará: falta el permiso de contactos.")
        ver("Abrir ajustes")
        ver("Nada sale de tu móvil.")
        compose.onNode(hasText("Acerca de la app")).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun conLaLetraAl200EnPantallaEstrechaElTituloDeDesconocidosNoSeParte() {
        mostrar(escalaLetra = 2f, pantalla = DpSize(360.dp, 640.dp))

        val medidas = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText("Números desconocidos", useUnmergedTree = true).performScrollTo()
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(medidas) }
        val medida = medidas.single()
        val texto = medida.layoutInput.text.text
        val lineas = (0 until medida.lineCount).map { texto.substring(medida.getLineStart(it), medida.getLineEnd(it)) }
        assertTrue("Palabra partida: $lineas", lineas.dropLast(1).all { it.endsWith(' ') })

        compose.onNodeWithText("Números desconocidos").assertHeightIsAtLeast(56.dp).assertIsOff().performClick()
        assertEquals(listOf(true), interruptor)
    }
}
