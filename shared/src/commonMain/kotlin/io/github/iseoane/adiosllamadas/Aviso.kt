// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.historial.Conversacion

/** Qué se le cuenta a la persona de una llamada. */
enum class TipoAviso {
    SILENCIADA,
    COLGADA,

    /** Una llamada de publicidad que suena. */
    PUBLICIDAD,
    DESCONOCIDO,

    /** Una llamada que suena con nivel amarillo. */
    SOSPECHOSA,

    /** Una llamada que suena con nivel rojo. */
    MUY_SOSPECHOSA,

    /** Una llamada de un número que el usuario silenció. */
    SILENCIADA_POR_TI,
    SILENCIADA_MARCADA_PUBLICIDAD,
    SILENCIADA_MARCADA_ESTAFA,
}

/**
 * Aviso de una llamada. [numero] ya viene formateado y [instanteMs], los milisegundos desde la época
 * Unix en que llegó la llamada, distingue el aviso de los de otras llamadas. [motivo] es el primero de
 * los que explican su nivel, si lo tiene.
 */
data class Aviso(
    val tipo: TipoAviso,
    val numero: String,
    val instanteMs: Long,
    val motivo: String? = null,
)

/** La pregunta «¿Quién te ha llamado?» sobre la llamada guardada como [idLlamada]. */
data class AvisoPregunta(
    val idLlamada: Long,
    /** Ya formateado. */
    val numero: String,
    val conversacion: Conversacion.Hablada,
    /** Cuándo llegó la llamada: identifica su aviso. */
    val instanteMs: Long,
)

/** Enseña los avisos a la persona. */
interface Avisador {
    fun mostrar(aviso: Aviso)

    /** Une un aviso ya mostrado con la llamada que se ha guardado como [idLlamada]. */
    fun enlazar(
        aviso: Aviso,
        idLlamada: Long,
    )
}

/**
 * El aviso que toca, o nulo si no hay que avisar. [evento] es lo que se registra de la llamada y
 * [respuesta], lo que de verdad se le ha respondido al sistema.
 *
 * Sin evento no se avisa: es un contacto, un número oculto o uno que puede ser de un contacto.
 */
fun tipoDeAviso(
    evento: DatosEvento?,
    respuesta: RespuestaFiltrado,
    avisarDesconocidos: Boolean,
): TipoAviso? = when {
    evento == null -> null

    evento.categoria == Categoria.COMERCIAL ->
        when (respuesta) {
            RespuestaFiltrado.SILENCIAR -> TipoAviso.SILENCIADA
            RespuestaFiltrado.COLGAR -> TipoAviso.COLGADA
            RespuestaFiltrado.PERMITIR -> TipoAviso.PUBLICIDAD
        }

    // Fuera de las comerciales, solo se silencian los números que el usuario eligió.
    respuesta == RespuestaFiltrado.SILENCIAR ->
        when {
            Motivos.SILENCIADO_PUBLICIDAD in evento.motivos -> TipoAviso.SILENCIADA_MARCADA_PUBLICIDAD
            Motivos.SILENCIADO_ESTAFA in evento.motivos -> TipoAviso.SILENCIADA_MARCADA_ESTAFA
            else -> TipoAviso.SILENCIADA_POR_TI
        }

    evento.nivel == NivelAviso.ROJO -> TipoAviso.MUY_SOSPECHOSA

    evento.nivel == NivelAviso.AMARILLO -> TipoAviso.SOSPECHOSA

    avisarDesconocidos -> TipoAviso.DESCONOCIDO

    else -> null
}
