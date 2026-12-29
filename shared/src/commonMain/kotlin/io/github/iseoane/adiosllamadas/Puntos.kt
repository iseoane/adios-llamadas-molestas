// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import kotlin.math.roundToInt

/** Acumula las señales que cuentan para una regla. */
internal class Puntos {
    private var suma = 0.0
    private val motivos = mutableListOf<String>()
    private val senales = mutableSetOf<Senal>()

    /** Las señales en contra no llevan [motivo]: los motivos explican el aviso. */
    fun anotar(
        senal: Senal,
        puntos: Double,
        motivo: String? = null,
    ) {
        suma += puntos
        senales += senal
        motivo?.let(motivos::add)
    }

    /** Nulo si no ha contado ninguna señal. */
    fun resultado(): ResultadoRegla? = senales
        .takeIf { it.isNotEmpty() }
        ?.let { ResultadoRegla(suma.roundToInt(), motivos, Categoria.NINGUNA, senales = it) }
}
