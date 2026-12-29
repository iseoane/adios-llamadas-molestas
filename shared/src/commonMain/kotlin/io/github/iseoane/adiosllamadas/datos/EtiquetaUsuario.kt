// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

/** Lo que el usuario dice de quién le llamó. */
enum class Respuesta {
    PUBLICIDAD,
    ESTAFA,
    CONOCIDO,
    NO_LO_SE,
}

/**
 * La respuesta del usuario sobre una llamada. [instanteLlamadaMs] y [instanteRespuestaMs] son
 * milisegundos desde la época Unix; una respuesta [soloLocal] no sale nunca del móvil.
 */
data class EtiquetaUsuario(
    val id: Long,
    val eventoId: Long,
    val numeroNacional: String?,
    val respuesta: Respuesta,
    val instanteLlamadaMs: Long,
    val instanteRespuestaMs: Long,
    val soloLocal: Boolean,
)
