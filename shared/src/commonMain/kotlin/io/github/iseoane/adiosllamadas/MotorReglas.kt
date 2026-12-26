// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import kotlin.time.Instant

/** Lo que [MotorReglas] concluye de una llamada. */
data class Evaluacion(
    val puntuacion: Int,
    val motivos: List<String>,
    val categoria: Categoria,
    val senales: Set<Senal> = emptySet(),
    val nivel: NivelAviso = NivelAviso.NINGUNO,
) {
    companion object {
        val SIN_OPINION = Evaluacion(MotorReglas.PUNTUACION_MINIMA, emptyList(), Categoria.NINGUNA)
    }
}

/** Evalúa una llamada con todas las [reglas] y combina sus resultados. */
class MotorReglas(
    private val reglas: List<Regla>,
) {
    /**
     * La puntuación es la suma, limitada a [PUNTUACION_MINIMA]..[PUNTUACION_MAXIMA], o la máxima si el
     * usuario marcó el número: nada de lo que deduce la app lo rebaja. Los motivos
     * siguen el orden de las reglas, sin repetir; la categoría es la más grave, y [Categoria.SOSPECHOSA]
     * como poco si hay aviso. Si ninguna regla opina, o si alguna descarta el número, el resultado es
     * [Evaluacion.SIN_OPINION]. Las reglas que piden las mismas llamadas comparten la consulta.
     */
    fun evaluar(
        llamada: LlamadaEntrante,
        contexto: ContextoRegla,
    ): Evaluacion {
        val compartido = ContextoConMemoria(contexto)
        val opiniones = reglas.mapNotNull { it.evaluar(llamada, compartido) }
        if (opiniones.isEmpty() || opiniones.any { it.descarta }) return Evaluacion.SIN_OPINION
        val delUsuario = opiniones.any { it.delUsuario }
        val suma = if (delUsuario) PUNTUACION_MAXIMA else opiniones.sumOf { it.puntuacion }
        val puntuacion = suma.coerceIn(PUNTUACION_MINIMA, PUNTUACION_MAXIMA)
        val senales = opiniones.flatMap { it.senales }.filter { it.aFavor || !delUsuario }.toSet()
        val nivel = nivelDeAviso(llamada.numero.tipo, puntuacion, senales, delUsuario)
        val porElNivel = if (nivel == NivelAviso.NINGUNO) Categoria.NINGUNA else Categoria.SOSPECHOSA
        return Evaluacion(
            puntuacion = puntuacion,
            motivos = opiniones.flatMap { it.motivos }.distinct(),
            categoria = (opiniones.map { it.categoria } + porElNivel).maxBy(DE_MENOS_A_MAS_GRAVE::indexOf),
            senales = senales,
            nivel = nivel,
        )
    }

    private class ContextoConMemoria(
        private val contexto: ContextoRegla,
    ) : ContextoRegla by contexto {
        private val consultas = mutableMapOf<Instant, List<EventoLlamada>>()

        override fun eventosDesde(desde: Instant) = consultas.getOrPut(desde) { contexto.eventosDesde(desde) }
    }

    companion object {
        const val PUNTUACION_MINIMA = 0
        const val PUNTUACION_MAXIMA = 100

        private val DE_MENOS_A_MAS_GRAVE =
            listOf(Categoria.NINGUNA, Categoria.SOSPECHOSA, Categoria.COMERCIAL, Categoria.ESTAFA)
    }
}
