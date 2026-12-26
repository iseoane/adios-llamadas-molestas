// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui

import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertTrue

/** Un fragmento de cada párrafo de la explicación de los bloqueos ajenos, en su orden. */
val PARRAFOS_DE_BLOQUEOS =
    listOf(
        "Tu móvil, tu operadora u otra app pueden bloquear",
        "las llamadas 400 pueden no llegar a esta app",
        "Puedes revisarlo en los ajustes de la app Teléfono",
        "pueden volver a sonar otras llamadas",
    )

/** Cada texto está más abajo que el anterior, se vea ahora o haya que desplazarse. */
fun ComposeContentTestRule.comprobarOrden(textos: List<String>) {
    val alturas = textos.map { onNodeWithText(it, substring = true).getUnclippedBoundsInRoot().top }
    assertTrue("Desordenados: $alturas", alturas.zipWithNext().all { (antes, despues) -> despues - antes > 0.dp })
}
