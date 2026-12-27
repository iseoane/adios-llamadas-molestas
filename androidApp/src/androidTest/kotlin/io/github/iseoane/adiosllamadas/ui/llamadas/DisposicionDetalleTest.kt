// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.Motivos
import io.github.iseoane.adiosllamadas.NivelAviso
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoSaliente
import io.github.iseoane.adiosllamadas.historial.Pregunta
import io.github.iseoane.adiosllamadas.ui.tema.TemaAdiosLlamadas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Qué queda a la vista, sin desplazar y tras pulsar, a 360 dp de ancho. */
class DisposicionDetalleTest {
    @get:Rule
    val compose = createComposeRule()

    private val acciones =
        AccionesDetalle(
            volver = {},
            cambiarSilencio = { _, _ -> },
            responder = {},
            noEraPublicidad = {},
            anotarDevolucion = {},
        )

    private fun pulsar(texto: String) {
        compose.onNodeWithText(texto).performScrollTo().assertHeightIsAtLeast(56.dp).performClick()
    }

    // El segundo en que no se atiende otra pulsación va con el reloj del sistema, no con el de la prueba.
    private fun esperarPausa() {
        // Cuenta desde que se pinta el cambio.
        compose.waitForIdle()
        SystemClock.sleep(1_100)
    }

    /** Entera dentro de la pantalla: con solo asomar no vale. */
    private fun enteroALaVista(texto: String) {
        val limites = compose.onNodeWithText(texto, useUnmergedTree = true).getUnclippedBoundsInRoot()
        val pantalla = compose.onNode(hasScrollAction()).getUnclippedBoundsInRoot()
        assertTrue("$texto queda fuera: $limites en $pantalla", limites.top >= pantalla.top)
        assertTrue("$texto queda fuera: $limites en $pantalla", limites.bottom <= pantalla.bottom)
    }

