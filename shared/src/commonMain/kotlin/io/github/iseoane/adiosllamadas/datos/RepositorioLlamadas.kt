// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.TipoNumero
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Historial de llamadas. Las lecturas vuelven a emitir cuando cambia el historial y van de la
 * llamada más reciente a la más antigua.
 */
class RepositorioLlamadas(
    baseDatos: BaseDatos,
    private val despachador: CoroutineDispatcher,
) {
    private val consultas = baseDatos.eventoLlamadaQueries
    private val respuestas = baseDatos.etiquetaUsuarioQueries

    /** Devuelve el identificador de la llamada guardada. De un número oculto no se guarda texto. */
    suspend fun guardar(datos: DatosEvento): Long = withContext(despachador) {
        consultas.transactionWithResult {
            consultas.insertar(
                numero_original = datos.numeroOriginal.takeUnless { datos.tipoNumero == TipoNumero.OCULTO },
                numero_nacional = datos.numeroNacional,
                tipo_numero = datos.tipoNumero,
                direccion = datos.direccion,
                instante_ms = datos.instanteMs,
                timbre_ms = datos.timbreMs,
                resultado = datos.resultado,
                modo_aplicado = datos.modoAplicado,
                puntuacion = datos.puntuacion.toLong(),
                categoria = datos.categoria,
                motivos = datos.motivos,
                duracion_ms = datos.duracionMs,
                resultado_saliente = datos.resultadoSaliente,
                notificacion_pregunta = datos.notificacionPregunta,
                nivel_aviso = datos.nivel,
                senales = datos.senales,
            )
            consultas.ultimoId().executeAsOne()
        }
    }

    /** Cambia la puntuación, la categoría, los motivos, el nivel y las señales de la llamada [id] por los de [datos]. */
    suspend fun completar(
        id: Long,
        datos: DatosEvento,
    ) {
        withContext(despachador) {
            consultas.completar(
                puntuacion = datos.puntuacion.toLong(),
                categoria = datos.categoria,
                motivos = datos.motivos,
                nivel_aviso = datos.nivel,
                senales = datos.senales,
                id = id,
            )
        }
    }

    /** Guarda qué pasó al devolver la llamada [id]; con [resultado] nulo, lo quita. */
    suspend fun anotarDevolucion(
        id: Long,
        resultado: ResultadoSaliente?,
    ) {
        withContext(despachador) { consultas.anotarDevolucion(resultado, id) }
    }

    /** La respuesta más reciente sobre [numeroNacional] que diga algo, nula si no hay. */
    fun marcaDe(numeroNacional: String): Flow<Respuesta?> {
        val consulta = respuestas.masRecientePorNumero(numeroNacional)
        return consulta.asFlow().mapToOneOrNull(despachador).map { it?.respuesta }
    }

    fun recientes(limite: Int): Flow<List<EventoLlamada>> {
        val consulta = consultas.recientes(limite.toLong(), ::aEvento)
        return consulta.asFlow().mapToList(despachador)
    }

    /**
     * Las llamadas desde [desdeMs], incluido, por las que falta decir quién era: ni ellas ni su número tienen
     * una respuesta que cuente, y no hay un «No lo sé» sobre otra posterior del mismo número.
     */
    fun sinRespuestaDesde(desdeMs: Long): Flow<List<EventoLlamada>> {
        val consulta = consultas.sinRespuestaDesde(desdeMs, ::aEvento)
        return consulta.asFlow().mapToList(despachador)
    }

    /** Emite nulo si no hay ninguna llamada con ese [id]. */
    fun porId(id: Long): Flow<EventoLlamada?> {
        val consulta = consultas.porId(id, ::aEvento)
        return consulta.asFlow().mapToOneOrNull(despachador)
    }

    /**
     * El resto de llamadas del número de [evento], que se compara por el número nacional y, si no
     * lo tiene, por el texto original. Un número oculto no coincide con ninguno.
     */
    fun otrasDelMismoNumero(evento: EventoLlamada): Flow<List<EventoLlamada>> {
        val nacional = evento.datos.numeroNacional
        val original = evento.datos.numeroOriginal
        val consulta =
            when {
                nacional != null -> consultas.otrasPorNumeroNacional(nacional, evento.id, ::aEvento)
                original != null -> consultas.otrasPorNumeroOriginal(original, evento.id, ::aEvento)
                else -> return flowOf(emptyList())
            }
        return consulta.asFlow().mapToList(despachador)
    }

    /**
     * Las llamadas desde [desdeMs], incluido, de la más reciente a la más antigua, cada una convertida con
     * [fila], que recibe además la respuesta del usuario sobre ella.
     */
    suspend fun <T : Any> paraExportar(
        desdeMs: Long,
        fila: (DatosEvento, Respuesta?) -> T,
    ): List<T> = withContext(despachador) {
        consultas.paraExportar(desdeMs) {
                id,
                original,
                nacional,
                tipo,
                direccion,
                instante,
                timbre,
                resultado,
                modo,
                puntuacion,
                categoria,
                motivos,
                duracion,
                saliente,
                pregunta,
                nivel,
                senales,
                respuesta,
            ->
            val evento =
                aEvento(
                    id,
                    original,
                    nacional,
                    tipo,
                    direccion,
                    instante,
                    timbre,
                    resultado,
                    modo,
                    puntuacion,
                    categoria,
                    motivos,
                    duracion,
                    saliente,
                    pregunta,
                    nivel,
                    senales,
                )
            fila(evento.datos, respuesta)
        }.executeAsList()
    }

    /**
     * Cuántas llamadas de publicidad hay desde [desdeMs], incluido, con cada modo aplicado. Las de un 400
     * que el usuario dijo que no era publicidad no cuentan desde que lo dijo.
     */
    fun comercialesPorModoDesde(desdeMs: Long): Flow<Map<ModoAplicado, Int>> = consultas
        .contarPorModoDesde(Categoria.COMERCIAL, desdeMs)
        .asFlow()
        .mapToList(despachador)
        .map { filas -> filas.associate { it.modo_aplicado to it.total.toInt() } }
}
