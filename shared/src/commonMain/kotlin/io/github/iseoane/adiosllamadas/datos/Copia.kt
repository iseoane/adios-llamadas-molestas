// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

/**
 * Copia de un dato de la base que se lee sin abrirla, que con el móvil ocupado puede tardar más de lo
 * que Android espera. Todas las funciones pueden bloquear y lanzar errores.
 */
interface Copia<T : Any> {
    /** Nulo si no hay copia o no se entiende: entonces hay que mirar la base. */
    fun leer(): T?

    /** Sustituye la copia entera: si falla, queda la que había. */
    fun guardar(valor: T)

    fun borrar()
}
