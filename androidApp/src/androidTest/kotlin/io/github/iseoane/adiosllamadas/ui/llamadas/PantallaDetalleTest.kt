// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.TipoNumero
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.historial.Detalle
import io.github.iseoane.adiosllamadas.ui.tema.TemaAdiosLlamadas
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PantallaDetalleTest {
    @get:Rule
    val compose = createComposeRule()

    private val cambios = mutableListOf<Pair<String, Boolean>>()

    private fun mostrar(
        llamada: EventoLlamada,
        otras: List<EventoLlamada> = emptyList(),
        silenciado: Boolean = false,
        sinGuardar: Boolean = false,
    ) = compose.setContent {
        TemaAdiosLlamadas {
            val estado = EstadoDetalle.Cargado(CALENDARIO, Detalle(llamada, otras), silenciado)
            PantallaDetalle(estado, sinGuardar, alVolver = {}) { numero, silenciar ->
                cambios += numero to silenciar
            }
        }
    }

    private fun noHayNadaDeSilencio() {
        compose.onNodeWithText("Silenciar este número").assertDoesNotExist()
        compose.onNodeWithText("Silenciado").assertDoesNotExist()
        compose.onNodeWithText("Dejar de silenciar").assertDoesNotExist()
    }

    private fun ver(texto: String) {
        compose.onNode(hasScrollAction()).performScrollToNode(hasText(texto, substring = true))
        compose.onNodeWithText(texto, substring = true).assertIsDisplayed()
    }

    @Test
    fun unaDePublicidadSilenciadaDiceQueHizoYPorQueSinCuantoSono() {
        val otras =
            listOf(
                publicidad(3, "2026-12-19T17:02:00"),
                publicidad(2, "2026-12-15T10:20:00"),
                publicidad(1, "2026-12-03T09:00:00"),
            )

        mostrar(publicidad(4, "2026-12-20T10:14:00"), otras)

        compose.onNodeWithText("Volver").assertHeightIsAtLeast(56.dp)
        ver("La app silenció esta llamada: tu móvil no sonó.")
        ver("Hoy, 20 de diciembre, a las 10:14")
        ver("Empieza por 400.")
        compose.onNodeWithText("Cuánto sonó").assertDoesNotExist()
        compose.onNodeWithText("¿No era publicidad?", substring = true).assertDoesNotExist()
        noHayNadaDeSilencio()
        ver("Este número ha llamado 4 veces")
        ver("Ayer, 17:02")
        ver("Martes, 10:20")
        ver("3 de diciembre, 9:00")
    }

    @Test
    fun unDesconocidoSinMedidaDiceQueNoEstaDisponible() {
        mostrar(desconocida(1, "2026-12-18T01:05:00"))

        ver("Este número no estaba en tus contactos. La app dejó sonar la llamada.")
        ver("Viernes, 18 de diciembre, a la 1:05")
        ver("No disponible")
        ver("No hay más llamadas de este número en la app.")
        compose.onNodeWithText("Por qué es publicidad").assertDoesNotExist()
        compose.onNodeWithText("¿Quién era?", substring = true).assertDoesNotExist()
    }

    @Test
    fun unDesconocidoSinSilenciarSePuedeSilenciar() {
        mostrar(desconocida(1, "2026-12-18T01:05:00"))

        ver("Silenciar este número")
        compose.onNodeWithText("Silenciar este número").assertHeightIsAtLeast(56.dp).performClick()
        compose.onNodeWithText("Dejar de silenciar").assertDoesNotExist()
        compose.onNodeWithText("No se ha podido guardar el cambio.").assertDoesNotExist()
        assertEquals(listOf("612345678" to true), cambios)
    }

    @Test
    fun unDesconocidoSilenciadoLoDiceYSePuedeDejarDeSilenciar() {
        mostrar(desconocida(1, "2026-12-18T01:05:00"), silenciado = true)

        ver("Silenciado")
        ver("Dejar de silenciar")
        compose.onNodeWithText("Dejar de silenciar").assertHeightIsAtLeast(56.dp).performClick()
        compose.onNodeWithText("Silenciar este número").assertDoesNotExist()
        assertEquals(listOf("612345678" to false), cambios)
    }

    @Test
    fun elCambioDeSilencioSeAnuncia() {
        mostrar(desconocida(1, "2026-12-18T01:05:00"))

        val anunciado = SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion)
        compose.onNode(anunciado and hasAnyDescendant(hasText("Silenciar este número"))).assertExists()
    }

    @Test
    fun siElCambioNoSePuedeGuardarLoDice() {
        mostrar(desconocida(1, "2026-12-18T01:05:00"), sinGuardar = true)

        ver("No se ha podido guardar el cambio.")
    }

    @Test
    fun unNumeroOcultoNoSePuedeSilenciar() {
        mostrar(sinNumeroNacional(TipoNumero.OCULTO, null))

        ver("No hay más llamadas de este número en la app.")
        noHayNadaDeSilencio()
    }

    @Test
    fun unNumeroInternacionalNoSePuedeSilenciar() {
        mostrar(sinNumeroNacional(TipoNumero.INTERNACIONAL, "+10000000000"))

        ver("No hay más llamadas de este número en la app.")
        noHayNadaDeSilencio()
    }

    @Test
    fun unNumeroSinIdentificarNoSePuedeSilenciar() {
        mostrar(sinNumeroNacional(TipoNumero.DESCONOCIDO, "#"))

        ver("No hay más llamadas de este número en la app.")
        noHayNadaDeSilencio()
    }

    private fun sinNumeroNacional(
        tipo: TipoNumero,
        original: String?,
    ): EventoLlamada {
        val llamada = desconocida(1, "2026-12-18T01:05:00")
        val datos = llamada.datos.copy(tipoNumero = tipo, numeroOriginal = original, numeroNacional = null)
        return llamada.copy(datos = datos)
    }

    @Test
    fun siNoSePuedeLeerLoDiceYSePuedeVolver() {
        compose.setContent {
            TemaAdiosLlamadas {
                PantallaDetalle(EstadoDetalle.NoSePuedeLeer, sinGuardar = false, alVolver = {}) { _, _ -> }
            }
        }

        ver("No se han podido leer tus llamadas.")
        compose.onNodeWithText("Volver").assertIsDisplayed()
    }
}
