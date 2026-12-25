// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import io.github.iseoane.adiosllamadas.Plazos
import io.github.iseoane.adiosllamadas.TipoNumero
import io.github.iseoane.adiosllamadas.ValidadorRespuesta
import io.github.iseoane.adiosllamadas.historial.numeroSilenciable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.time.Clock
import kotlin.time.Instant

/** Qué ha pasado al responder sobre una llamada. */
sealed interface ResultadoRespuesta {
    /** No se ha guardado nada: la llamada no existe o ya no admite esa respuesta. */
    data object NoPermitida : ResultadoRespuesta

    /**
     * [silenciado] dice si el número ha quedado silenciado. Es falso, también con publicidad o estafa, si la
     * llamada no tiene número nacional o si el usuario ya lo había dejado de silenciar.
     */
    data class Guardada(
        val silenciado: Boolean,
    ) : ResultadoRespuesta
}

/**
 * Guarda quién dice el usuario que le llamó. Cada respuesta se guarda junto con su efecto sobre
 * [silenciados], o no se guarda ninguno de los dos.
 */
class RepositorioRespuestas(
    private val silenciados: RepositorioSilenciados,
    baseDatos: () -> BaseDatos,
    private val reloj: Clock,
    private val despachador: CoroutineDispatcher,
) {
    private val base by lazy(baseDatos)
    private val validador = ValidadorRespuesta(Plazos)

    /** Responde, o cambia la respuesta, sobre la llamada [eventoId]. Los plazos se cuentan hasta ahora. */
    suspend fun responder(
        eventoId: Long,
        respuesta: Respuesta,
    ): ResultadoRespuesta = silenciados.cambiar { base ->
        val evento = base.evento(eventoId)
        val ahora = reloj.now()
        if (evento == null || respuesta !in validador.opcionesPermitidas(evento, ahora)) {
            ResultadoRespuesta.NoPermitida
        } else {
            val anterior = base.etiquetaUsuarioQueries.porEvento(eventoId).executeAsOneOrNull()?.respuesta
            val soloLocal = respuesta == Respuesta.CONOCIDO && !validador.contestada(evento)
            base.guardar(evento, respuesta, ahora, soloLocal)
            val numero = evento.datos.numeroSilenciable
            ResultadoRespuesta.Guardada(numero != null && base.silenciarSegun(evento, numero, anterior, ahora))
        }
    }

    /**
     * «¿No era publicidad?» sobre el 400 de la llamada [eventoId], sin plazo: sus siguientes llamadas
     * suenan. Devuelve falso, sin guardar nada, si no es la llamada de un 400.
     */
    suspend fun noEraPublicidad(eventoId: Long): Boolean = silenciados.cambiar { base ->
        val evento = base.evento(eventoId)?.takeIf { it.datos.tipoNumero == TipoNumero.COMERCIAL_400 }
        if (evento != null) base.guardar(evento, Respuesta.CONOCIDO, reloj.now(), soloLocal = true)
        evento != null
    }

    /** La respuesta guardada sobre la llamada [eventoId], nula si no hay. Vuelve a emitir cuando cambia. */
    fun respuestaDe(eventoId: Long): Flow<Respuesta?> = base.etiquetaUsuarioQueries
        .porEvento(eventoId)
        .asFlow()
        .mapToOneOrNull(despachador)
        .map { it?.respuesta }

    /** Los números 400 que el usuario dijo que no eran publicidad. Vuelve a emitir cuando cambian. */
    val numerosQueNoSonPublicidad: Flow<Set<String>>
        get() = base.etiquetaUsuarioQueries
            .numerosRespondidos(TipoNumero.COMERCIAL_400, Respuesta.CONOCIDO)
            .asFlow()
            .mapToList(despachador)
            .map { numeros -> numeros.filterNotNull().toSet() }

    /** Si lo último que dijo el usuario del número de [evento] es que lo conoce. */
    suspend fun esConocido(evento: DatosEvento): Boolean = withContext(despachador) {
        val ultima = base.respuestaMasReciente(evento.numeroNacional, evento.numeroOriginal)
        ultima?.respuesta == Respuesta.CONOCIDO
    }

    private fun BaseDatos.evento(id: Long) = eventoLlamadaQueries.porId(id, ::aEvento).executeAsOneOrNull()

    private fun BaseDatos.guardar(
        evento: EventoLlamada,
        respuesta: Respuesta,
        ahora: Instant,
        soloLocal: Boolean,
    ) {
        val ahoraMs = ahora.toEpochMilliseconds()
        if (etiquetaUsuarioQueries.porEvento(evento.id).executeAsOneOrNull() == null) {
            etiquetaUsuarioQueries.insertar(
                evento_id = evento.id,
                numero_nacional = evento.datos.numeroNacional,
                respuesta = respuesta,
                instante_llamada_ms = evento.datos.instanteMs,
                instante_respuesta_ms = ahoraMs,
                solo_local = soloLocal,
            )
        } else {
            etiquetaUsuarioQueries.cambiar(respuesta, ahoraMs, soloLocal, evento.id)
        }
    }

    // Devuelve si [numero] queda silenciado.
    private fun BaseDatos.silenciarSegun(
        evento: EventoLlamada,
        numero: String,
        anterior: Respuesta?,
        ahora: Instant,
    ): Boolean {
        val etiqueta = etiquetaUsuarioQueries.porEvento(evento.id).executeAsOne()
        val consultas = numeroSilenciadoQueries
        when (etiqueta.respuesta) {
            Respuesta.PUBLICIDAD, Respuesta.ESTAFA -> {
                // Cambiar entre publicidad y estafa no deshace un «Dejar de silenciar».
                val loDeshizo = anterior in ACUSACIONES && consultas.estaActivo(numero).executeAsOneOrNull() == false
                if (!loDeshizo) {
                    consultas.silenciar(numero, OrigenSilencio.MARCADO, etiqueta.id, ahora.toEpochMilliseconds())
                }
            }

            Respuesta.CONOCIDO -> consultas.dejarDeSilenciar(numero)

            Respuesta.NO_LO_SE -> Unit
        }
        return consultas.estaActivo(numero).executeAsOneOrNull() == true
    }

    private companion object {
        val ACUSACIONES = setOf(Respuesta.PUBLICIDAD, Respuesta.ESTAFA)
    }
}
