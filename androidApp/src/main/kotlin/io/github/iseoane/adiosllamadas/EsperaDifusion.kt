// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import android.content.BroadcastReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.seconds

// El sistema da unos 10 s; con la base atascada se suelta la difusión antes.
private val PLAZO = 8.seconds

/**
 * Mantiene el proceso vivo después de volver de `onReceive`, hasta que acaba [trabajo]. Se llama desde
 * `onReceive`. [trabajo] sigue aunque venza el plazo.
 */
fun BroadcastReceiver.esperar(trabajo: Job) {
    val pendiente = goAsync()
    CoroutineScope(Dispatchers.Default).launch {
        withTimeoutOrNull(PLAZO) { trabajo.join() }
        pendiente.finish()
    }
}
