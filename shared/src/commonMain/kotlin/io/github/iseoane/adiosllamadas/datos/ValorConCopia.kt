// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Mantiene la [copia] de un valor igual que la base, que es la que manda. Los errores de la base salen;
 * los de la copia van a [alFallarCopia], salvo que dejen en ella un valor que ya no vale.
 */
internal class ValorConCopia<T : Any>(
    private val copia: Copia<T>,
    private val leerBase: () -> T,
    private val alFallarCopia: (Throwable) -> Unit,
) {
    // Quien escribe la copia lo hace en su turno: si no, podría pisar un cambio con el valor anterior.
    private val turno = Mutex()

    /** Solo mira la base si no hay copia, y entonces la rellena. */
    suspend fun leer(): T = leerCopia() ?: turno.withLock { leerCopia() ?: leerBase().also(::copiar) }

    /**
     * [cambiarBase] guarda el cambio y devuelve el valor que queda. Mientras tanto no hay copia, para que
     * un corte a mitad no deje un valor distinto del de la base. Si no se puede borrar, no se guarda nada.
     */
    suspend fun guardar(cambiarBase: () -> T) = turno.withLock {
        val anterior = leerCopia()
        copia.borrar()
        val valor =
            runCatching(cambiarBase)
                .onFailure { anterior?.let(::copiar) }
                .getOrThrow()
        copiar(valor)
    }

    /** Corrige la copia si no dice lo mismo que la base. */
    suspend fun igualar() = turno.withLock {
        val valor = leerBase()
        if (leerCopia() != valor) {
            copia.borrar()
            copiar(valor)
        }
    }

    /** Nulo si no hay copia o no se puede usar. */
    fun leerCopia(): T? = runCatching { copia.leer() }.onFailure(alFallarCopia).getOrNull()

    private fun copiar(valor: T) {
        runCatching { copia.guardar(valor) }.onFailure(alFallarCopia)
    }
}
