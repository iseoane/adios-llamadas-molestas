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
 * lo que cambió después en la pantalla, que es [visible]. Con [alLlegar], tampoco durante el primer segundo:
 * la primera de las dos pulsaciones pudo ser en la pantalla anterior.
 */
@Composable
fun conPausa(
    visible: Any?,
    alLlegar: Boolean = false,
): (() -> Unit) -> Unit {
    var pedidoMs by remember { mutableStateOf<Long?>(null) }
    val cambioMs = remember(visible) { SystemClock.uptimeMillis() }
    return { accion ->
        val ahoraMs = SystemClock.uptimeMillis()
        val desdeMs = pedidoMs?.let { maxOf(it, cambioMs) } ?: cambioMs.takeIf { alLlegar }
        val enPausa = desdeMs != null && ahoraMs - desdeMs < PAUSA_MS
        if (!enPausa) {
            pedidoMs = ahoraMs
            accion()
        }
    }
}
