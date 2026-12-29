// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ayuda

/**
 * Lo que se sabe de los ajustes del móvil. [sinAjustes]: no se han podido abrir. [haVuelto]: ya se ha pasado por
 * ellos. [sinLimite]: Android confirma que el ahorro de batería no limita la app.
 */
data class EstadoAyuda(
    val sinAjustes: Boolean = false,
    val haVuelto: Boolean = false,
    val sinLimite: Boolean = false,
)
