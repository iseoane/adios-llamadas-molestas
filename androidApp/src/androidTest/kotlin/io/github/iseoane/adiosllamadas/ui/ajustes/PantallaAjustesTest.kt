// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import android.os.SystemClock
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollAction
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.test.platform.app.InstrumentationRegistry
import io.github.iseoane.adiosllamadas.datos.MarcaNumero
import io.github.iseoane.adiosllamadas.datos.Modo400
import io.github.iseoane.adiosllamadas.envio.EstadoCompartir
import io.github.iseoane.adiosllamadas.envio.FalloCompartir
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

private class Duenio : LifecycleOwner {
    private val registro = LifecycleRegistry(this)
    override val lifecycle: Lifecycle get() = registro

    fun estado(estado: Lifecycle.State) {
        registro.currentState = estado
    }
}

class PantallaAjustesTest {
    @get:Rule
    val compose = createComposeRule()

    private val modos = mutableListOf<Modo400>()
    private val interruptor = mutableListOf<Boolean>()
    private val pedidos = mutableListOf<Paso>()
    private val dejados = mutableListOf<String>()
    private val abiertos = mutableListOf<Apartado>()
    private val leidos = Lectura.Hecha(Ajustes(Modo400.RECHAZAR, avisarDesconocidos = false))
    private var exportaciones = 0
    private var acercas = 0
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

    private fun montar(
        escalaLetra: Float = 1f,
        pantalla: DpSize? = null,
        sinBarras: Boolean = false,
        contenido: @Composable () -> Unit,
    ) = poner {
        val letra = DeviceConfigurationOverride.FontScale(escalaLetra)
        val aparato = pantalla?.let { DeviceConfigurationOverride.ForcedSize(it) then letra } ?: letra
        DeviceConfigurationOverride(aparato) {
            // Las barras de cada emulador miden distinto: quien ya las descuenta de [pantalla] las quita.
            val barras = if (sinBarras) Modifier.consumeWindowInsets(WindowInsets.safeDrawing) else Modifier
            Box(barras) { TemaAdiosLlamadas(contenido = contenido) }
        }
    }

    @Suppress("LongParameterList") // Cada uno tiene su valor por defecto.
    private fun lista(
        permisos: EstadoBienvenida = todoConcedido,
        ajustes: Lectura<Ajustes>? = leidos,
        escalaLetra: Float = 1f,
        pantalla: DpSize? = null,
        sinBarras: Boolean = false,
        compartido: AvisarAOtros? = null,
    ) = montar(escalaLetra, pantalla, sinBarras) {
        PantallaAjustes(
            ajustes,
            silenciados.lista,
            permisos,
            AccionesAjustes(pedirPermiso = { pedidos += it }, abrir = { abiertos += it }, volver = {}),
            compartido,
        )
    }

    private fun publicidad(
        ajustes: Lectura<Ajustes> = leidos,
        sinGuardar: Boolean = false,
        escalaLetra: Float = 1f,
    ) = montar(escalaLetra) { PantallaPublicidad(ajustes, sinGuardar, alElegir = { modos += it }, alVolver = {}) }

    private fun desconocidos(
        permisos: EstadoBienvenida = todoConcedido,
        ajustes: Lectura<Ajustes> = leidos,
        sinGuardar: Boolean = false,
        escalaLetra: Float = 1f,
        pantalla: DpSize? = null,
    ) = montar(escalaLetra, pantalla) {
        PantallaDesconocidos(ajustes, permisos, sinGuardar, alCambiar = { interruptor += it }, alVolver = {})
    }

    private fun numeros(
        escalaLetra: Float = 1f,
        pantalla: DpSize? = null,
    ) = montar(escalaLetra, pantalla) { PantallaSilenciados(silenciados, alDejar = { dejados += it }, alVolver = {}) }

    private fun noTeAvisa(
        escalaLetra: Float = 1f,
        pantalla: DpSize? = null,
    ) = montar(escalaLetra, pantalla) { PantallaNoTeAvisa(alVerAyuda = { ayudas++ }, alVolver = {}) }

    private fun texto(recurso: Int) = InstrumentationRegistry.getInstrumentation().targetContext.getString(recurso)

    private fun fila(apartado: String) = compose.onNodeWithText(apartado).performScrollTo()

    private fun ver(texto: String) = compose.onNodeWithText(texto, substring = true).performScrollTo()
        .assertIsDisplayed()

