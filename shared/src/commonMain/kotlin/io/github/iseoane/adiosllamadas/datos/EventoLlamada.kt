// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.TipoNumero

enum class Direccion {
    ENTRANTE,
}

enum class ResultadoLlamada {
    CONTESTADA,
    PERDIDA,
    SILENCIADA,
    RECHAZADA,
    DESCONOCIDO,
}

enum class ModoAplicado {
    SILENCIAR,
    RECHAZAR,
    AVISAR,
    NINGUNO,
}

/**
 * Lo que se guarda de una llamada.
 *
 * [instanteMs] son los milisegundos desde la época Unix en que llega la llamada; [timbreMs] es lo
 * que sonó, nulo si no se pudo medir; [puntuacion] va de 0 a 100.
 */
data class DatosEvento(
    val numeroOriginal: String?,
    val numeroNacional: String?,
    val tipoNumero: TipoNumero,
    val direccion: Direccion,
    val instanteMs: Long,
    val timbreMs: Long?,
    val resultado: ResultadoLlamada,
    val modoAplicado: ModoAplicado,
    val puntuacion: Int,
    val categoria: Categoria,
    val motivos: List<String>,
)

/** Llamada del historial, con el identificador que le dio la base. */
data class EventoLlamada(
    val id: Long,
    val datos: DatosEvento,
)
