// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import java.io.File

/** Guarda en [fichero] el valor como texto. */
abstract class CopiaEnFichero<T : Any>(
    private val fichero: File,
    private val aTexto: (T) -> String,
    private val deTexto: (String) -> T?,
) : Copia<T> {
    private val nuevo = File("${fichero.path}.nuevo")

    override fun leer(): T? = if (fichero.exists()) deTexto(fichero.readText()) else null

    override fun guardar(valor: T) {
        nuevo.writeText(aTexto(valor))
        check(nuevo.renameTo(fichero)) { "No se ha podido sustituir la copia" }
    }

    override fun borrar() {
        check(fichero.delete() || !fichero.exists()) { "No se ha podido borrar la copia" }
    }
}
