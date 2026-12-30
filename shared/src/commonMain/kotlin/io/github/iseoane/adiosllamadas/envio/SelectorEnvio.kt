// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.envio

import io.github.iseoane.adiosllamadas.EstadoAgenda
import io.github.iseoane.adiosllamadas.Motivos
import io.github.iseoane.adiosllamadas.NivelAviso
import io.github.iseoane.adiosllamadas.Plazos
import io.github.iseoane.adiosllamadas.TipoNumero
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.EtiquetaUsuario
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.esEntrante
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/**
 * Lo que hace falta saber de una llamada para decidir si se comparte.
 *
 * [respuesta] es la que se dio sobre esta llamada; [respuestaDelNumero], la última que dice algo de su número.
 * También son del número [silenciadoAMano], [huboConversacion] (alguna de más de un minuto) y
 * [yaMarcadoConOtroIdentificador]: en los últimos 90 días se envió una respuesta sobre él con un secreto
 * distinto del que lleva esta llamada. [agenda] se mira justo antes de enviar. [enviada] es lo último que se
 * mandó de la llamada, [confirmada] si el servidor contestó e [idEnvio] su identificador aleatorio.
 * [marcaEnElServidor]: el servidor puede tener una respuesta sobre ella, aunque [enviada] no la lleve.
 */
data class CandidataEnvio(
    val evento: EventoLlamada,
    val idEnvio: String,
    val orden: Int,
    val agenda: EstadoAgenda,
    val respuesta: EtiquetaUsuario? = null,
    val respuestaDelNumero: Respuesta? = null,
    val silenciadoAMano: Boolean = false,
    val huboConversacion: Boolean = false,
    val yaMarcadoConOtroIdentificador: Boolean = false,
    val enviada: LlamadaCompartida? = null,
    val confirmada: Boolean = true,
    val marcaEnElServidor: Boolean = false,
)

/** Qué hacer con una llamada en este envío. */
sealed interface DecisionEnvio {
    /** Mandarla, por primera vez o corregida. */
    data class Enviar(
        val llamada: LlamadaCompartida,
    ) : DecisionEnvio

    /** El servidor la tiene y ya no debe tenerla. */
    data object DarDeBaja : DecisionEnvio

    /** Nada en este envío. En el siguiente se vuelve a decidir: puede haber cambiado la respuesta o el plazo. */
    data object Nada : DecisionEnvio
}

/** Decide qué llamadas salen del móvil, cuándo y con qué datos. */
class SelectorEnvio(
    private val plazos: Plazos,
) {
    /**
     * [colaborarDesde] es cuándo se dio el permiso para compartir por última vez, nulo si no está dado. Sin
     * permiso, o sin poder mirar la agenda, no sale ningún dato, pero sí las bajas. Una marca retirada que no
     * se puede corregir se borra con su llamada.
     */
    fun decidir(
        candidata: CandidataEnvio,
        colaborarDesde: Instant?,
        ahora: Instant,
    ): DecisionEnvio {
        val puedeSalir = colaborarDesde != null && candidata.agenda == EstadoAgenda.FUERA
        val enviada = candidata.enviada
        return when {
            !candidata.seComparte -> if (enviada == null) DecisionEnvio.Nada else DecisionEnvio.DarDeBaja

            enviada != null && candidata.marcaRetirada ->
                candidata.retirarMarca(enviada, colaborarDesde.takeIf { puedeSalir }, ahora)

            !puedeSalir || !candidata.enPlazo(ahora) -> DecisionEnvio.Nada

            enviada != null ->
                if (candidata.puedeRepetirse(colaborarDesde)) candidata.correccion(enviada) else DecisionEnvio.Nada

            candidata.llegada > colaborarDesde -> DecisionEnvio.Enviar(candidata.aCompartir())

            else -> DecisionEnvio.Nada
        }
    }

    // [colaborarDesde] es nulo si ahora no puede salir nada. La marca no se queda en el servidor por eso.
    private fun CandidataEnvio.retirarMarca(
        enviada: LlamadaCompartida,
        colaborarDesde: Instant?,
        ahora: Instant,
    ): DecisionEnvio {
        // Confirmada, sin respuesta y con la marca aún puesta: el servidor no admitió la corrección.
        val corregible = !confirmada || enviada.respuesta != null
        val sale = colaborarDesde != null && corregible && enPlazo(ahora) && puedeRepetirse(colaborarDesde)
        return if (sale) correccion(enviada) else DecisionEnvio.DarDeBaja
    }

    // Sin respuesta del servidor puede que no la tenga, y mandarla sería como la primera vez: solo si es
    // posterior al permiso.
    private fun CandidataEnvio.puedeRepetirse(colaborarDesde: Instant) = confirmada || llegada > colaborarDesde

    // Una llamada marcada sale desde que se responde. Las demás esperan a que ya no se pueda decir «Alguien que
    // conozco». Cambiar la respuesta de una enviada, también para retirarla, es una corrección: no espera.
    private fun CandidataEnvio.enPlazo(ahora: Instant): Boolean {
        val respondida = respuesta?.takeIf { it.respuesta in LlamadaCompartida.RESPUESTAS || enviada != null }
        return if (respondida != null) {
            ahora <= Instant.fromEpochMilliseconds(respondida.instanteRespuestaMs) + plazos.ENVIO_REINTENTOS
        } else {
            val desde = llegada + plazos.RESPUESTA
            ahora > desde && ahora <= desde + plazos.ENVIO_REINTENTOS
        }
    }

    // El servidor solo admite que cambie la respuesta.
    private fun CandidataEnvio.correccion(enviada: LlamadaCompartida): DecisionEnvio {
        val corregida = enviada.copy(respuesta = respuestaACompartir)
        return if (corregida == enviada && confirmada) DecisionEnvio.Nada else DecisionEnvio.Enviar(corregida)
    }

    private fun CandidataEnvio.aCompartir(): LlamadaCompartida {
        val datos = evento.datos
        return LlamadaCompartida(
            id = idEnvio,
            numero = checkNotNull(datos.numeroNacional),
            hora = llegada.toString().take(LARGO_HASTA_LA_HORA),
            orden = orden,
            resultado = datos.resultado,
            conversacion = conversacion(datos),
            timbreSegundos = datos.timbreMs?.let { (it / MS_POR_SEGUNDO).roundToInt().coerceIn(0, TIMBRE_MAXIMO_S) },
            respuesta = respuestaACompartir,
            puntuacion = datos.puntuacion.takeUnless { cuentaLoQueNoSeComparte || contoLaLista },
            senales = datos.senales intersect LlamadaCompartida.SENALES,
        )
    }

    private fun conversacion(datos: DatosEvento): ConversacionCompartida {
        val duracion = (datos.duracionMs ?: 0).milliseconds
        return when {
            duracion < plazos.CONTESTADA_MINIMO -> ConversacionCompartida.NINGUNA
            duracion <= plazos.CONVERSACION_REAL -> ConversacionCompartida.CORTA
            else -> ConversacionCompartida.LARGA
        }
    }

    private companion object {
        /** `2026-12-20T10`. */
        const val LARGO_HASTA_LA_HORA = 13
        const val TIMBRE_MAXIMO_S = 300
        val MS_POR_SEGUNDO = 1.seconds.inWholeMilliseconds.toDouble()
    }
}

