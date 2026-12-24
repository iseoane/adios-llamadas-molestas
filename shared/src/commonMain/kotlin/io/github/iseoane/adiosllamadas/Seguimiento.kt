// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/** Estado del teléfono entero, no de una llamada concreta. */
enum class EstadoTelefono {
    SONANDO,
    DESCOLGADO,
    EN_REPOSO,
}

/** Lo que se completa en el evento de una llamada. */
data class EstadoFinal(
    val resultado: ResultadoLlamada,
    val timbreMs: Long?,
)

/**
 * La llamada cuyo resultado se espera. [instanteMs] la identifica; [id] es nulo hasta que el evento
 * está guardado, y [final] guarda lo que se sabe de ella cuando los estados llegan antes.
 */
data class LlamadaPendiente(
    val instanteMs: Long,
    val silenciada: Boolean,
    val id: Long? = null,
    val timbreDesdeMs: Long? = null,
    val final: EstadoFinal? = null,
)

/** Como máximo hay una llamada pendiente. [descolgado] recuerda que el teléfono está en una llamada. */
data class Seguimiento(
    val descolgado: Boolean = false,
    val pendiente: LlamadaPendiente? = null,
)

/** El seguimiento que queda y, si ya se puede, qué completar en el evento [Actualizacion.id]. */
data class Transicion(
    val seguimiento: Seguimiento,
    val actualizacion: Actualizacion? = null,
)

data class Actualizacion(
    val id: Long,
    val final: EstadoFinal,
)

// Android entregó RINGING como mucho 2,3 s después de crear la llamada (docs/notas-estados-llamada.md).
private val MARGEN_RINGING = 10.seconds.inWholeMilliseconds

// Más que lo que una operadora deja sonar: un estado posterior es de otra llamada.
private val TIMBRE_MAXIMO = 3.minutes.inWholeMilliseconds

/**
 * Una llamada nueva descarta lo pendiente. Solo queda pendiente la que se registra con [evento] y
 * puede sonar, y si el teléfono no está ya en otra llamada, cuyos estados se confundirían con los suyos.
 */
fun Seguimiento.alLlegar(evento: DatosEvento?): Seguimiento {
    val seSigue = evento != null && evento.resultado != ResultadoLlamada.RECHAZADA && !descolgado
    val pendiente =
        if (seSigue) {
            LlamadaPendiente(evento.instanteMs, silenciada = evento.resultado == ResultadoLlamada.SILENCIADA)
        } else {
            null
        }
    return copy(pendiente = pendiente)
}

/** El evento de la llamada que llegó en [instanteMs] se ha guardado como [id]. */
fun Seguimiento.alGuardar(
    instanteMs: Long,
    id: Long,
): Transicion {
    val llamada = pendiente?.takeIf { it.instanteMs == instanteMs } ?: return Transicion(this)
    return resolver(llamada.copy(id = id))
}

/** El teléfono pasa a [estado] en [ahoraMs]. Lo que no encaja con la llamada pendiente la descarta. */
fun Seguimiento.alCambiar(
    estado: EstadoTelefono,
    ahoraMs: Long,
): Transicion {
    val nuevo =
        when (estado) {
            EstadoTelefono.SONANDO -> this
            EstadoTelefono.DESCOLGADO -> copy(descolgado = true)
            EstadoTelefono.EN_REPOSO -> copy(descolgado = false)
        }
    val llamada = pendiente
    // Con el resultado ya conocido, los estados que siguen no la cambian.
    if (llamada == null || llamada.final != null) return Transicion(nuevo)
    return when (estado) {
        EstadoTelefono.SONANDO -> Transicion(nuevo.copy(pendiente = llamada.alSonar(ahoraMs)))
        EstadoTelefono.DESCOLGADO -> nuevo.resolver(llamada.alContestar(ahoraMs))
        EstadoTelefono.EN_REPOSO -> nuevo.resolver(llamada.alTerminar(ahoraMs))
    }
}

// Un segundo RINGING es de otra llamada.
private fun LlamadaPendiente.alSonar(ahoraMs: Long): LlamadaPendiente? {
    val encaja = timbreDesdeMs == null && ahoraMs - instanteMs in 0..MARGEN_RINGING
    return copy(timbreDesdeMs = ahoraMs).takeIf { encaja }
}

private fun LlamadaPendiente.alContestar(ahoraMs: Long): LlamadaPendiente? {
    if (ahoraMs - (timbreDesdeMs ?: instanteMs) !in 0..TIMBRE_MAXIMO) return null
    val timbre = timbreDesdeMs?.let { ahoraMs - it }
    return copy(final = EstadoFinal(ResultadoLlamada.CONTESTADA, timbre))
}

// Sin RINGING no se sabe si el fin es de esta llamada: se queda con el resultado que tenía.
private fun LlamadaPendiente.alTerminar(ahoraMs: Long): LlamadaPendiente? {
    val timbre = timbreDesdeMs?.let { ahoraMs - it }?.takeIf { it in 0..TIMBRE_MAXIMO } ?: return null
    val resultado = if (silenciada) ResultadoLlamada.SILENCIADA else ResultadoLlamada.PERDIDA
    return copy(final = EstadoFinal(resultado, timbre))
}

// Se actualiza cuando están el identificador y el resultado, lleguen en el orden que lleguen.
private fun Seguimiento.resolver(llamada: LlamadaPendiente?): Transicion {
    val id = llamada?.id
    val final = llamada?.final
    if (id == null || final == null) return Transicion(copy(pendiente = llamada))
    return Transicion(copy(pendiente = null), Actualizacion(id, final))
}
