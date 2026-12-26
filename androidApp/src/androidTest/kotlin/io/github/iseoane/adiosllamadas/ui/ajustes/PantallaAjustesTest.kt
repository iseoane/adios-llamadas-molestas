// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.then
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.datos.MarcaNumero
import io.github.iseoane.adiosllamadas.datos.Modo400
import io.github.iseoane.adiosllamadas.ui.PARRAFOS_DE_BLOQUEOS
import io.github.iseoane.adiosllamadas.ui.bienvenida.EstadoBienvenida
import io.github.iseoane.adiosllamadas.ui.bienvenida.EstadoPaso
import io.github.iseoane.adiosllamadas.ui.bienvenida.Paso
import io.github.iseoane.adiosllamadas.ui.comprobarOrden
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
    private val dejados = mutableListOf<String>()
    private var exportaciones = 0
    private var ayudas = 0
    private var poner: (@Composable () -> Unit) -> Unit = compose::setContent

    private val ninguno = EstadoSilenciados(Lectura.Hecha(emptyMap()))
    private var silenciados by mutableStateOf(ninguno)
    private val dos =
        EstadoSilenciados(
            Lectura.Hecha(mapOf("612345678" to MarcaNumero.SILENCIADO_A_MANO, "600000000" to MarcaNumero.PUBLICIDAD)),
        )

    private val todoConcedido =
        EstadoBienvenida(EstadoPaso.HECHO, EstadoPaso.HECHO, EstadoPaso.HECHO, EstadoPaso.HECHO)

    private fun mostrar(
        permisos: EstadoBienvenida = todoConcedido,
        ajustes: Lectura<Ajustes> = Lectura.Hecha(Ajustes(Modo400.RECHAZAR, avisarDesconocidos = false)),
        sinGuardar: Set<Ajuste> = emptySet(),
        escalaLetra: Float = 1f,
        pantalla: DpSize? = null,
    ) = poner {
        val letra = DeviceConfigurationOverride.FontScale(escalaLetra)
        val aparato = pantalla?.let { DeviceConfigurationOverride.ForcedSize(it) then letra } ?: letra
        DeviceConfigurationOverride(aparato) {
            TemaAdiosLlamadas {
                PantallaAjustes(
                    ajustes,
                    sinGuardar,
                    permisos,
                    silenciados,
                    AccionesAjustes(
                        elegirModo = { modos += it },
                        avisarDeDesconocidos = { interruptor += it },
                        dejarDeSilenciar = { dejados += it },
                        pedirPermiso = { pedidos += it },
                        exportar = { exportaciones++ },
                        verAyuda = { ayudas++ },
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
    fun ofreceLaAyudaParaQueElMovilNoPareLaApp() {
        mostrar()

        compose.onNodeWithText("Evitar que el móvil pare la app").performScrollTo().assertHeightIsAtLeast(56.dp)
            .performClick()

        assertEquals(1, ayudas)
    }

    @Test
    fun explicaLosBloqueosAjenosEnOrdenYDebajoDeLosSilenciados() {
        mostrar()

        compose.comprobarOrden(
            listOf("Guardar o compartir mis llamadas", "No silencias ningún número.") + PARRAFOS_DE_BLOQUEOS,
        )
    }

    @Test
    fun conLaLetraAl200LaExplicacionDeBloqueosSeLeeEntera() {
        mostrar(escalaLetra = 2f, pantalla = DpSize(360.dp, 640.dp))

        PARRAFOS_DE_BLOQUEOS.forEach { ver(it) }
    }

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
    fun desdeAquiSeLlegaAGuardarOCompartirLasLlamadas() {
        mostrar()

        compose.onNodeWithText("Guardar o compartir mis llamadas").performScrollTo().assertHeightIsAtLeast(56.dp)
            .performClick()

        assertEquals(1, exportaciones)
    }

    @Test
    fun siSoloFaltanLosAvisosDeSospechosasSeSigueAvisandoDeDesconocidos() {
        mostrar(todoConcedido.copy(avisos = EstadoPaso.EN_AJUSTES))

        ver("No verás todos los avisos de la app.")
        noSale("No te avisará")
    }

    @Test
    fun cadaPermisoQueFaltaSeExplicaYSePuedeConceder() {
        mostrar(
            todoConcedido.copy(
                contactos = EstadoPaso.PENDIENTE,
                avisos = EstadoPaso.EN_AJUSTES,
                llamadas = EstadoPaso.PENDIENTE,
                seAvisaDeDesconocidos = false,
            ),
        )

        noSale("Protección activada")
        ver("No te avisará: faltan los avisos y el permiso de contactos.")
        ver("Solo se guardan las llamadas 400.")
        ver("No verás todos los avisos de la app.")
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

    // El número va en pantalla con espacios que no se parten.
    private fun botonDe(numero: String): SemanticsNodeInteraction {
        val escrito = numero.replace(' ', '\u00A0')
        return compose.onNodeWithContentDescription("Dejar de silenciar el $escrito")
    }

    @Test
    fun sinNumerosSilenciadosLoDiceYDondeSeSilencian() {
        mostrar()

        ver("Números que silencias")
        ver("No silencias ningún número.")
        ver("abre su llamada en «Mis llamadas»")
        noSale("Dejar de silenciar")
    }

    @Test
    fun cadaNumeroDiceSuMotivoYSuBotonDejaDeSilenciarSoloEse() {
        silenciados = dos
        mostrar()

        ver("612\u00A0345\u00A0678")
        ver("Silenciaste este número.")
        ver("600\u00A0000\u00A0000")
        ver("Lo marcaste como publicidad.")
        noSale("No silencias ningún número.")
        botonDe("612 345 678").performScrollTo().assertHeightIsAtLeast(56.dp)
        botonDe("600 000 000").performScrollTo().assertHeightIsAtLeast(56.dp).performClick()

        assertEquals(listOf("600000000"), dejados)
    }

    @Test
    fun unMarcadoComoEstafaLoDice() {
        silenciados = EstadoSilenciados(Lectura.Hecha(mapOf("600000000" to MarcaNumero.ESTAFA)))
        mostrar()

        ver("Lo marcaste como posible estafa.")
    }

    @Test
    fun dosPulsacionesSeguidasSoloDejanDeSilenciarUnNumero() {
        silenciados = dos
        mostrar()
        noSale("volverá a sonar")

        botonDe("612 345 678").performScrollTo().performClick()
        silenciados = EstadoSilenciados(Lectura.Hecha(mapOf("600000000" to MarcaNumero.PUBLICIDAD)))
        ver("El 612\u00A0345\u00A0678 volverá a sonar cuando llame.")
        val otro = botonDe("600 000 000").performScrollTo()
        otro.performClick()
        assertEquals(listOf("612345678"), dejados)

        // Pasada la pausa, el otro número también se puede quitar.
        SystemClock.sleep(1_100)
        otro.performClick()
        assertEquals(listOf("612345678", "600000000"), dejados)
    }

    @Test
    fun alQuitarElUltimoDeUnaListaLargaSeVeQueVolveraASonarSinDesplazar() {
        val numeros = (0..5).associate { "60000000$it" to MarcaNumero.SILENCIADO_A_MANO }
        silenciados = EstadoSilenciados(Lectura.Hecha(numeros))
        mostrar(escalaLetra = 2f, pantalla = DpSize(360.dp, 640.dp))

        // Con el botón arriba del todo, el principio de su tarjeta queda fuera de la vista.
        compose.onNodeWithText("Acerca de la app").performScrollTo()
        botonDe("600 000 005").performScrollTo().performClick()
        silenciados = EstadoSilenciados(Lectura.Hecha(numeros - "600000005"))

        compose.onNodeWithText("volverá a sonar cuando llame.", substring = true).assertIsDisplayed()
    }

    @Test
    fun elAvisoDeQueVolveraASonarSigueTrasRecrearLaPantalla() {
        val recreacion = StateRestorationTester(compose)
        silenciados = EstadoSilenciados(Lectura.Hecha(mapOf("612345678" to MarcaNumero.SILENCIADO_A_MANO)))
        poner = recreacion::setContent
        mostrar(pantalla = DpSize(360.dp, 640.dp))

        compose.onNodeWithText("Dejar de silenciar").performScrollTo().performClick()
        silenciados = ninguno
        ver("volverá a sonar cuando llame.")
        // Al recrearla, la pantalla se queda donde estaba.
        compose.onNodeWithText("Volver").performScrollTo()
        recreacion.emulateSavedInstanceStateRestore()

        compose.onNodeWithText("Volver").assertIsDisplayed()
        ver("volverá a sonar cuando llame.")
    }

    @Test
    fun siNoSePuedeDejarDeSilenciarLoDice() {
        silenciados = dos.copy(sinGuardar = setOf("600000000"))
        mostrar()

        ver("No se ha podido guardar el cambio.")
    }

    @Test
    fun elFalloSeVeAunqueElBotonEsteAbajoDelTodo() {
        silenciados = dos
        mostrar(pantalla = DpSize(360.dp, 640.dp))

        // Bajando desde el principio, el botón queda pegado al borde de abajo.
        botonDe("600 000 000").performScrollTo().performClick()
        silenciados = dos.copy(sinGuardar = setOf("600000000"))

        compose.onNodeWithText("No se ha podido guardar el cambio.").assertIsDisplayed()
    }

    @Test
    fun siNoSePuedenLeerLosSilenciadosLoDiceSinDarLaListaPorVacia() {
        silenciados = EstadoSilenciados(Lectura.Fallida)
        mostrar()

        ver("No se han podido leer los números que silencias.")
        noSale("No silencias ningún número.")
    }

    @Test
    fun conLaLetraAl200UnaListaLargaSeLeeEnteraYNoEscondeLoDemas() {
        val numeros = (0..9).associate { "60000000$it" to MarcaNumero.SILENCIADO_A_MANO }
        silenciados = EstadoSilenciados(Lectura.Hecha(numeros))
        mostrar(escalaLetra = 2f, pantalla = DpSize(360.dp, 640.dp))

        ver("Silenciarlas")
        ver("Protección activada")
        botonDe("600 000 009").performScrollTo().assertIsDisplayed()
        compose.onNode(hasText("Acerca de la app")).performScrollTo().assertIsDisplayed()

        // El texto del botón ocupa dos líneas y no toca el borde.
        val boton = botonDe("600 000 000").performScrollTo().getUnclippedBoundsInRoot()
        val textos = compose.onAllNodesWithText("Dejar de silenciar", useUnmergedTree = true)
        val texto = textos[0].getUnclippedBoundsInRoot()
        assertTrue("Sin margen arriba", texto.top - boton.top >= 8.dp)
        assertTrue("Sin margen abajo", boton.bottom - texto.bottom >= 8.dp)
    }

    @Test
    fun unBotonDeUnaLineaNoCreceConElMargenDeLosDeDos() {
        mostrar()

        compose.onNodeWithText("Volver").assertHeightIsEqualTo(56.dp)
    }

    @Test
    fun conLaLetraAl200SeLlegaATodo() {
        mostrar(todoConcedido.copy(contactos = EstadoPaso.EN_AJUSTES), escalaLetra = 2f)

        ver("Silenciarlas")
        ver("No te avisará: falta el permiso de contactos.")
        ver("Abrir ajustes")
        ver("La app no envía nada por su cuenta.")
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
