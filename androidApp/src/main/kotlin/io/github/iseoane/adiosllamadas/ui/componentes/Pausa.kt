// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.componentes

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

// Más que lo que separa dos pulsaciones seguidas.
private const val PAUSA_MS = 1_000L

/**
 * Para los botones que cambian de sitio al pulsarlos: la segunda de dos pulsaciones seguidas iría a otro.
 *
 * Devuelve una función que hace lo que se le pasa, salvo durante un segundo tras lo último que hizo o tras
 * lo que cambió después en la pantalla, que es [visible].
 */
@Composable
fun conPausa(visible: Any?): (() -> Unit) -> Unit {
    var pedidoMs by remember { mutableStateOf<Long?>(null) }
    val cambioMs = remember(visible) { SystemClock.uptimeMillis() }
    return { accion ->
        val ahoraMs = SystemClock.uptimeMillis()
        val enPausa = pedidoMs?.let { ahoraMs - maxOf(it, cambioMs) < PAUSA_MS } == true
        if (!enPausa) {
            pedidoMs = ahoraMs
            accion()
        }
    }
}