    private fun noSale(texto: String) = compose.onNodeWithText(texto, substring = true).assertDoesNotExist()

    @Test
    fun laListaDiceElValorDeCadaApartadoYAbreElQueSePulsa() {
        silenciados = dos
        lista()

        fila("Publicidad").assertTextContains("Colgarla").assertHeightIsAtLeast(56.dp)
        fila("Desconocidos").assertTextContains("No avisarme")
        fila("Silenciados").assertTextContains("2 números")
        fila("¿No te avisa?").assertHeightIsAtLeast(56.dp)
        fila("Más").assertHeightIsAtLeast(56.dp)
        noSale("Compartir con otros")
        val sinServidor = Apartado.entries - Apartado.AVISAR_A_OTROS
        sinServidor.forEach { apartado ->
            fila(texto(apartado.titulo)).performClick()
        }

        assertEquals(sinServidor, abiertos)
    }

    @Test
    fun losValoresSiguenALoQueHayGuardado() {
        var ajustes by mutableStateOf<Lectura<Ajustes>?>(leidos)
        silenciados = EstadoSilenciados(Lectura.Hecha(mapOf("612345678" to MarcaNumero.ESTAFA)))
        montar { PantallaAjustes(ajustes, silenciados.lista, todoConcedido, AccionesAjustes({}, {}, {})) }
        fila("Silenciados").assertTextContains("1 número")

        ajustes = Lectura.Hecha(Ajustes(Modo400.AVISAR, avisarDesconocidos = true))
        silenciados = ninguno

        fila("Publicidad").assertTextContains("Solo avisarme")
        fila("Desconocidos").assertTextContains("Avisarme")
        fila("Silenciados").assertTextContains("Ninguno")
    }

