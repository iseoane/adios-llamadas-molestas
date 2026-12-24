// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

/**
 * Llamada que evalúan las reglas.
 *
 * [numeroOriginal] es el texto tal como llega del sistema, nulo si no hay; [instanteMs] son los
 * milisegundos desde la época Unix en que llega la llamada.
 */
data class LlamadaEntrante(
    val numeroOriginal: String?,
    val numero: NumeroNormalizado,
    val instanteMs: Long,
)
