// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import io.github.iseoane.adiosllamadas.AvisoPregunta
import io.github.iseoane.adiosllamadas.Plazos
import io.github.iseoane.adiosllamadas.TipoNumero
import io.github.iseoane.adiosllamadas.ValidadorRespuesta
import io.github.iseoane.adiosllamadas.formatearNumero
import io.github.iseoane.adiosllamadas.historial.Conversacion
import io.github.iseoane.adiosllamadas.historial.Pregunta
import io.github.iseoane.adiosllamadas.historial.conversacion
import io.github.iseoane.adiosllamadas.historial.numeroSilenciable
import io.github.iseoane.adiosllamadas.historial.preguntaSobre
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

    /**
     * Responde, o cambia la respuesta, sobre la llamada [eventoId]. Los plazos se cuentan hasta ahora.
     *
     * Con [desdeAviso], repetir la respuesta guardada no la vuelve a guardar y se cuenta lo que hay: es un
     * toque repetido en la notificación.
     */
    suspend fun responder(
        eventoId: Long,
        respuesta: Respuesta,
        desdeAviso: Boolean = false,
    ): ResultadoRespuesta = silenciados.cambiar { base ->
        val evento = base.evento(eventoId)
        val ahora = reloj.now()
        val anterior = base.etiquetaUsuarioQueries.porEvento(eventoId).executeAsOneOrNull()?.respuesta
        if (evento != null && desdeAviso && anterior == respuesta) {
            ResultadoRespuesta.Guardada(evento.datos.numeroSilenciable?.let { base.estaSilenciado(it) } == true)
        } else if (evento == null || respuesta !in validador.opcionesPermitidas(evento, ahora)) {
            ResultadoRespuesta.NoPermitida
        } else {
            val soloLocal = respuesta == Respuesta.CONOCIDO && !validador.contestada(evento)
            base.guardar(evento, respuesta, ahora, soloLocal)
            val numero = evento.datos.numeroSilenciable
            ResultadoRespuesta.Guardada(numero != null && base.silenciarSegun(evento, numero, anterior, ahora))
        }
    }

    /**
     * La pregunta «¿Quién te ha llamado?» que toca sobre la llamada [eventoId], o nulo si no toca. Si toca,
     * queda anotada como hecha antes de devolverla: si el proceso muere antes de mostrarla, se pierde, pero
     * no se pregunta dos veces.
     */
    suspend fun marcarPregunta(eventoId: Long): AvisoPregunta? = withContext(despachador) {
        base.transactionWithResult {
            val evento = base.evento(eventoId) ?: return@transactionWithResult null
            val pregunta = base.preguntaQueToca(evento) ?: return@transactionWithResult null
            base.eventoLlamadaQueries.marcarPregunta(eventoId)
            pregunta
        }
    }

    private fun BaseDatos.preguntaQueToca(evento: EventoLlamada): AvisoPregunta? {
        val datos = evento.datos
        val yaSeSabe =
            datos.notificacionPregunta || respuestaMasReciente(datos.numeroNacional, datos.numeroOriginal) != null
        // Los mismos casos en que el detalle pregunta «¿Quién era?» y admite una acusación.
        val pregunta = preguntaSobre(evento, respuesta = null, noSonPublicidad = emptySet(), ahora = reloj.now())
        val numero = formatearNumero(datos.numeroOriginal, datos.numeroNacional)
        val conversacion = datos.conversacion as? Conversacion.Hablada
        val admite = pregunta is Pregunta.QuienEra && Respuesta.PUBLICIDAD in pregunta.opciones
        val toca = datos.direccion == Direccion.ENTRANTE && !yaSeSabe && admite
        return if (toca && numero != null && conversacion != null) {
            AvisoPregunta(evento.id, numero, conversacion, datos.instanteMs)
        } else {
            null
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
        return estaSilenciado(numero)
    }

    private fun BaseDatos.estaSilenciado(numero: String): Boolean {
        val activo = numeroSilenciadoQueries.estaActivo(numero).executeAsOneOrNull()
        return activo == true
    }

    private companion object {
        val ACUSACIONES = setOf(Respuesta.PUBLICIDAD, Respuesta.ESTAFA)
    }
}
