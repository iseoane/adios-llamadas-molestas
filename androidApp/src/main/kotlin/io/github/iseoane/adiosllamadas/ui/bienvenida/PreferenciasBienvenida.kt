// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.bienvenida

import android.content.Context

/** Lo que la bienvenida necesita recordar y Android no dice. */
class PreferenciasBienvenida(
    contexto: Context,
) {
    private val preferencias = contexto.getSharedPreferences("bienvenida", Context.MODE_PRIVATE)

    var terminada: Boolean
        get() = preferencias.getBoolean(TERMINADA, false)
        set(valor) = preferencias.edit().putBoolean(TERMINADA, valor).apply()

    var rechazosRol: Int
        get() = preferencias.getInt(RECHAZOS_ROL, 0)
        set(valor) = preferencias.edit().putInt(RECHAZOS_ROL, valor).apply()

    fun bloqueado(permiso: String) = preferencias.getBoolean(permiso, false)

    fun recordarBloqueo(
        permiso: String,
        bloqueado: Boolean,
    ) = preferencias.edit().putBoolean(permiso, bloqueado).apply()

    private companion object {
        const val TERMINADA = "terminada"
        const val RECHAZOS_ROL = "rechazos_rol"
    }
}
