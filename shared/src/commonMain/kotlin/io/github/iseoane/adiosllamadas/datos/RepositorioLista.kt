// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import io.github.iseoane.adiosllamadas.Plazos
import io.github.iseoane.adiosllamadas.envio.ListaRemota
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlin.time.Instant

private const val CLAVE_BAJADA = "lista_bajada_ms"

/** Los números que marcaron otras personas, tal como los dice el servidor. */
class RepositorioLista(
    baseDatos: () -> BaseDatos,
    private val despachador: CoroutineDispatcher,
) {
    private val base by lazy(baseDatos)

    /** La versión guardada; nula si no hay lista. */
    suspend fun version(): Long? = withContext(despachador) {
        base.ajustesQueries.leer(CLAVE_VERSION).executeAsOneOrNull()?.toLongOrNull()
    }

    /**
     * Aplica los cambios de [lista], bajada en [ahora], o la sustituye entera si llega completa: todo o nada.
     */
    suspend fun aplicar(
        lista: ListaRemota,
        ahora: Instant,
    ) = withContext(despachador) {
        base.transaction {
            val numeros = base.numeroRemotoQueries
            if (lista.completa) numeros.borrarTodos()
            lista.quitar.forEach(numeros::borrar)
            lista.avisar.forEach { numeros.guardar(it, silenciar = false, version = lista.version) }
            lista.silenciar.forEach { numeros.guardar(it, silenciar = true, version = lista.version) }
            base.ajustesQueries.guardar(CLAVE_VERSION, lista.version.toString())
            base.ajustesQueries.guardar(CLAVE_BAJADA, ahora.toEpochMilliseconds().toString())
        }
    }

    /** Sin versión guardada, la siguiente vez se pide completa. */
    suspend fun vaciar() = withContext(despachador) {
        base.transaction {
            base.numeroRemotoQueries.borrarTodos()
            base.ajustesQueries.guardar(CLAVE_VERSION, "")
        }
    }

    private companion object {
        const val CLAVE_VERSION = "version_lista"
    }
}

/**
 * Si [numeroNacional] está en la lista y la lista cuenta en [ahora]: la persona no ha apagado recibirla y se
 * bajó bien hace [Plazos.LISTA_VIGENTE] como mucho. El ajuste se mira aquí porque apagarlo vale al momento,
 * y vaciar la tabla espera a la pasada en marcha.
 */
internal fun BaseDatos.estaEnLista(
    numeroNacional: String,
    ahora: Instant,
): Boolean {
    val recibe = ajustesQueries.leer(CLAVE_RECIBIR_LISTA).executeAsOneOrNull() != "false"
    val bajada = ajustesQueries.leer(CLAVE_BAJADA).executeAsOneOrNull()?.toLongOrNull()
    val vigente = bajada != null && ahora - Instant.fromEpochMilliseconds(bajada) <= Plazos.LISTA_VIGENTE
    return recibe && vigente && numeroRemotoQueries.porNumero(numeroNacional).executeAsOneOrNull() != null
}
