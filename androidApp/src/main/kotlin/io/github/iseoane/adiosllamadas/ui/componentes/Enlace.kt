// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.componentes

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.ui.tema.Letra

/** Un botón que se ve como un texto subrayado. */
@Composable
internal fun Enlace(
    texto: String,
    color: Color,
    alPulsar: () -> Unit,
) {
    TextButton(alPulsar, Modifier.heightIn(min = 56.dp)) {
        Text(texto, color = color, textDecoration = TextDecoration.Underline, style = Letra.boton)
    }
}
