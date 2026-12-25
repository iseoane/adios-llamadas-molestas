// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

/** Lo que el usuario decidió de un número y el filtro tiene que saber sin esperar a la base. */
enum class MarcaNumero {
    SILENCIADO_A_MANO,

    /** Silenciado porque lo marcó como publicidad. */
    PUBLICIDAD,

    /** Silenciado porque lo marcó como posible estafa. */
    ESTAFA,

    /** Un 400 que dijo que no era publicidad: suena. */
    NO_ES_PUBLICIDAD,
    ;

    val silencia: Boolean get() = this != NO_ES_PUBLICIDAD
}
