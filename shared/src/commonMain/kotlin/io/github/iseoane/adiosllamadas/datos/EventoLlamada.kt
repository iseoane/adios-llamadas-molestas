// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.NivelAviso
import io.github.iseoane.adiosllamadas.TipoNumero

enum class Direccion {
    ENTRANTE,
    SALIENTE,
}

/** Qué pasó con una llamada [Direccion.SALIENTE]. */
enum class ResultadoSaliente {
    CONVERSACION,
    SIN_RESPUESTA,
    SIN_TONO,
    DESCONOCIDO,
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
 * que sonó, nulo si no se pudo medir; [puntuacion] va de 0 a 100. [duracionMs] es el tiempo conectado,
 * nulo si no se pudo medir o no se contestó; [resultadoSaliente] solo lo tienen las salientes;
 * [notificacionPregunta] dice si ya se mostró «¿Quién te ha llamado?»; [nivel] es el de aviso que tenía
 * la llamada al llegar.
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
    val duracionMs: Long? = null,
    val resultadoSaliente: ResultadoSaliente? = null,
    val notificacionPregunta: Boolean = false,
    val nivel: NivelAviso = NivelAviso.NINGUNO,
)

/** Llamada del historial, con el identificador que le dio la base. */
data class EventoLlamada(
    val id: Long,
    val datos: DatosEvento,
)
