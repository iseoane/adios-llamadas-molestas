// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

/** Criterio que [MotorReglas] aplica a una llamada entrante. */
interface Regla {
    val id: String

    /** Devuelve nulo si la regla no tiene nada que decir de la llamada. */
    fun evaluar(
        llamada: LlamadaEntrante,
        contexto: ContextoRegla,
    ): ResultadoRegla?
}

data class ResultadoRegla(
    val puntuacion: Int,
    val motivos: List<String>,
    val categoria: Categoria,
)

enum class Categoria {
    COMERCIAL,
    SOSPECHOSA,
    NINGUNA,
}
