// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.componentes

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.iseoane.adiosllamadas.ui.tema.Letra

/** Lo que no se ha podido hacer tras pulsar algo. Se enseña y TalkBack lo lee en cuanto sale. */
@Composable
fun TextoDeFallo(texto: String) {
    Text(texto, Modifier.anunciado(texto), style = Letra.dato)
}
