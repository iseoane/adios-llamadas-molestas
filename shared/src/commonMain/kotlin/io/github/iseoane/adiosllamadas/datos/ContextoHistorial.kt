// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import io.github.iseoane.adiosllamadas.ContextoRegla
import kotlin.time.Clock
import kotlin.time.Instant

/** El historial de la base. Cada consulta se hace en el hilo de quien llama. */
class ContextoHistorial(
    private val baseDatos: BaseDatos,
    private val reloj: Clock,
) : ContextoRegla {
    override val ahora: Instant get() = reloj.now()

    override fun eventosDesde(desde: Instant): List<EventoLlamada> = baseDatos.eventoLlamadaQueries
        .desde(desde.toEpochMilliseconds(), ::aEvento)
        .executeAsList()

    override fun respuestaPara(numeroNacional: String): EtiquetaUsuario? = baseDatos.etiquetaUsuarioQueries
        .masRecientePorNumero(numeroNacional)
        .executeAsOneOrNull()
        ?.run {
            EtiquetaUsuario(
                id = id,
                eventoId = evento_id,
                numeroNacional = numero_nacional,
                respuesta = respuesta,
                instanteLlamadaMs = instante_llamada_ms,
                instanteRespuestaMs = instante_respuesta_ms,
                soloLocal = solo_local,
            )
        }
}
