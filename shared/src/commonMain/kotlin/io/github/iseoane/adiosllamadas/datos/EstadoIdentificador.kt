// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import kotlin.jvm.JvmInline

/** El secreto de 64 cifras hexadecimales con el que se comparte. Su texto no lo enseña. */
@JvmInline
value class Secreto(
    val valor: String,
) {
    override fun toString() = "Secreto(oculto)"
}

/** En qué punto está un secreto para compartir. */
enum class EstadoIdentificador {
    /** Generado, pero el servidor no ha confirmado que lo tenga. */
    PENDIENTE,
    EN_VIGOR,

    /** Sustituido por otro. Todavía sirve para corregir y borrar lo que se envió con él. */
    RETIRADO,

    /** La persona pidió borrar lo que compartió y el servidor no lo ha confirmado. */
    POR_BORRAR,

    /** El servidor dice que no lo conoce. */
    NO_VALE,
}
