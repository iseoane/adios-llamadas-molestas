// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.NivelAviso
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.historial.Historial
import io.github.iseoane.adiosllamadas.historial.ResumenSemanal
import io.github.iseoane.adiosllamadas.historial.agruparPorDia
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
    ) = compose.setContent {
        DeviceConfigurationOverride(DeviceConfigurationOverride.FontScale(escalaLetra)) {
            TemaAdiosLlamadas {
                PantallaHistorial(
                    historial,
                    alAbrir = { abiertas += it },
                    alLlegarAlFinal = {},
                    alAjustes = { ajustes++ },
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
    ) = Lectura.Hecha(
        Historial(CALENDARIO, CALENDARIO.agruparPorDia(llamadas), resumen, llamadas.size, hayMas = false),
    )

    private fun verEnLaLista(texto: String) = compose.onNode(hasScrollAction()).performScrollToNode(hasText(texto))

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
    fun elResumenDiceLasFrenadasYSiNoSonoNinguna() {
        mostrar(historial())

        compose.onNodeWithText("2 llamadas de publicidad frenadas", substring = true).assertIsDisplayed()
        compose.onNodeWithText("No ha sonado ninguna.", substring = true).assertIsDisplayed()
    }

    @Test
    fun elResumenNoDiceQueNoSonoNingunaSiAlgunaSono() {
        mostrar(historial(ResumenSemanal(frenadas = 1, sonaron = 2)))

        compose.onNodeWithText("1 llamada de publicidad frenada", substring = true).assertIsDisplayed()
        compose.onNodeWithText("2 sonaron.", substring = true).assertIsDisplayed()
        compose.onNodeWithText("No ha sonado ninguna.", substring = true).assertDoesNotExist()
    }

    @Test
    fun sinLlamadasSaleElTextoDeHistorialVacio() {
        mostrar(leido(emptyList(), ResumenSemanal(0, 0)))

        compose.onNodeWithText("Aún no hay llamadas de números desconocidos.").assertIsDisplayed()
        compose.onNodeWithText("Esta semana", substring = true).assertDoesNotExist()
    }

    @Test
    fun siNoSePuedeLeerLoDiceYNoDaElHistorialPorVacio() {
        mostrar(Lectura.Fallida)

        compose.onNodeWithText("No se han podido leer tus llamadas.", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Aún no hay llamadas", substring = true).assertDoesNotExist()
    }

    @Test
    fun conLaLetraAl200SeLlegaATodo() {
        mostrar(historial(), escalaLetra = 2f)

        val ultima = "Publicidad, 400 123 456, No sonó, 10:20.".conGruposUnidos()
        compose.onNode(hasScrollAction()).performScrollToNode(hasContentDescription(ultima))
        compose.onNodeWithContentDescription(ultima).assertIsDisplayed()
        verEnLaLista(
            "Las llamadas de tus contactos suenan y no aparecen aquí. " +
                "La única excepción puede ser un número 400.",
        )
    }
}

/** El número va en pantalla con espacios que no dejan partirlo. */
private fun String.conGruposUnidos() = replace(Regex("(?<=\\d) (?=\\d)"), "\u00A0")