private val MOTIVOS_DE_MARCA = setOf(Motivos.MARCASTE_PUBLICIDAD, Motivos.MARCASTE_ESTAFA)

private val CandidataEnvio.llegada get() = Instant.fromEpochMilliseconds(evento.datos.instanteMs)

// Sin contar si la agenda se pudo mirar: una llamada ya enviada no se borra porque falte ese permiso.
private val CandidataEnvio.seComparte: Boolean
    get() {
        val loConoce = respuestaDelNumero == Respuesta.CONOCIDO || respuesta?.respuesta == Respuesta.CONOCIDO
        val excluida = loConoce || silenciadoAMano || agenda == EstadoAgenda.EN_AGENDA
        val valida = evento.esEntrante && evento.datos.numeroNacional != null
        return valida && !excluida && numeroCompartible
    }

private val CandidataEnvio.numeroCompartible: Boolean
    get() {
        val marcado = respuestaDelNumero in LlamadaCompartida.RESPUESTAS
        return when (evento.datos.tipoNumero) {
            TipoNumero.COMERCIAL_400 -> true

            TipoNumero.MOVIL -> marcado || !huboConversacion

            // Muchos fijos son de médicos, colegios o administraciones. El aviso por la lista no abre la
            // puerta: al servidor no vuelve lo que vino de él.
            TipoNumero.GEOGRAFICO -> marcado || (avisoPropio && !huboConversacion)

            TipoNumero.GRATUITO,
            TipoNumero.TARIFA_ESPECIAL,
            TipoNumero.OCULTO,
            TipoNumero.DESCONOCIDO,
            TipoNumero.INTERNACIONAL,
            -> false
        }
    }

private val CandidataEnvio.contoLaLista get() = Motivos.VARIAS_PERSONAS in evento.datos.motivos

private val CandidataEnvio.avisoPropio get() = evento.datos.nivel != NivelAviso.NINGUNO && !contoLaLista

private val CandidataEnvio.marcaRetirada: Boolean
    get() {
        val puedeTenerla = marcaEnElServidor || enviada?.respuesta != null
        return puedeTenerla && respuesta?.respuesta !in LlamadaCompartida.RESPUESTAS
    }

private val CandidataEnvio.respuestaACompartir: Respuesta?
    get() = respuesta?.respuesta?.takeIf { it in LlamadaCompartida.RESPUESTAS && !yaMarcadoConOtroIdentificador }

// La puntuación suma por haber devuelto la llamada, resta por haber hablado y es la máxima si la persona ya
// había marcado el número: enviarla lo contaría.
private val CandidataEnvio.cuentaLoQueNoSeComparte: Boolean
    get() {
        val datos = evento.datos
        return datos.senales.any { it !in LlamadaCompartida.SENALES } || datos.motivos.any { it in MOTIVOS_DE_MARCA }
    }

/**
 * El puesto de [evento] entre las llamadas recibidas en su misma hora, en UTC, empezando por 1. [recibidas] son
 * las que hay registradas de esa hora, se compartan o no: así el puesto no cambia si una sale antes que otra.
 */
fun ordenEnSuHora(
    evento: EventoLlamada,
    recibidas: List<EventoLlamada>,
): Int {
    fun hora(llamada: EventoLlamada) = llamada.datos.instanteMs.floorDiv(1.hours.inWholeMilliseconds)

    val porLlegada = compareBy<EventoLlamada>({ it.datos.instanteMs }, { it.id })
    val anteriores =
        recibidas.count { it.esEntrante && hora(it) == hora(evento) && porLlegada.compare(it, evento) < 0 }
    return (anteriores + 1).coerceAtMost(ORDEN_MAXIMO)
}

private const val ORDEN_MAXIMO = 999
