// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.notificaciones

import kotlin.test.Test
import kotlin.test.assertEquals

class BotonesPreguntaTest {
    @Test
    fun cuantoMayorEsLaLetraMenosBotones() {
        assertEquals(BotonesPregunta.TODOS, botonesPregunta(escalaLetra = 1f, anchoDp = 360))
        assertEquals(BotonesPregunta.RESPUESTAS, botonesPregunta(escalaLetra = 1.15f, anchoDp = 360))
        assertEquals(BotonesPregunta.RESPUESTAS, botonesPregunta(escalaLetra = 1.5f, anchoDp = 360))
        assertEquals(BotonesPregunta.RESPONDER, botonesPregunta(escalaLetra = 1.8f, anchoDp = 360))
    }

    @Test
    fun enUnaPantallaMasEstrechaCabenMenos() {
        assertEquals(BotonesPregunta.TODOS, botonesPregunta(escalaLetra = 1.15f, anchoDp = 411))
        assertEquals(BotonesPregunta.RESPUESTAS, botonesPregunta(escalaLetra = 1f, anchoDp = 320))
        assertEquals(BotonesPregunta.RESPONDER, botonesPregunta(escalaLetra = 1.5f, anchoDp = 320))
    }
}
