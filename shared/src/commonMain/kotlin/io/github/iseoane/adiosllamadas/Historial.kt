// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.Direccion
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoSaliente
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/** Lo que miran las reglas de puntuación: lo anterior a [llamada] que no es demasiado antiguo. */
internal fun ContextoRegla.historialDe(llamada: LlamadaEntrante): List<EventoLlamada> {
    val desde = Instant.fromEpochMilliseconds(llamada.instanteMs) - Plazos.HISTORIAL_PUNTUACION
    return eventosDesde(desde).filter { it.datos.instanteMs < llamada.instanteMs }
}

internal val EventoLlamada.esEntrante get() = datos.direccion == Direccion.ENTRANTE

/** Si hubo una conversación real, medida al contestar o dicha por el usuario al devolver la llamada. */
internal val EventoLlamada.conConversacion
    get() =
        datos.resultadoSaliente == ResultadoSaliente.CONVERSACION ||
            (datos.duracionMs ?: 0) > Plazos.CONVERSACION_REAL.inWholeMilliseconds

/** Las llamadas de números que el usuario no ha dicho que conoce. Pregunta una vez por número. */
internal fun List<EventoLlamada>.sinConocidos(contexto: ContextoRegla): List<EventoLlamada> {
    val conocidos =
        distinctBy { it.datos.numeroNacional }
            .filter { contexto.respuestaPara(it.datos.comoLlamada())?.respuesta == Respuesta.CONOCIDO }
            .map { it.datos.numeroNacional }
            .toSet()
    return filterNot { it.datos.numeroNacional in conocidos }
}

internal fun DatosEvento.comoLlamada() = LlamadaEntrante(
    numeroOriginal,
    NumeroNormalizado(numeroNacional, null, tipoNumero),
    instanteMs,
)

internal fun momento(
    instanteMs: Long,
    zona: TimeZone,
): LocalDateTime = Instant.fromEpochMilliseconds(instanteMs).toLocalDateTime(zona)
