// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.notificaciones

// Android reparte los botones de un aviso en una sola fila y corta los que no caben. Medido en 360 dp.
private const val ANCHO_MEDIDO_DP = 360f
private const val LETRA_PARA_TODOS = 1.02f
private const val LETRA_PARA_RESPUESTAS = 1.5f

/** Los botones de «¿Quién te ha llamado?». Tocar el aviso siempre abre el detalle, con todas las respuestas. */
internal enum class BotonesPregunta {
    /** Las dos respuestas y «Otro», que abre el detalle. */
    TODOS,

    /** Solo las dos respuestas. */
    RESPUESTAS,

    /** Solo «Responder», que abre el detalle. */
    RESPONDER,
}

/** Los botones que se leen enteros con la letra [escalaLetra] veces mayor y [anchoDp] de pantalla. */
internal fun botonesPregunta(
    escalaLetra: Float,
    anchoDp: Int,
): BotonesPregunta {
    // Una pantalla más estrecha equivale a una letra mayor.
    val escala = escalaLetra * ANCHO_MEDIDO_DP / anchoDp
    return when {
        escala <= LETRA_PARA_TODOS -> BotonesPregunta.TODOS
        escala <= LETRA_PARA_RESPUESTAS -> BotonesPregunta.RESPUESTAS
        else -> BotonesPregunta.RESPONDER
    }
}
