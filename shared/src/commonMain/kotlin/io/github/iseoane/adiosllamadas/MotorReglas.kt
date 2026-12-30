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
     *
     * La lista de números marcados por otras personas no es una regla: cuenta después de sumar, en móviles y
     * fijos, y no si la persona descartó o marcó el número. Con ella hay aviso aunque ninguna regla opine,
     * con [Motivos.VARIAS_PERSONAS] el primero.
     */
    fun evaluar(
        llamada: LlamadaEntrante,
        contexto: ContextoRegla,
    ): Evaluacion {
        val compartido = ContextoConMemoria(contexto)
        val opiniones = reglas.mapNotNull { it.evaluar(llamada, compartido) }
        val descartada = opiniones.any { it.descarta }
        val delUsuario = opiniones.any { it.delUsuario }
        val enLista = !descartada && !delUsuario && sePuntua(llamada.numero.tipo) && contexto.enLista(llamada)
        if (descartada || (opiniones.isEmpty() && !enLista)) return Evaluacion.SIN_OPINION
        val suma = if (delUsuario) PUNTUACION_MAXIMA else opiniones.sumOf { it.puntuacion }
        val delMovil = suma.coerceIn(PUNTUACION_MINIMA, PUNTUACION_MAXIMA)
        val senales = opiniones.flatMap { it.senales }.filter { it.aFavor || !delUsuario }.toSet()
        val nivelDelMovil = nivelDeAviso(llamada.numero.tipo, delMovil, senales, delUsuario)
        val puntuacion = if (enLista) conLaLista(delMovil, nivelDelMovil) else delMovil
        val nivel = if (enLista) nivelConLaLista(llamada.numero.tipo, senales) else nivelDelMovil
        val porLaLista = listOfNotNull(Motivos.VARIAS_PERSONAS.takeIf { enLista })
        val porElNivel = if (nivel == NivelAviso.NINGUNO) Categoria.NINGUNA else Categoria.SOSPECHOSA
        return Evaluacion(
            puntuacion = puntuacion,
            motivos = (porLaLista + opiniones.flatMap { it.motivos }).distinct(),
            categoria = (opiniones.map { it.categoria } + porElNivel).maxBy(DE_MENOS_A_MAS_GRAVE::indexOf),
            senales = senales,
            nivel = nivel,
        )
    }

    private fun conLaLista(
        delMovil: Int,
        nivelDelMovil: NivelAviso,
    ): Int {
        val minima = maxOf(delMovil, PUNTUACION_EN_LA_LISTA)
        val extra = if (nivelDelMovil == NivelAviso.NINGUNO) 0 else EXTRA_POR_AVISAR_YA
        return (minima + extra).coerceAtMost(PUNTUACION_MAXIMA)
    }

    private fun nivelConLaLista(
        tipo: TipoNumero,
        senales: Set<Senal>,
    ) = if (tipo == TipoNumero.MOVIL && Senal.CONVERSACION_REAL !in senales) NivelAviso.ROJO else NivelAviso.AMARILLO

    private class ContextoConMemoria(
        private val contexto: ContextoRegla,
    ) : ContextoRegla by contexto {
        private val consultas = mutableMapOf<Instant, List<EventoLlamada>>()

        override fun eventosDesde(desde: Instant) = consultas.getOrPut(desde) { contexto.eventosDesde(desde) }
    }

    companion object {
        const val PUNTUACION_MINIMA = 0
        const val PUNTUACION_MAXIMA = 100

        private const val PUNTUACION_EN_LA_LISTA = 80
        private const val EXTRA_POR_AVISAR_YA = 10

        private val DE_MENOS_A_MAS_GRAVE =
            listOf(Categoria.NINGUNA, Categoria.SOSPECHOSA, Categoria.COMERCIAL, Categoria.ESTAFA)
    }
}
