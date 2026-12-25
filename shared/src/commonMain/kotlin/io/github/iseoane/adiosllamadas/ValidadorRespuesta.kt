// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.Respuesta
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

/** Decide qué se puede responder sobre quién llamó. */
class ValidadorRespuesta(
    private val plazos: Plazos,
) {
    /** Opciones que la pantalla puede ofrecer para este evento en este momento. Vacía = caducada. */
    fun opcionesPermitidas(
        evento: EventoLlamada,
        ahora: Instant,
    ): Set<Respuesta> {
        val datos = evento.datos
        val transcurrido = ahora - Instant.fromEpochMilliseconds(datos.instanteMs)
        return when {
            // Los 400 solo admiten «¿No era publicidad?», que no tiene plazo.
            datos.tipoNumero == TipoNumero.COMERCIAL_400 || transcurrido > plazos.RESPUESTA -> emptySet()

            contestada(evento) -> Respuesta.entries.toSet()

            else -> setOf(Respuesta.CONOCIDO)
        }
    }

    /** Falso también si no se pudo medir la duración. */
    fun contestada(evento: EventoLlamada): Boolean {
        val duracion = evento.datos.duracionMs?.milliseconds ?: return false
        return duracion >= plazos.CONTESTADA_MINIMO
    }
}
