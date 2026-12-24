// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.componentes

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import io.github.iseoane.adiosllamadas.ui.tema.Letra

/** Lo que no se ha podido hacer tras pulsar algo. TalkBack lo lee en cuanto sale. */
@Composable
fun TextoDeFallo(texto: String) {
    Text(texto, Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = Letra.dato)
}
