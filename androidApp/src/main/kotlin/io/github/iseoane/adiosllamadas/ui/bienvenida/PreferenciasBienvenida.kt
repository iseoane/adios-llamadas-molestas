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

    /** Cuántas veces seguidas se ha negado lo que pide [paso] sin que Android diga si dejará repetir. */
    fun negativas(paso: Paso) = preferencias.getInt(clave(paso), 0)

    fun recordarNegativas(
        paso: Paso,
        negativas: Int,
    ) = preferencias.edit().putInt(clave(paso), negativas).apply()

    private fun clave(paso: Paso) = "negativas_${paso.name}"

    private companion object {
        const val TERMINADA = "terminada"
    }
}
