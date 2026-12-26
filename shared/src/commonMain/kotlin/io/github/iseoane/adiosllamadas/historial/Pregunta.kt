// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.historial

import io.github.iseoane.adiosllamadas.Plazos
import io.github.iseoane.adiosllamadas.TipoNumero
import io.github.iseoane.adiosllamadas.ValidadorRespuesta
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.Respuesta
import kotlin.time.Instant

/** Lo que el detalle de una llamada pregunta al usuario. */
sealed interface Pregunta {
    /** De un número que no se puede reconocer si vuelve a llamar no se pregunta nada. */
    data object Ninguna : Pregunta

    /**
     * «¿Quién era?». [respuesta] es la guardada sobre esta llamada. [opciones] vacía: ya no se puede
     * responder ni cambiar. [hastaMs] es el último instante en que se puede.
     */
    data class QuienEra(
        val respuesta: Respuesta?,
        val opciones: Set<Respuesta>,
        val contestada: Boolean,
        val hastaMs: Long,
    ) : Pregunta

    /** «¿No era publicidad?», de un 400. [avisado]: el usuario ya dijo que ese número no lo era. */
    data class Publicidad(
        val avisado: Boolean,
    ) : Pregunta
}

private val validador = ValidadorRespuesta(Plazos)

/**
 * La pregunta sobre [evento] en el instante [ahora]. [noSonPublicidad] son los números 400 que el usuario
 * dijo que no eran publicidad.
 */
fun preguntaSobre(
    evento: EventoLlamada,
    respuesta: Respuesta?,
    noSonPublicidad: Set<String>,
    ahora: Instant,
): Pregunta {
    val datos = evento.datos
    val reconocible =
        datos.numeroNacional != null || datos.numeroOriginal.orEmpty().any { it.isDigit() }
    return when {
        datos.tipoNumero == TipoNumero.COMERCIAL_400 ->
            Pregunta.Publicidad(avisado = datos.numeroNacional in noSonPublicidad)

        datos.tipoNumero == TipoNumero.OCULTO || !reconocible -> Pregunta.Ninguna

        else ->
            Pregunta.QuienEra(
                respuesta = respuesta,
                opciones = validador.opcionesPermitidas(evento, ahora),
                contestada = validador.contestada(evento),
                hastaMs = datos.instanteMs + Plazos.RESPUESTA.inWholeMilliseconds,
            )
    }
}

/**
 * La llamada por la que el historial pregunta «¿Quién era?»: la primera de [sinRespuesta], que va de la más
 * reciente a la más antigua, sobre la que en [ahora] se puede responder cualquier cosa. Nula si no hay.
 */
fun llamadaPorResponder(
    sinRespuesta: List<EventoLlamada>,
    ahora: Instant,
): EventoLlamada? = sinRespuesta.firstOrNull { evento ->
    val pregunta = preguntaSobre(evento, respuesta = null, noSonPublicidad = emptySet(), ahora = ahora)
    pregunta is Pregunta.QuienEra && pregunta.opciones.containsAll(Respuesta.entries)
}
