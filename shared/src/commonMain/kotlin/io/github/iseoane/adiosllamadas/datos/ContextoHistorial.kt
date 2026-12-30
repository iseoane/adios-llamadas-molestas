// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import io.github.iseoane.adiosllamadas.ContextoRegla
import io.github.iseoane.adiosllamadas.LlamadaEntrante
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * El historial de la base. Cada consulta se hace en el hilo de quien llama. [alFallar] recibe el error de mirar
 * la lista de números marcados, que no sale de aquí: la llamada se evalúa como sin lista.
 */
class ContextoHistorial(
    private val baseDatos: BaseDatos,
    private val reloj: Clock,
    private val alFallar: (Throwable) -> Unit = {},
) : ContextoRegla {
    override val ahora: Instant get() = reloj.now()

    override fun eventosDesde(desde: Instant): List<EventoLlamada> = baseDatos.eventoLlamadaQueries
        .desde(desde.toEpochMilliseconds(), ::aEvento)
        .executeAsList()

    override fun respuestaPara(llamada: LlamadaEntrante): EtiquetaUsuario? = baseDatos
        .respuestaMasReciente(llamada.numero.nacional, llamada.numeroOriginal)
        ?.aEtiqueta()

    override fun enLista(llamada: LlamadaEntrante): Boolean {
        val numero = llamada.numero.nacional ?: return false
        return runCatching { baseDatos.estaEnLista(numero, ahora) }.onFailure(alFallar).getOrDefault(false)
    }
}

internal fun Etiqueta_usuario.aEtiqueta() = EtiquetaUsuario(
    id = id,
    eventoId = evento_id,
    numeroNacional = numero_nacional,
    respuesta = respuesta,
    instanteLlamadaMs = instante_llamada_ms,
    instanteRespuestaMs = instante_respuesta_ms,
    soloLocal = solo_local,
)

/**
 * La última respuesta que dice algo de un número, sin contar «No lo sé». Los que no tienen número nacional,
 * como los extranjeros, se buscan tal como llegaron.
 */
internal fun BaseDatos.respuestaMasReciente(
    numeroNacional: String?,
    numeroOriginal: String?,
): Etiqueta_usuario? = when {
    numeroNacional != null -> etiquetaUsuarioQueries.masRecientePorNumero(numeroNacional)
    numeroOriginal != null -> etiquetaUsuarioQueries.masRecientePorNumeroOriginal(numeroOriginal)
    else -> null
}?.executeAsOneOrNull()
