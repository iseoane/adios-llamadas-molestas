// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout

private const val PLAZO_MS = 5_000L

/**
 * Espera a que [condicion] se cumpla, mirando cada poco. Vale también para un estado de Compose sin pantalla,
 * en el que `snapshotFlow` no se entera de los cambios.
 */
internal fun esperarHasta(condicion: () -> Boolean) = runBlocking {
    withTimeout(PLAZO_MS) { while (!condicion()) delay(20) }
}
