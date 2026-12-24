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
            )
            consultas.ultimoId().executeAsOne()
        }
    }

    fun recientes(limite: Int): Flow<List<EventoLlamada>> {
        val consulta = consultas.recientes(limite.toLong(), ::aEvento)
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

    /** Cuántas llamadas de números 400 hay desde [desdeMs], incluido, con cada modo aplicado. */
    fun comercialesPorModoDesde(desdeMs: Long): Flow<Map<ModoAplicado, Int>> = consultas
        .contarPorModoDesde(TipoNumero.COMERCIAL_400, desdeMs)
        .asFlow()
        .mapToList(despachador)
        .map { filas -> filas.associate { it.modo_aplicado to it.total.toInt() } }

    @Suppress("LongParameterList") // Una columna por parámetro, como las entrega la consulta.
    private fun aEvento(
        id: Long,
        numeroOriginal: String?,
        numeroNacional: String?,
        tipoNumero: TipoNumero,
        direccion: Direccion,
        instanteMs: Long,
        timbreMs: Long?,
        resultado: ResultadoLlamada,
        modoAplicado: ModoAplicado,
        puntuacion: Long,
        categoria: Categoria,
        motivos: List<String>,
    ) = EventoLlamada(
        id = id,
        datos =
        DatosEvento(
            numeroOriginal = numeroOriginal,
            numeroNacional = numeroNacional,
            tipoNumero = tipoNumero,
            direccion = direccion,
            instanteMs = instanteMs,
            timbreMs = timbreMs,
            resultado = resultado,
            modoAplicado = modoAplicado,
            puntuacion = puntuacion.toInt(),
            categoria = categoria,
            motivos = motivos,
        ),
    )
}
