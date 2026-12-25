// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.Respuesta

/** Aplica lo que el propio usuario dijo de ese número. */
object ReglaRespuestaUsuario : Regla {
    override val id = "respuesta_usuario"

    override fun evaluar(
        llamada: LlamadaEntrante,
        contexto: ContextoRegla,
    ): ResultadoRegla? {
        val numero = llamada.numero.nacional ?: return null
        return when (contexto.respuestaPara(numero)?.respuesta) {
            Respuesta.PUBLICIDAD -> marcado(Motivos.MARCASTE_PUBLICIDAD, Categoria.SOSPECHOSA)
            Respuesta.ESTAFA -> marcado(Motivos.MARCASTE_ESTAFA, Categoria.ESTAFA)
            Respuesta.CONOCIDO -> ResultadoRegla(0, emptyList(), Categoria.NINGUNA, descarta = true)
            Respuesta.NO_LO_SE, null -> null
        }
    }

    private fun marcado(
        motivo: String,
        categoria: Categoria,
    ) = ResultadoRegla(MotorReglas.PUNTUACION_MAXIMA, listOf(motivo), categoria)
}
