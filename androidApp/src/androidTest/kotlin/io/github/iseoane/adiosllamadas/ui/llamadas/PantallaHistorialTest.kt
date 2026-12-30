// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.then
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.NivelAviso
import io.github.iseoane.adiosllamadas.TipoNumero
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.historial.Historial
import io.github.iseoane.adiosllamadas.historial.ResumenSemanal
import io.github.iseoane.adiosllamadas.historial.agruparPorDia
import io.github.iseoane.adiosllamadas.ui.bienvenida.EstadoBienvenida
import io.github.iseoane.adiosllamadas.ui.bienvenida.EstadoPaso
import io.github.iseoane.adiosllamadas.ui.tema.TemaAdiosLlamadas
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PantallaHistorialTest {
    @get:Rule
    val compose = createComposeRule()

    private val abiertas = mutableListOf<Long>()
    private var ajustes = 0

    private val llamadas =
        listOf(
            desconocida(3, "2026-12-20T10:41:00"),
            publicidad(2, "2026-12-19T17:02:00"),
            publicidad(1, "2026-12-18T10:20:00"),
        )

    private fun mostrar(
        historial: Lectura<Historial>,
        escalaLetra: Float = 1f,
        permisos: EstadoBienvenida = TODO_CONCEDIDO,
        medida: DpSize? = null,
        oferta: OfertaDeAvisar? = null,
    ) = compose.setContent {
        val letra = DeviceConfigurationOverride.FontScale(escalaLetra)
        val pantalla = medida?.let { DeviceConfigurationOverride.ForcedSize(it) then letra } ?: letra
        DeviceConfigurationOverride(pantalla) {
            TemaAdiosLlamadas {
                PantallaHistorial(
                    historial,
                    permisos,
                    AccionesHistorial(abrir = { abiertas += it }, llegarAlFinal = {}, ajustes = { ajustes++ }),
                    oferta = oferta,
                )
            }
        }
    }

    private fun historial(
        resumen: ResumenSemanal = ResumenSemanal(frenadas = 2, sonaron = 0),
    ) = leido(llamadas, resumen)

    private fun leido(
        llamadas: List<EventoLlamada>,
        resumen: ResumenSemanal,
        pendiente: EventoLlamada? = null,
    ) = Lectura.Hecha(
        Historial(CALENDARIO, CALENDARIO.agruparPorDia(llamadas), resumen, llamadas.size, hayMas = false, pendiente),
    )

    @Test
    fun laTarjetaDeAvisarDejaVerloODejarlo() {
        var vistas = 0
        var dejadas = 0
        mostrar(historial(), oferta = OfertaDeAvisar(alVer = { vistas++ }, alDejarlo = { dejadas++ }))

        compose.onNodeWithText("¿Compartes con otros usuarios?").assertIsDisplayed()
        compose.onNodeWithText("Ver").assertHeightIsAtLeast(56.dp).performClick()
        compose.onNodeWithText("Ahora no").assertHeightIsAtLeast(56.dp).performClick()

        compose.runOnIdle { assertEquals(listOf(1, 1), listOf(vistas, dejadas)) }
    }

    @Test
    fun sinOfertaNoHayTarjeta() {
        mostrar(historial())

        compose.onNodeWithText("¿Compartes con otros usuarios?").assertDoesNotExist()
    }

    @Test
    fun agrupaPorDiaYCadaFilaSeLeeComoUnaFrase() {
        mostrar(historial())

        compose.onNode(isHeading() and hasText("Hoy")).assertIsDisplayed()
        compose.onNode(isHeading() and hasText("Ayer")).assertIsDisplayed()
        compose.onNode(isHeading() and hasText("Viernes, 18 de diciembre")).assertIsDisplayed()
        compose.onNodeWithContentDescription("Número desconocido, 612 345 678, Contestaste, 10:41.".conGruposUnidos())
            .assertHeightIsAtLeast(56.dp)
            .performClick()
        compose.onNodeWithContentDescription("Publicidad, 400 123 456, No sonó, 17:02.".conGruposUnidos())
            .performClick()

        assertEquals(listOf(3L, 2L), abiertas)
    }

    @Test
    fun laFilaDeUnaSospechosaDiceElNivelGuardado() {
        val amarilla = desconocida(2, "2026-12-20T10:41:00", numero = "912345678")
        val roja = desconocida(1, "2026-12-20T10:20:00")
        mostrar(
            leido(
                listOf(
                    amarilla.copy(datos = amarilla.datos.copy(nivel = NivelAviso.AMARILLO)),
                    roja.copy(datos = roja.datos.copy(nivel = NivelAviso.ROJO)),
                ),
                ResumenSemanal(0, 0),
            ),
        )

        val filas =
            listOf(
                "Número desconocido, 912 345 678, Contestaste, 10:41. Llamada sospechosa.",
                "Número desconocido, 612 345 678, Contestaste, 10:20. Llamada muy sospechosa.",
            )
        filas.forEach { compose.onNodeWithContentDescription(it.conGruposUnidos()).assertIsDisplayed() }
    }

    @Test
    fun elBotonDeAjustesSeAlcanzaTambienConLaLetraAl200() {
        mostrar(historial(), escalaLetra = 2f)

        compose.onNodeWithText("Ajustes").assertIsDisplayed().assertHeightIsAtLeast(56.dp).performClick()

        assertEquals(1, ajustes)
    }

    @Test
    fun conTodoConcedidoDiceQueProtegeYCuantasHaFrenado() {
        mostrar(historial())

        compose.onNodeWithText("Protección activada").assertIsDisplayed().assert(hasClickAction().not())
        compose.onNodeWithText("2 llamadas frenadas esta semana", substring = true).assertIsDisplayed()
        compose.onNodeWithText("sonó", substring = true).assertDoesNotExist()
    }

    @Test
    fun siAlgunaDePublicidadSonoLoDice() {
        mostrar(historial(ResumenSemanal(frenadas = 1, sonaron = 2)))

        compose.onNodeWithText("1 llamada frenada esta semana", substring = true).assertIsDisplayed()
        compose.onNodeWithText("2 llamadas de publicidad sonaron.", substring = true).assertIsDisplayed()
    }

    @Test
    fun sinElRolNoDiceQueProtegeYLlevaAAjustes() {
        mostrar(historial(), permisos = TODO_CONCEDIDO.copy(filtrar = EstadoPaso.PENDIENTE))

        compose.onNodeWithText("Protección activada").assertDoesNotExist()
        compose.onNodeWithText("Protección desactivada")
            .assertTextContains("Toca para activarla")
            .assertHeightIsAtLeast(56.dp)
            .performClick()
        assertEquals(1, ajustes)
    }

    @Test
    fun siFaltaUnPermisoLoDiceYLlevaAAjustes() {
        mostrar(historial(), permisos = TODO_CONCEDIDO.copy(contactos = EstadoPaso.PENDIENTE))

        compose.onNodeWithText("Protección activada").assertDoesNotExist()
        compose.onNodeWithText("Falta algún permiso").performClick()
        assertEquals(1, ajustes)
    }

    @Test
    fun laPreguntaPendienteDiceElNumeroYAbreSuLlamada() {
        mostrar(leido(llamadas, ResumenSemanal(0, 0), pendiente = llamadas.first()))

        compose.onNodeWithText("¿Quién era?")
            .assertTextContains("612 345 678".conGruposUnidos())
            .assertHeightIsAtLeast(56.dp)
            .performClick()

        assertEquals(listOf(3L), abiertas)
    }

    @Test
    fun sinPreguntaPendienteNoPreguntaQuienEra() {
        mostrar(historial())

        compose.onNodeWithText("¿Quién era?").assertDoesNotExist()
    }

    @Test
    fun enUnaPantallaPequenaSeVenTresLlamadasSinDesplazar() {
        mostrar(
            leido(llamadas, ResumenSemanal(2, 0), pendiente = llamadas.first()),
            medida = DpSize(360.dp, 640.dp),
        )

        listOf("10:41", "17:02", "10:20").forEach {
            compose.onNode(hasContentDescription(it, substring = true)).assertIsDisplayed()
        }
    }

    @Test
    fun unNumeroOcultoSeDice() {
        val oculta = desconocida(1, "2026-12-20T10:41:00")
        val sinNumero = oculta.datos.copy(numeroOriginal = null, numeroNacional = null, tipoNumero = TipoNumero.OCULTO)
        mostrar(leido(listOf(oculta.copy(datos = sinNumero)), ResumenSemanal(0, 0)))

        compose.onNodeWithContentDescription("Número desconocido, Número oculto, Contestaste, 10:41.")
            .assertIsDisplayed()
    }

    @Test
    fun sinLlamadasSaleElTextoDeHistorialVacioYLoDeLosContactos() {
        mostrar(leido(emptyList(), ResumenSemanal(0, 0)))

        compose.onNodeWithText("Aún no hay llamadas de números desconocidos.").assertIsDisplayed()
        compose.onNodeWithText("Las llamadas de tus contactos suenan", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Ninguna llamada de publicidad frenada", substring = true).assertIsDisplayed()
    }

    @Test
    fun siNoSePuedeLeerLoDiceYNoAseguraQueProtege() {
        mostrar(Lectura.Fallida)

        compose.onNodeWithText("No se han podido leer tus llamadas.", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Aún no hay llamadas", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Protección activada").assertDoesNotExist()
    }

    @Test
    fun conLaLetraAl200SeLlegaATodo() {
        mostrar(historial(), escalaLetra = 2f)

        val ultima = "Publicidad, 400 123 456, No sonó, 10:20.".conGruposUnidos()
        compose.onNode(hasScrollAction()).performScrollToNode(hasContentDescription(ultima))
        compose.onNodeWithContentDescription(ultima).assertIsDisplayed()
    }
}

private val TODO_CONCEDIDO =
    EstadoBienvenida(EstadoPaso.HECHO, EstadoPaso.HECHO, EstadoPaso.HECHO, EstadoPaso.HECHO)

/** El número va en pantalla con espacios que no dejan partirlo. */
private fun String.conGruposUnidos() = replace(Regex("(?<=\\d) (?=\\d)"), "\u00A0")
