// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.bienvenida

import android.content.Context

/** Lo que la bienvenida necesita recordar y Android no dice. */
class PreferenciasBienvenida(
    contexto: Context,
) {
    private val preferencias = contexto.getSharedPreferences("bienvenida", Context.MODE_PRIVATE)

    val terminada: Boolean
        get() = preferencias.getBoolean(TERMINADA, false)

    /** La ayuda para que el móvil no pare la app, que aún no se ha cerrado. */
    val ayudaPendiente: Boolean
        get() = preferencias.getBoolean(AYUDA_PENDIENTE, false)

    /** Si la persona ya ha dicho sí o no a avisar a otros usuarios. */
    val avisarDecidido: Boolean
        get() = preferencias.getBoolean(AVISAR_DECIDIDO, false)

    fun decidirAvisar() = preferencias.edit().putBoolean(AVISAR_DECIDIDO, true).apply()

    /**
     * Solo la primera vez deja la ayuda pendiente: quien ya había terminado la bienvenida, también en una
     * versión sin ayuda, la tiene en Ajustes. Las dos cosas se guardan a la vez.
     */
    fun terminar() {
        if (terminada) return
        preferencias.edit().putBoolean(TERMINADA, true).putBoolean(AYUDA_PENDIENTE, true).apply()
    }

    fun cerrarAyuda() = preferencias.edit().remove(AYUDA_PENDIENTE).apply()

    /** Cuántas veces seguidas se ha negado lo que pide [paso] sin que Android diga si dejará repetir. */
    fun negativas(paso: Paso) = preferencias.getInt(clave(paso), 0)

    fun recordarNegativas(
        paso: Paso,
        negativas: Int,
    ) = preferencias.edit().putInt(clave(paso), negativas).apply()

    private fun clave(paso: Paso) = "negativas_${paso.name}"

    private companion object {
        const val TERMINADA = "terminada"
        const val AYUDA_PENDIENTE = "ayuda_pendiente"
        const val AVISAR_DECIDIDO = "avisar_decidido"
    }
}
