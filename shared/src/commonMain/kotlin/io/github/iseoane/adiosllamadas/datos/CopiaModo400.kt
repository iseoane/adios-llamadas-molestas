// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

/**
 * Copia del modo de los 400 que se lee sin abrir la base, que con el móvil ocupado puede tardar más
 * de lo que Android espera. Todas las funciones pueden bloquear y lanzar errores.
 */
interface CopiaModo400 {
    /** Nulo si no hay copia o no se entiende: entonces hay que mirar la base. */
    fun leer(): Modo400?

    /** Sustituye la copia entera: si falla, queda la que había. */
    fun guardar(modo: Modo400)

    fun borrar()
}
