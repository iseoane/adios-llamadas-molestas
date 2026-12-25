// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import io.github.iseoane.adiosllamadas.NormalizadorTelefono
import io.github.iseoane.adiosllamadas.TipoNumero
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Los números que el usuario ha decidido silenciar. Los activos van del más reciente al más antiguo, cada
 * uno con su origen.
 *
 * Manda la base. De los activos hay además una [copia], para saber si una llamada puede sonar sin esperar
 * a la base: por eso [baseDatos] no se llama hasta que hace falta. [alFallarCopia] recibe los errores de la
 * copia que no impiden leer ni guardar.
 */
class RepositorioSilenciados(
    baseDatos: () -> BaseDatos,
    private val despachador: CoroutineDispatcher,
    copia: CopiaSilenciados,
    alFallarCopia: (Throwable) -> Unit,
) {
    private val consultas by lazy { baseDatos().numeroSilenciadoQueries }

    private val conCopia = ValorConCopia(copia, ::leerBase, alFallarCopia)

    /** Vuelve a emitir cuando cambia la lista. */
    val activos: Flow<Map<String, OrigenSilencio>>
        get() = consultas.activos().asFlow().mapToList(despachador).map { filas ->
            filas.associate { it.numero_nacional to it.origen }
        }

    /** Lee un fichero pequeño en el hilo de quien llama. Nulo si no hay copia: vale [leer]. */
    fun leerCopia(): Map<String, OrigenSilencio>? = conCopia.leerCopia()

    /** Los activos. Solo mira la base si no hay copia. */
    suspend fun leer(): Map<String, OrigenSilencio> = withContext(despachador) { conCopia.leer() }

    /**
     * Silencia [numeroNacional], también si antes se había dejado de silenciar. Devuelve falso, sin
     * guardar nada, si no es un número nacional o si es un 400, que sigue el modo elegido para los 400.
     */
    suspend fun silenciar(
        numeroNacional: String,
        origen: OrigenSilencio,
        desdeMs: Long,
    ): Boolean {
        val numero = NormalizadorTelefono.normalizar(numeroNacional)
        if (numero.nacional != numeroNacional || numero.tipo == TipoNumero.COMERCIAL_400) return false
        cambiar { consultas.silenciar(numeroNacional, origen, desdeMs) }
        return true
    }

    suspend fun dejarDeSilenciar(numeroNacional: String) {
        cambiar { consultas.dejarDeSilenciar(numeroNacional) }
    }

    /** Corrige la copia si no dice lo mismo que la base. */
    suspend fun igualarCopia() = withContext(despachador) { conCopia.igualar() }

    private suspend fun cambiar(cambio: () -> Unit) = withContext(despachador) {
        conCopia.guardar {
            consultas.transactionWithResult {
                cambio()
                leerBase()
            }
        }
    }

    private fun leerBase() = consultas.activos().executeAsList().associate { it.numero_nacional to it.origen }
}
