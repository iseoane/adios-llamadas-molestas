// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

/** Evalúa una llamada con todas las [reglas] y combina sus resultados. */
class MotorReglas(
    private val reglas: List<Regla>,
) {
    /**
     * La puntuación es la suma, limitada a [PUNTUACION_MINIMA]..[PUNTUACION_MAXIMA]; los motivos
     * siguen el orden de las reglas, sin repetir; la categoría es la más grave. Si ninguna regla
     * opina, o si alguna descarta el número, el resultado es la puntuación mínima, sin motivos y
     * [Categoria.NINGUNA].
     */
    fun evaluar(
        llamada: LlamadaEntrante,
        contexto: ContextoRegla,
    ): ResultadoRegla {
        val opiniones = reglas.mapNotNull { it.evaluar(llamada, contexto) }
        val resultados = if (opiniones.any { it.descarta }) emptyList() else opiniones
        return ResultadoRegla(
            puntuacion = resultados.sumOf { it.puntuacion }.coerceIn(PUNTUACION_MINIMA, PUNTUACION_MAXIMA),
            motivos = resultados.flatMap { it.motivos }.distinct(),
            categoria = resultados.map { it.categoria }.maxByOrNull(DE_MENOS_A_MAS_GRAVE::indexOf) ?: Categoria.NINGUNA,
        )
    }

    companion object {
        const val PUNTUACION_MINIMA = 0
        const val PUNTUACION_MAXIMA = 100

        private val DE_MENOS_A_MAS_GRAVE =
            listOf(Categoria.NINGUNA, Categoria.SOSPECHOSA, Categoria.COMERCIAL, Categoria.ESTAFA)
    }
}
