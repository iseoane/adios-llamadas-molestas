// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.tema

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Tokens de la paleta de docs/03-pantallas-fase1.md; los demás se añaden al usarlos.
private val fondo = Color(0xFFF4F5F7)
private val tinta = Color(0xFF15181D)

private val coloresClaros = lightColorScheme(
    background = fondo,
    onBackground = tinta,
)

@Composable
fun TemaAdiosLlamadas(contenido: @Composable () -> Unit) {
    MaterialTheme(colorScheme = coloresClaros, content = contenido)
}
