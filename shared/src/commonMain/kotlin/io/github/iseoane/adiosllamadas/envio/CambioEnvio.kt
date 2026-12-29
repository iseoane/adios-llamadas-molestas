// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.envio

/** Lo que hay que decirle al servidor de la llamada [eventoId]. */
internal sealed interface CambioEnvio {
    val eventoId: Long

    data class Mandar(
        override val eventoId: Long,
        val llamada: LlamadaCompartida,
    ) : CambioEnvio

    data class Borrar(
        override val eventoId: Long,
        val idEnvio: String,
    ) : CambioEnvio
}

/** Lo que admite el servidor en cada lote, según `contrato/README.md`. */
internal const val MAXIMO_POR_LOTE = 100
internal const val MAXIMO_RESPUESTAS_POR_LOTE = 20

/** Reparte [cambios] en lotes que el servidor admite, sin cambiar el orden. */
internal fun enLotes(cambios: List<CambioEnvio>): List<List<CambioEnvio>> {
    val lotes = mutableListOf<MutableList<CambioEnvio>>()
    var respuestas = 0
    for (cambio in cambios) {
        val conRespuesta = cambio is CambioEnvio.Mandar && cambio.llamada.respuesta != null
        val cabe =
            lotes.isNotEmpty() &&
                lotes.last().size < MAXIMO_POR_LOTE &&
                !(conRespuesta && respuestas == MAXIMO_RESPUESTAS_POR_LOTE)
        if (!cabe) {
            lotes += mutableListOf<CambioEnvio>()
            respuestas = 0
        }
        lotes.last() += cambio
        if (conRespuesta) respuestas++
    }
    return lotes
}
