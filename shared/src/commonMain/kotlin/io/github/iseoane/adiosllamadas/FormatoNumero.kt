// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

private const val CIFRAS_POR_GRUPO = 3

/**
 * El número tal como se enseña: un [numeroNacional] en grupos de tres («400 123 456») y, si no lo
 * hay (internacional, corto o no reconocido), el [numeroOriginal] completo. Nulo si no hay ninguno.
 */
fun formatearNumero(
    numeroOriginal: String?,
    numeroNacional: String?,
): String? = numeroNacional?.chunked(CIFRAS_POR_GRUPO)?.joinToString(" ") ?: numeroOriginal
