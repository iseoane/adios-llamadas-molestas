// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.componentes

import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics

/**
 * Para lo que sale tras pulsar algo: TalkBack lo lee, y la pantalla se mueve hasta él si queda fuera, porque
 * lo que no está a la vista ni se ve ni se lee. Se mueve una vez por [texto]: al girar el móvil o volver a la
 * pantalla, sigue donde estaba.
 */
@Composable
internal fun Modifier.anunciado(texto: String): Modifier {
    val vista = remember { BringIntoViewRequester() }
    var visto by rememberSaveable(texto) { mutableStateOf(false) }
    LaunchedEffect(texto) {
        if (!visto) vista.bringIntoView()
        visto = true
    }
    return bringIntoViewRequester(vista).semantics { liveRegion = LiveRegionMode.Polite }
}
