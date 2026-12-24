// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

enum class TipoNumero {
    COMERCIAL_400,
    MOVIL,
    GRATUITO,
    TARIFA_ESPECIAL,
    GEOGRAFICO,
    OCULTO,
    DESCONOCIDO,
    INTERNACIONAL,
}

/**
 * Resultado de [NormalizadorTelefono].
 *
 * - Número español reconocido: [nacional] son los 9 dígitos y [e164] es `+34` seguido de ellos.
 * - [TipoNumero.INTERNACIONAL]: [nacional] es nulo y [e164] es `+` y el número completo.
 * - [TipoNumero.OCULTO] y [TipoNumero.DESCONOCIDO]: los dos son nulos; el texto original lo conserva
 *   quien llama.
 */
data class NumeroNormalizado(
    val nacional: String?,
    val e164: String?,
    val tipo: TipoNumero,
)
