// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** Qué hace la app con las llamadas de números 400. */
enum class Modo400 {
    SILENCIAR,
    RECHAZAR,
    AVISAR,
}

/**
 * Ajustes del usuario. Lo que no está guardado, o no se entiende, vale lo que valga por defecto.
 *
 * Manda la base. Del modo de los 400 hay además una [copia], para saberlo sin esperar a la base: por
 * eso [baseDatos] no se llama hasta que hace falta. [alFallarCopia] recibe los errores de la copia que
 * no impiden leer ni guardar.
 */
class RepositorioAjustes(
    baseDatos: () -> BaseDatos,
    private val despachador: CoroutineDispatcher,
    copia: CopiaModo400,
    alFallarCopia: (Throwable) -> Unit,
) {
    private val consultas by lazy { baseDatos().ajustesQueries }

    private val modoConCopia =
        ValorConCopia(
            copia = copia,
            leerBase = { aModo400(consultas.leer(CLAVE_MODO_400).executeAsOneOrNull()) },
            alFallarCopia = alFallarCopia,
        )

    val modo400: Flow<Modo400> get() = observar(CLAVE_MODO_400, ::aModo400)

    val avisarDesconocidos: Flow<Boolean> get() = observar(CLAVE_AVISAR_DESCONOCIDOS, ::aInterruptor)

    /** Lee un fichero pequeño en el hilo de quien llama. Nulo si no hay copia: vale [leerModo400]. */
    fun leerCopiaModo400(): Modo400? = modoConCopia.leerCopia()

    /** Solo mira la base si no hay copia. */
    suspend fun leerModo400(): Modo400 = withContext(despachador) { modoConCopia.leer() }

    suspend fun leerAvisarDesconocidos(): Boolean = withContext(despachador) {
        aInterruptor(consultas.leer(CLAVE_AVISAR_DESCONOCIDOS).executeAsOneOrNull())
    }

    /** Si el usuario quiere ayudar a otras personas compartiendo datos. Nada lo activa todavía. */
    suspend fun leerColaborar(): Boolean = withContext(despachador) {
        aInterruptor(consultas.leer(CLAVE_COLABORAR).executeAsOneOrNull())
    }

    suspend fun guardarModo400(modo: Modo400) = withContext(despachador) {
        modoConCopia.guardar {
            consultas.guardar(CLAVE_MODO_400, modo.name)
            modo
        }
    }

    /** Corrige la copia del modo si no dice lo mismo que la base. */
    suspend fun igualarCopia() = withContext(despachador) { modoConCopia.igualar() }

    suspend fun guardarAvisarDesconocidos(avisar: Boolean) {
        withContext(despachador) { consultas.guardar(CLAVE_AVISAR_DESCONOCIDOS, avisar.toString()) }
    }

    private fun aModo400(valor: String?) = Modo400.entries.firstOrNull { it.name == valor } ?: Modo400.SILENCIAR

    private fun aInterruptor(valor: String?) = valor?.toBooleanStrictOrNull() ?: false

    // La consulta se repite con cualquier cambio de la tabla, también el de otra clave.
    private fun <T> observar(
        clave: String,
        convertir: (String?) -> T,
    ): Flow<T> = consultas
        .leer(clave)
        .asFlow()
        .mapToOneOrNull(despachador)
        .map(convertir)
        .distinctUntilChanged()

    private companion object {
        const val CLAVE_MODO_400 = "modo_400"
        const val CLAVE_AVISAR_DESCONOCIDOS = "avisar_desconocidos"
        const val CLAVE_COLABORAR = "colaborar"
    }
}
