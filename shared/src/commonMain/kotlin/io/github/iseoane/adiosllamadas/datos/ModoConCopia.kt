// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Mantiene la [copia] del modo igual que la base, que es la que manda. Los errores de la base salen;
 * los de la copia van a [alFallarCopia], salvo que dejen en ella un modo que ya no vale.
 */
internal class ModoConCopia(
    private val copia: CopiaModo400,
    private val leerBase: () -> Modo400,
    private val guardarBase: (Modo400) -> Unit,
    private val alFallarCopia: (Throwable) -> Unit,
) {
    // Quien escribe la copia lo hace en su turno: si no, podría pisar un cambio con el modo anterior.
    private val turno = Mutex()

    /** Solo mira la base si no hay copia, y entonces la rellena. */
    suspend fun leer(): Modo400 = leerCopia() ?: turno.withLock { leerCopia() ?: leerBase().also(::copiar) }

    /**
     * Mientras se guarda no hay copia, para que un corte a mitad no deje un modo distinto del de la
     * base. Si no se puede borrar, no se guarda nada.
     */
    suspend fun guardar(modo: Modo400) = turno.withLock {
        val anterior = leerCopia()
        copia.borrar()
        runCatching { guardarBase(modo) }
            .onFailure { anterior?.let(::copiar) }
            .getOrThrow()
        copiar(modo)
    }

    /** Corrige la copia si no dice lo mismo que la base. */
    suspend fun igualar() = turno.withLock {
        val modo = leerBase()
        if (leerCopia() != modo) {
            copia.borrar()
            copiar(modo)
        }
    }

    /** Nulo si no hay copia o no se puede usar. */
    fun leerCopia() = runCatching { copia.leer() }.onFailure(alFallarCopia).getOrNull()

    private fun copiar(modo: Modo400) {
        runCatching { copia.guardar(modo) }.onFailure(alFallarCopia)
    }
}
