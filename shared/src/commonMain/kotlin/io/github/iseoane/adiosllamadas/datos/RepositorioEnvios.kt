// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import io.github.iseoane.adiosllamadas.EstadoAgenda
import io.github.iseoane.adiosllamadas.Plazos
import io.github.iseoane.adiosllamadas.conConversacion
import io.github.iseoane.adiosllamadas.envio.CandidataEnvio
import io.github.iseoane.adiosllamadas.envio.LlamadaCompartida
import io.github.iseoane.adiosllamadas.envio.ordenEnSuHora
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/** Una llamada que quizá haya que enviar, corregir o borrar, y el secreto con el que se haría. */
class CandidataConSecreto(
    val candidata: CandidataEnvio,
    val identificador: Identificador,
)

/**
 * Las llamadas que tiene el servidor y las que se le podrían enviar. [estaEnAgenda] devuelve nulo si no lo puede
 * comprobar; puede bloquear.
 */
class RepositorioEnvios(
    baseDatos: () -> BaseDatos,
    private val despachador: CoroutineDispatcher,
    private val estaEnAgenda: (String) -> Boolean?,
    private val nuevoId: () -> String,
) {
    private val base by lazy(baseDatos)

    /**
     * Sin un secreto con el que enviar no hay ninguna. La agenda de los números ya enviados se consulta
     * siempre; la de los demás, solo con [mirarTodas], y si no queda sin comprobar.
     */
    suspend fun candidatas(
        ahora: Instant,
        mirarTodas: Boolean,
    ): List<CandidataConSecreto> = withContext(despachador) {
        val utilizables =
            base.identificadorQueries
                .todos()
                .executeAsList()
                .filter { it.estado == EstadoIdentificador.EN_VIGOR || it.estado == EstadoIdentificador.RETIRADO }
                .associateBy { it.id }
        if (utilizables.isEmpty()) return@withContext emptyList()
        val enVigor = utilizables.values.firstOrNull { it.estado == EstadoIdentificador.EN_VIGOR }
        val guardados = base.envioQueries.todos().executeAsList()
        val envios = guardados.map { Enviada(it, LlamadaCompartida.deJson(it.contenido)) }
        val porEvento = envios.associateBy { it.envio.evento_id }
        val numeros = mutableMapOf<String, LoDelNumero>()

        // Más antiguas no pueden estar en plazo, ni aunque se respondiera en el último momento.
        val desde = ahora - Plazos.RESPUESTA - Plazos.ENVIO_REINTENTOS
        base.eventoLlamadaQueries.paraCompartir(desde.toEpochMilliseconds(), ::aEvento).executeAsList().mapNotNull {
            val enviada = porEvento[it.id]
            val identificador = if (enviada == null) enVigor else utilizables[enviada.envio.identificador_id]
            identificador?.let { secreto ->
                val numero = checkNotNull(it.datos.numeroNacional)
                val delNumero = numeros.getOrPut(numero) { leerNumero(numero, envios, mirarTodas) }
                CandidataConSecreto(candidata(it, enviada, delNumero, secreto), secreto)
            }
        }
    }

    private class Enviada(
        val envio: Envio,
        val llamada: LlamadaCompartida,
    )

    private class LoDelNumero(
        val respuesta: Respuesta?,
        val silenciadoAMano: Boolean,
        val huboConversacion: Boolean,
        val agenda: EstadoAgenda,
        /** Los secretos con los que se ha enviado una respuesta sobre él. */
        val marcadoCon: Set<Long>,
    )

    private fun leerNumero(
        numero: String,
        envios: List<Enviada>,
        mirarTodas: Boolean,
    ) = LoDelNumero(
        respuesta = base.respuestaMasReciente(numero, numeroOriginal = null)?.respuesta,
        silenciadoAMano =
        base.numeroSilenciadoQueries.activos().executeAsList().any {
            it.numero_nacional == numero && it.origen == OrigenSilencio.MANUAL
        },
        huboConversacion =
        base.eventoLlamadaQueries.porNumeroNacional(numero, ::aEvento).executeAsList().any { it.conConversacion },
        agenda =
        if (mirarTodas || envios.any { it.llamada.numero == numero }) {
            comprobarAgenda(numero)
        } else {
            EstadoAgenda.SIN_COMPROBAR
        },
        marcadoCon =
        envios
            .filter { it.llamada.numero == numero && it.envio.quiza_marcada }
            .map { it.envio.identificador_id }
            .toSet(),
    )

    // Escrito de las dos formas en que puede estar guardado. Ante la duda, sin comprobar.
    private fun comprobarAgenda(numero: String): EstadoAgenda {
        val formas = listOf(numero, "+34$numero").map { runCatching { estaEnAgenda(it) }.getOrNull() }
        return when {
            true in formas -> EstadoAgenda.EN_AGENDA
            null in formas -> EstadoAgenda.SIN_COMPROBAR
            else -> EstadoAgenda.FUERA
        }
    }

    private fun candidata(
        evento: EventoLlamada,
        enviada: Enviada?,
        delNumero: LoDelNumero,
        identificador: Identificador,
    ): CandidataEnvio {
        val etiqueta = base.etiquetaUsuarioQueries.porEvento(evento.id).executeAsOneOrNull()
        return CandidataEnvio(
            evento = evento,
            idEnvio = enviada?.envio?.id_envio ?: nuevoId(),
            orden = enviada?.llamada?.orden ?: orden(evento),
            agenda = delNumero.agenda,
            respuesta = etiqueta?.aEtiqueta(),
            respuestaDelNumero = delNumero.respuesta,
            silenciadoAMano = delNumero.silenciadoAMano,
            huboConversacion = delNumero.huboConversacion,
            yaMarcadoConOtroIdentificador = delNumero.marcadoCon.any { it != identificador.id },
            enviada = enviada?.llamada,
            confirmada = enviada?.envio?.confirmado ?: false,
            marcaEnElServidor = enviada?.envio?.quiza_marcada ?: false,
        )
    }

    private fun orden(evento: EventoLlamada): Int {
        val hora = 1.hours.inWholeMilliseconds
        val inicio = evento.datos.instanteMs.floorDiv(hora) * hora
        val recibidas = base.eventoLlamadaQueries.entre(inicio, inicio + hora, ::aEvento).executeAsList()
        return ordenEnSuHora(evento, recibidas)
    }

    /**
     * Guarda lo que se va a mandar, por identificador de llamada, antes de mandarlo: si se pierde la respuesta,
     * se sabe que el servidor puede tenerlo.
     */
    suspend fun anotar(
        llamadas: Map<Long, LlamadaCompartida>,
        identificador: Identificador,
        ahora: Instant,
    ) = withContext(despachador) {
        base.transaction {
            val marcadas =
                base.envioQueries.todos().executeAsList().filter { it.quiza_marcada }.map { it.evento_id }.toSet()
            for ((eventoId, llamada) in llamadas) {
                base.envioQueries.guardar(
                    evento_id = eventoId,
                    id_envio = llamada.id,
                    identificador_id = identificador.id,
                    enviado_ms = ahora.toEpochMilliseconds(),
                    contenido = llamada.aJson().toString(),
                    quiza_marcada = llamada.respuesta != null || eventoId in marcadas,
                )
            }
        }
    }

    /** Antes de pedir las bajas: sin respuesta, no se sabe si el servidor sigue teniendo las llamadas. */
    suspend fun anotarBajas(eventos: Collection<Long>) {
        withContext(despachador) { base.envioQueries.desconfirmar(eventos) }
    }

    /**
     * El servidor contestó por las llamadas [confirmadas] y no tiene, o ya no tiene, las [olvidadas]. De las
     * [sinMarca] se sabe además que ya no tiene respuesta.
     */
    suspend fun cerrar(
        confirmadas: Collection<Long> = emptyList(),
        olvidadas: Collection<Long> = emptyList(),
        sinMarca: Collection<Long> = emptyList(),
    ) = withContext(despachador) {
        base.transaction {
            base.envioQueries.confirmar(confirmadas)
            base.envioQueries.quitarMarca(sinMarca)
            base.envioQueries.borrar(olvidadas)
        }
    }
}