    /** Deja [texto] arriba del todo, como tras desplazarse para pulsarlo: lo de encima ya no se ve. */
    private fun subirHastaArriba(texto: String) {
        compose.onNodeWithText(texto).performScrollTo()
        val lista = compose.onNode(hasScrollAction())
        val dentro =
            compose.onNodeWithText(texto).fetchSemanticsNode().boundsInRoot.top -
                lista.fetchSemanticsNode().boundsInRoot.top
        lista.performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, dentro) }
    }

    private fun unaSolaRegionQueAnuncia(titulo: String) {
        val anunciado = SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion)
        compose
            .onAllNodes(anunciado and hasAnyDescendant(hasText(titulo)), useUnmergedTree = true)
            .assertCountEquals(1)
    }

    private fun mostrarEnMovil(
        escalaLetra: Float,
        alto: Dp = 640.dp,
        contenido: @Composable () -> Unit,
    ) = compose.setContent { EnMovil(escalaLetra, alto, contenido) }

    @Composable
    private fun EnMovil(
        escalaLetra: Float,
        alto: Dp,
        contenido: @Composable () -> Unit,
    ) = DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, alto))) {
        DeviceConfigurationOverride(DeviceConfigurationOverride.FontScale(escalaLetra)) {
            TemaAdiosLlamadas { contenido() }
        }
    }

    /** Muestra [llamada] y guarda en el estado lo que se pulse, como hace el modelo. */
    private fun mostrarYGuardar(
        llamada: EventoLlamada,
        escalaLetra: Float,
    ) {
        var estado by mutableStateOf(estado(llamada))
        val alPulsar =
            AccionesDetalle(
                volver = {},
                cambiarSilencio = { _, silenciar -> estado = estado(llamada, silenciado = silenciar) },
                responder = { estado = estado(llamada, silenciado = it == Respuesta.PUBLICIDAD, respuesta = it) },
                noEraPublicidad = { estado = estado.copy(pregunta = Pregunta.Publicidad(avisado = true)) },
                anotarDevolucion = {
                    estado = estado(llamada.copy(datos = llamada.datos.copy(resultadoSaliente = it)))
                },
            )
        mostrarEnMovil(escalaLetra) { PantallaDetalle(estado, FallosDetalle(), alPulsar) }
    }

    private fun pulsarDesdeArriba(
        boton: String,
        titulo: String,
    ) {
        subirHastaArriba(boton)
        compose.onNodeWithText(boton).performClick()
        compose.waitForIdle()

        enteroALaVista(titulo)
        unaSolaRegionQueAnuncia(titulo)
    }

    private fun tituloTrasResponder(
        escalaLetra: Float,
        boton: String,
        titulo: String,
    ) {
        mostrarYGuardar(contestada(), escalaLetra)
        pulsarDesdeArriba(boton, titulo)
    }

    @Test
    fun conLaLetraAl200ElTituloDeAcuerdoNoQuedaTapado() = tituloTrasResponder(2f, "No lo sé", "De acuerdo")

    @Test
    fun conLaLetraAl200ElTituloGraciasQuedaALaVistaTrasPublicidad() = tituloTrasResponder(2f, "Publicidad", "Gracias")

    @Test
    fun conLaLetraAl200ElTituloGraciasQuedaALaVistaTrasEstafa() = tituloTrasResponder(2f, "Estafa", "Gracias")

    @Test
    fun conLaLetraAl200ElTituloEntendidoQuedaALaVista() = tituloTrasResponder(2f, "La conozco", "Entendido")

    @Test
    fun conLetraNormalElTituloDeLaConfirmacionQuedaALaVista() = tituloTrasResponder(1f, "No lo sé", "De acuerdo")

    @Test
    fun conLaLetraAl200ElTituloDeLaDevolucionQuedaALaVista() {
        mostrarYGuardar(conAviso(), escalaLetra = 2f)

        pulsar("Más opciones")
        pulsar("Le devolví la llamada")
        esperarPausa()

        pulsarDesdeArriba("No dio tono o se cortó", "Le devolviste la llamada")
    }

    @Test
    fun conLaLetraAl200ElTituloTrasNoEraPublicidadQuedaALaVista() {
        mostrarYGuardar(publicidad(4, "2026-12-20T10:14:00"), escalaLetra = 2f)
        pulsar("Por qué es publicidad")

        pulsarDesdeArriba("No era publicidad", "Gracias")
    }

    @Test
    fun alCambiarLaRespuestaNoSeEnseniaLaAnteriorMientrasSeGuarda() {
        val estado = estado(contestada(), respuesta = Respuesta.CONOCIDO)
        mostrarEnMovil(1f) { PantallaDetalle(estado, FallosDetalle(), acciones) }
        pulsar("Cambiar respuesta")
        esperarPausa()

        pulsar("No lo sé")

        compose.onNodeWithText("¿Quién era?").assertExists()
        compose.onNodeWithText("Entendido", useUnmergedTree = true).assertDoesNotExist()
    }

    private fun silenciarDesdeMasOpciones(escalaLetra: Float) {
        mostrarYGuardar(contestada(), escalaLetra)
        pulsar("Más opciones")

        pulsarDesdeArriba("Silenciar este número", "Silenciado")
        enteroALaVista("Dejar de silenciar")
    }

    @Test
    fun trasSilenciarDesdeMasOpcionesSeVeSilenciado() = silenciarDesdeMasOpciones(1f)

    @Test
    fun conLaLetraAl200TrasSilenciarDesdeMasOpcionesSeVeSilenciado() = silenciarDesdeMasOpciones(2f)

    @Test
    fun alCambiarLoQuePasoNoSeEnseniaLoAnteriorMientrasSeGuarda() {
        val estado = estado(conAviso(ResultadoSaliente.SIN_TONO))
        mostrarEnMovil(1f) { PantallaDetalle(estado, FallosDetalle(), acciones) }
        pulsar("Más opciones")
        pulsar("Cambiar lo que pasó")
        esperarPausa()

        pulsar("Nadie contestó")

        compose.onNodeWithText("¿Qué pasó?").assertExists()
        compose.onNodeWithText("Le devolviste la llamada", useUnmergedTree = true).assertDoesNotExist()
    }

    private fun desplazado(): Float = compose
        .onNode(hasScrollAction())
        .fetchSemanticsNode()
        .config[SemanticsProperties.VerticalScrollAxisRange]
        .value()

    @Test
    fun abrirUnaRespondidaEmpiezaArribaYNoSaltaAlRecrearla() {
        val recreacion = StateRestorationTester(compose)
        val estado = estado(contestada(), silenciado = true, respuesta = Respuesta.PUBLICIDAD)
        recreacion.setContent {
            EnMovil(2f, 640.dp) { PantallaDetalle(estado, FallosDetalle(), acciones) }
        }

        compose.waitForIdle()
        assertEquals(0f, desplazado())
        recreacion.emulateSavedInstanceStateRestore()

        compose.waitForIdle()
        assertEquals(0f, desplazado())
    }

    @Test
    fun aLetraNormalElNumeroYLasCuatroOpcionesSeVenSinDesplazar() {
        // A los 640 dp de alto se les quitan las barras del sistema.
        mostrarEnMovil(1f, alto = 568.dp) { PantallaDetalle(estado(contestada()), FallosDetalle(), acciones) }

        listOf("612\u00A0345\u00A0678", "Publicidad", "Estafa", "La conozco", "No lo sé").forEach {
            enteroALaVista(it)
        }
        assertEquals(0f, desplazado())
    }

    @Test
    fun loPlegadoDiceSiEstaAbiertoOCerrado() {
        val llamada =
            contestada().let {
                it.copy(datos = it.datos.copy(nivel = NivelAviso.ROJO, motivos = listOf(Motivos.HORA_PARECIDA)))
            }
        mostrarEnMovil(1f) { PantallaDetalle(estado(llamada), FallosDetalle(), acciones) }

        listOf("Por qué es muy sospechosa", "Más opciones").forEach {
            compose.onNodeWithText(it).performScrollTo().assert(hasStateDescription("Cerrado"))
            pulsar(it)
            compose.onNodeWithText(it).assert(hasStateDescription("Abierto"))
            pulsar(it)
            compose.onNodeWithText(it).assert(hasStateDescription("Cerrado"))
        }
    }
}
