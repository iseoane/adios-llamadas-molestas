// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import java.io.File

/** Guarda en [fichero] el nombre del modo. */
class CopiaModo400EnFichero(
    private val fichero: File,
) : CopiaModo400 {
    private val nuevo = File("${fichero.path}.nuevo")

    override fun leer(): Modo400? {
        if (!fichero.exists()) return null
        val nombre = fichero.readText()
        return Modo400.entries.firstOrNull { it.name == nombre }
    }

    override fun guardar(modo: Modo400) {
        nuevo.writeText(modo.name)
        check(nuevo.renameTo(fichero)) { "No se ha podido sustituir la copia" }
    }

    override fun borrar() {
        check(fichero.delete() || !fichero.exists()) { "No se ha podido borrar la copia" }
    }
}