    @Test
    fun conTodoConcedidoLaListaCabeSinDesplazarYNoDiceQueFalteNada() {
        silenciados = dos
        // El alto de 640 dp sin las barras del sistema.
        lista(pantalla = DpSize(360.dp, 568.dp), sinBarras = true)

        val desplazamiento =
            compose.onNode(hasScrollAction()).fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange]
        assertEquals(0f, desplazamiento.maxValue())
        noSale("Falta algún permiso")
        noSale("Protección desactivada")
    }

    @Test
    fun conServidorLasSeisFilasCabenYLaTerceraDiceSiSeComparte() {
        silenciados = dos
        val compartido = AvisarAOtros(Lectura.Hecha(EstadoCompartir(compartiendo = true)))
        lista(pantalla = DpSize(360.dp, 568.dp), sinBarras = true, compartido = compartido)

        val desplazamiento =
            compose.onNode(hasScrollAction()).fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange]
        assertEquals(0f, desplazamiento.maxValue())
        fila("Compartir con otros").assertTextContains("Sí").assertHeightIsAtLeast(56.dp)
        fila("¿No te avisa?").assertHeightIsAtLeast(56.dp)
        compose.comprobarOrden(listOf("Desconocidos", "Compartir con otros", "Silenciados"))
    }

    @Test
    fun elInterruptorDeCompartirDiceSuEstadoYLoQuePasa() {
        var estado by mutableStateOf(EstadoCompartir(codigoNoVale = true))
        val cambios = mutableListOf<Boolean>()
        montar { PantallaAvisarAOtros(Lectura.Hecha(estado), { cambios += it }, {}, {}, {}) }
        fila("Compartir").assertIsOff().assertHeightIsAtLeast(56.dp)
            .assertTextContains("Tu código ya no vale. Enciende para poner otro.").performClick()

        estado = EstadoCompartir(pidiendo = true)
        fila("Compartir").assertIsOn().assertTextContains("Un momento…").performClick()

        estado = EstadoCompartir(fallo = FalloCompartir.MAS_TARDE)
        fila("Compartir").assertIsOff()
        ver("Ahora no se puede. Inténtalo más tarde.")
        assertEquals(listOf(true, false), cambios)
    }

    @Test
    fun laLineaDeBorrarSaleSoloSiHayAlgoQueBorrar() {
        var estado by mutableStateOf(EstadoCompartir(compartiendo = true))
        var pulsadas = 0
        montar { PantallaAvisarAOtros(Lectura.Hecha(estado), {}, {}, { pulsadas++ }, {}) }
        noSale("Borrar lo que compartí")

        estado = EstadoCompartir(hayQueBorrar = true)
        fila("Borrar lo que compartí").assertHasClickAction().assertHeightIsAtLeast(56.dp)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .performClick()

        assertEquals(1, pulsadas)
    }

    @Test
    fun laTarjetaDiceSiElBorradoEstaPendienteOHecho() {
        var estado by mutableStateOf(EstadoCompartir(porBorrar = true))
        montar { PantallaAvisarAOtros(Lectura.Hecha(estado), {}, {}, {}, {}) }
        val pendiente = "Has pedido borrar lo que compartiste. Se borrará cuando tengas internet."
        val anunciada = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)
        ver(pendiente)
        compose.onNodeWithText(pendiente).assert(anunciada)
        noSale("Borrado.")

        estado = EstadoCompartir(borrado = true)

        compose.onNodeWithText("Borrado.").assertIsDisplayed().assert(anunciada)
        noSale(pendiente)
    }

    @Test
    fun laConfirmacionDeBorrarEmpiezaPorElTituloYConLaLetraAl200SeLlegaATodo() {
        montar(escalaLetra = 2f, pantalla = DpSize(360.dp, 640.dp)) { PantallaBorrarCompartido({}, {}) }

        compose.onNodeWithText("¿Borrar lo que compartiste?").assertIsFocused()
        ver("Ya no servirá para avisar a otros. Si vuelves, te pediremos otro código.")
        listOf("Volver", "No borrar", "Sí, borrar").forEach {
            fila(it).performScrollTo().assertIsDisplayed().assertHeightIsAtLeast(56.dp)
        }
    }

    @Test
    fun siBorrarSoloCuentaUnSegundoDespuesDeAbrirseYSinIrse() {
        val duenio = Duenio()
        var borrados = 0
        var vueltas = 0
        var vez by mutableIntStateOf(0)
        montar {
            CompositionLocalProvider(LocalLifecycleOwner provides duenio) {
                key(vez) { ConfirmacionDeBorrado({ borrados++ }, { vueltas++ }) }
            }
        }

        // Recién abierta y sin animaciones: la segunda de dos pulsaciones seguidas.
        compose.runOnUiThread {
            duenio.estado(Lifecycle.State.RESUMED)
            vez++
        }
        fila("Sí, borrar").performClick()
        assertEquals(0, borrados)
        Thread.sleep(1_100)

        // Yéndose.
        compose.runOnUiThread { duenio.estado(Lifecycle.State.STARTED) }
        fila("Sí, borrar").performClick()
        assertEquals(0, borrados)

        compose.runOnUiThread { duenio.estado(Lifecycle.State.RESUMED) }
        fila("Sí, borrar").performClick()

        assertEquals(1, borrados)
        assertEquals(1, vueltas)
    }

    @Test
    fun cadaPermisoQueFaltaSeExplicaArribaYSePuedeConceder() {
        lista(
            todoConcedido.copy(
                contactos = EstadoPaso.PENDIENTE,
                avisos = EstadoPaso.EN_AJUSTES,
                llamadas = EstadoPaso.PENDIENTE,
            ),
        )

        compose.comprobarOrden(
            listOf(
                "Falta algún permiso",
                "Solo se guardan las llamadas 400.",
                "No verás todos los avisos de la app.",
                "No sabrás si contestaste.",
                "Publicidad",
            ),
        )
        ver("Permítelo en los ajustes del móvil.")
        compose.onNodeWithText("Abrir ajustes").performScrollTo().performClick()
        val permitir = compose.onAllNodesWithText("Permitir")
        repeat(2) { permitir[it].performScrollTo().assertHeightIsAtLeast(56.dp).performClick() }

        assertEquals(listOf(Paso.AVISOS, Paso.CONTACTOS, Paso.LLAMADAS), pedidos)
    }

    @Test
    fun sinElRolDiceQueNoProtegeYPermiteActivarlo() {
        lista(todoConcedido.copy(filtrar = EstadoPaso.PENDIENTE))

        ver("La app no puede frenar llamadas.")
        compose.onNodeWithText("Activar").performScrollTo().performClick()

        assertEquals(listOf(Paso.FILTRAR), pedidos)
    }

    @Test
    fun conLaLetraAl200SeLlegaATodosLosApartados() {
        lista(
            todoConcedido.copy(contactos = EstadoPaso.EN_AJUSTES),
            escalaLetra = 2f,
            pantalla = DpSize(360.dp, 640.dp),
        )

        ver("Abrir ajustes")
        (Apartado.entries - Apartado.AVISAR_A_OTROS).forEach { fila(texto(it.titulo)).assertIsDisplayed() }
    }

    @Test
    fun siNoSePuedenLeerLaListaNoDaNingunValor() {
        lista(ajustes = Lectura.Fallida)

        noSale("Colgarla")
        noSale("No avisarme")
        fila("Publicidad").assertIsDisplayed()
    }

    @Test
    fun publicidadMarcaElModoGuardadoYPideElQueSeElige() {
        publicidad()

        ver("¿Qué hago con la publicidad?")
        compose.onNodeWithText("Colgarlas").assertIsSelected().assertHeightIsAtLeast(56.dp)
        compose.onNodeWithText("Silenciarlas").assertIsNotSelected().performClick()
        compose.onNodeWithText("Solo avisarme").performScrollTo().performClick()

        assertEquals(listOf(Modo400.SILENCIAR, Modo400.AVISAR), modos)
    }

    @Test
    fun desconocidosPideElCambioDelInterruptor() {
        desconocidos()

        compose.onNodeWithText("Avisarme si llaman").assertHeightIsAtLeast(56.dp).assertIsOff().performClick()
        noSale("No te avisará")

        assertEquals(listOf(true), interruptor)
    }

    @Test
    fun siFaltaAlgoParaAvisarDeDesconocidosSuApartadoLoDice() {
        desconocidos(
            todoConcedido.copy(
                contactos = EstadoPaso.PENDIENTE,
                avisos = EstadoPaso.EN_AJUSTES,
                seAvisaDeDesconocidos = false,
            ),
        )

        ver("No te avisará: faltan los avisos y el permiso de contactos.")
    }

    @Test
    fun siSoloFaltanLosAvisosDeSospechosasSeSigueAvisandoDeDesconocidos() {
        desconocidos(todoConcedido.copy(avisos = EstadoPaso.EN_AJUSTES))

        noSale("No te avisará")
    }

    @Test
    fun siNoSePuedeLeerElModoLoDiceSinEnsenarNinguno() {
        publicidad(ajustes = Lectura.Fallida)

        ver("No se han podido leer tus ajustes.")
        noSale("Silenciarlas")
    }

    @Test
    fun siNoSePuedeLeerElInterruptorLoDiceSinEnsenarlo() {
        desconocidos(ajustes = Lectura.Fallida)

        ver("No se han podido leer tus ajustes.")
        noSale("Avisarme si llaman")
    }

    @Test
    fun siElModoNoSeGuardaSuApartadoLoDice() {
        publicidad(sinGuardar = true)

        ver("No se ha podido guardar el cambio.")
    }

    @Test
    fun siElInterruptorNoSeGuardaSuApartadoLoDice() {
        desconocidos(sinGuardar = true)

        ver("No se ha podido guardar el cambio.")
    }

    @Test
    fun noTeAvisaExplicaLosBloqueosAjenosYOfreceLaAyuda() {
        noTeAvisa()

        compose.comprobarOrden(PARRAFOS_DE_BLOQUEOS + "Evitar que el móvil pare la app")
        compose.onNodeWithText("Evitar que el móvil pare la app").performScrollTo().assertHeightIsAtLeast(56.dp)
            .performClick()

        assertEquals(1, ayudas)
    }

    @Test
    fun conLaLetraAl200LaExplicacionDeBloqueosSeLeeEntera() {
        noTeAvisa(escalaLetra = 2f, pantalla = DpSize(360.dp, 640.dp))

        PARRAFOS_DE_BLOQUEOS.forEach { ver(it) }
    }

    @Test
    fun masLlevaAGuardarOCompartirYAAcercaDeYDiceQueNoEnviaNada() {
        montar { PantallaMas(alExportar = { exportaciones++ }, alVerAcerca = { acercas++ }, alVolver = {}) }

        compose.onNodeWithText("Guardar o compartir mis llamadas").assertHeightIsAtLeast(56.dp).performClick()
        compose.onNodeWithText("Acerca de la app").assertHeightIsAtLeast(56.dp).performClick()
        ver("La app solo comparte llamadas si tú quieres.")

        assertEquals(1, exportaciones)
        assertEquals(1, acercas)
    }

    // El número va en pantalla con espacios que no se parten.
    private fun botonDe(numero: String): SemanticsNodeInteraction {
        val escrito = numero.replace(' ', '\u00A0')
        return compose.onNodeWithContentDescription("Dejar de silenciar el $escrito")
    }

    @Test
    fun sinNumerosSilenciadosLoDiceYDondeSeSilencian() {
        numeros()

        ver("Silenciados")
        ver("No silencias ningún número.")
        ver("abre su llamada en «Mis llamadas»")
        noSale("Dejar de silenciar")
    }

    @Test
    fun cadaNumeroDiceSuMotivoYSuBotonDejaDeSilenciarSoloEse() {
        silenciados = dos
        numeros()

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
        numeros()

        ver("Lo marcaste como posible estafa.")
    }

    @Test
    fun dosPulsacionesSeguidasSoloDejanDeSilenciarUnNumero() {
        silenciados = dos
        numeros()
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
        numeros(escalaLetra = 2f, pantalla = DpSize(360.dp, 640.dp))

        botonDe("600 000 005").performScrollTo().performClick()
        silenciados = EstadoSilenciados(Lectura.Hecha(numeros - "600000005"))

        compose.onNodeWithText("volverá a sonar cuando llame.", substring = true).assertIsDisplayed()
    }

    @Test
    fun elAvisoDeQueVolveraASonarSigueTrasRecrearLaPantalla() {
        val recreacion = StateRestorationTester(compose)
        silenciados = EstadoSilenciados(Lectura.Hecha(mapOf("612345678" to MarcaNumero.SILENCIADO_A_MANO)))
        poner = recreacion::setContent
        numeros(pantalla = DpSize(360.dp, 640.dp))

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
        numeros()

        ver("No se ha podido guardar el cambio.")
    }

    @Test
    fun elFalloSeVeAunqueElBotonEsteAbajoDelTodo() {
        silenciados = dos
        numeros(pantalla = DpSize(360.dp, 640.dp))

        // Bajando desde el principio, el botón queda pegado al borde de abajo.
        botonDe("600 000 000").performScrollTo().performClick()
        silenciados = dos.copy(sinGuardar = setOf("600000000"))

        compose.onNodeWithText("No se ha podido guardar el cambio.").assertIsDisplayed()
    }

    @Test
    fun siNoSePuedenLeerLosSilenciadosLoDiceSinDarLaListaPorVacia() {
        silenciados = EstadoSilenciados(Lectura.Fallida)
        numeros()

        ver("No se han podido leer los números que silencias.")
        noSale("No silencias ningún número.")
    }

    @Test
    fun conLaLetraAl200UnaListaLargaSeLeeEnteraYNoEscondeLoDemas() {
        val numeros = (0..9).associate { "60000000$it" to MarcaNumero.SILENCIADO_A_MANO }
        silenciados = EstadoSilenciados(Lectura.Hecha(numeros))
        numeros(escalaLetra = 2f, pantalla = DpSize(360.dp, 640.dp))

        botonDe("600 000 009").performScrollTo().assertIsDisplayed()

        // El texto del botón ocupa dos líneas y no toca el borde.
        val boton = botonDe("600 000 000").performScrollTo().getUnclippedBoundsInRoot()
        val textos = compose.onAllNodesWithText("Dejar de silenciar", useUnmergedTree = true)
        val texto = textos[0].getUnclippedBoundsInRoot()
        assertTrue("Sin margen arriba", texto.top - boton.top >= 8.dp)
        assertTrue("Sin margen abajo", boton.bottom - texto.bottom >= 8.dp)
    }

    @Test
    fun unBotonDeUnaLineaNoCreceConElMargenDeLosDeDos() {
        numeros()

        compose.onNodeWithText("Volver").assertHeightIsEqualTo(56.dp)
    }

    @Test
    fun conLaLetraAl200EnPantallaEstrechaElInterruptorDeDesconocidosNoPartePalabras() {
        desconocidos(escalaLetra = 2f, pantalla = DpSize(360.dp, 640.dp))

        val medidas = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText("Avisarme si llaman", useUnmergedTree = true).performScrollTo()
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(medidas) }
        val medida = medidas.single()
        val texto = medida.layoutInput.text.text
        val lineas = (0 until medida.lineCount).map { texto.substring(medida.getLineStart(it), medida.getLineEnd(it)) }
        assertTrue("Palabra partida: $lineas", lineas.dropLast(1).all { it.endsWith(' ') })

        compose.onNodeWithText("Avisarme si llaman").assertHeightIsAtLeast(56.dp).assertIsOff().performClick()
        assertEquals(listOf(true), interruptor)
    }
}
