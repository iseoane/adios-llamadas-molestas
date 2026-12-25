// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import kotlin.time.Duration.Companion.hours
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
    val duracionMs: Long? = null,
)

/**
 * La llamada cuyo resultado se espera. [instanteMs] la identifica; [id] es nulo hasta que el evento
 * está guardado, y [final] guarda lo que se sabe de ella cuando los estados llegan antes.
 * [conversacionDesdeMs] no es nulo mientras se habla en ella y su duración todavía se puede medir.
 */
data class LlamadaPendiente(
    val instanteMs: Long,
    val silenciada: Boolean,
    val id: Long? = null,
    val timbreDesdeMs: Long? = null,
    val final: EstadoFinal? = null,
    val conversacionDesdeMs: Long? = null,
)

/** Como máximo hay una llamada pendiente. [telefono] es el último estado conocido. */
data class Seguimiento(
    val telefono: EstadoTelefono = EstadoTelefono.EN_REPOSO,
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

// Más que cualquier conversación: un fin posterior es de otra llamada o el reloj ha saltado.
private val CONVERSACION_MAXIMA = 12.hours.inWholeMilliseconds

/**
 * Una llamada nueva descarta lo pendiente, también la duración de la que está en curso. Solo queda
 * pendiente la que se registra con [evento] y puede sonar, y solo si el teléfono está en reposo: con
 * otra llamada sonando o en curso, los estados de las dos se confundirían.
 */
fun Seguimiento.alLlegar(evento: DatosEvento?): Seguimiento {
    val enReposo = telefono == EstadoTelefono.EN_REPOSO
    val seSigue = evento != null && evento.resultado != ResultadoLlamada.RECHAZADA && enReposo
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
    val nuevo = copy(telefono = estado)
    val llamada = pendiente
    // Con el resultado ya conocido y sin conversación que medir, los estados que siguen no la cambian.
    val cerrada = llamada?.final != null && llamada.conversacionDesdeMs == null
    return when {
        llamada == null || cerrada -> Transicion(nuevo)
        llamada.final != null -> nuevo.resolver(llamada.alDejarDeHablar(estado, ahoraMs))
        estado == EstadoTelefono.SONANDO -> Transicion(nuevo.copy(pendiente = llamada.alSonar(ahoraMs)))
        estado == EstadoTelefono.DESCOLGADO -> nuevo.resolver(llamada.alContestar(ahoraMs))
        else -> nuevo.resolver(llamada.alTerminar(ahoraMs))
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
    // La duración solo se mide en la llamada a la que se ha visto sonar.
    return copy(
        final = EstadoFinal(ResultadoLlamada.CONTESTADA, timbre),
        conversacionDesdeMs = ahoraMs.takeIf { timbreDesdeMs != null },
    )
}

// Solo el reposo cierra la conversación. Otro estado es de otra llamada, y la duración queda nula.
private fun LlamadaPendiente.alDejarDeHablar(
    estado: EstadoTelefono,
    ahoraMs: Long,
): LlamadaPendiente {
    val duracion =
        conversacionDesdeMs
            ?.let { ahoraMs - it }
            ?.takeIf { estado == EstadoTelefono.EN_REPOSO && it in 0..CONVERSACION_MAXIMA }
    return copy(final = final?.copy(duracionMs = duracion), conversacionDesdeMs = null)
}

// Sin RINGING no se sabe si el fin es de esta llamada: se queda con el resultado que tenía.
private fun LlamadaPendiente.alTerminar(ahoraMs: Long): LlamadaPendiente? {
    val timbre = timbreDesdeMs?.let { ahoraMs - it }?.takeIf { it in 0..TIMBRE_MAXIMO } ?: return null
    val resultado = if (silenciada) ResultadoLlamada.SILENCIADA else ResultadoLlamada.PERDIDA
    return copy(final = EstadoFinal(resultado, timbre))
}

// Se actualiza cuando están el identificador y el resultado, lleguen en el orden que lleguen. Mientras
// se habla sigue pendiente, para completar la duración al terminar.
private fun Seguimiento.resolver(llamada: LlamadaPendiente?): Transicion {
    val id = llamada?.id
    val final = llamada?.final
    if (id == null || final == null) return Transicion(copy(pendiente = llamada))
    val hablando = llamada.takeIf { it.conversacionDesdeMs != null }
    return Transicion(copy(pendiente = hablando), Actualizacion(id, final))
}
