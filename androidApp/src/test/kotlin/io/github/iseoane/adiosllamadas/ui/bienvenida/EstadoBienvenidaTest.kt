// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.bienvenida

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EstadoBienvenidaTest {
    @Test
    fun unPermisoConcedidoEstaHechoAunqueConsteBloqueado() {
        assertEquals(EstadoPaso.HECHO, estadoPermiso(concedido = true, bloqueado = true))
        assertEquals(EstadoPaso.EN_AJUSTES, estadoPermiso(concedido = false, bloqueado = true))
        assertEquals(EstadoPaso.PENDIENTE, estadoPermiso(concedido = false, bloqueado = false))
    }

    @Test
    fun elRolVaALosAjustesAlSegundoRechazo() {
        assertEquals(EstadoPaso.PENDIENTE, estadoRol(disponible = true, concedido = false, rechazos = 1))
        assertEquals(EstadoPaso.EN_AJUSTES, estadoRol(disponible = true, concedido = false, rechazos = 2))
        assertEquals(EstadoPaso.HECHO, estadoRol(disponible = true, concedido = true, rechazos = 2))
        assertEquals(EstadoPaso.NO_DISPONIBLE, estadoRol(disponible = false, concedido = false, rechazos = 0))
    }

    @Test
    fun unaCancelacionSinDialogoVaDirectaALosAjustes() {
        assertEquals(1, rechazosTrasCancelar(rechazos = 0, esperaMs = 3_000))
        assertEquals(2, rechazosTrasCancelar(rechazos = 0, esperaMs = 120))
    }

    @Test
    fun continuarSoloExigeElRol() {
        val soloRol =
            EstadoBienvenida(
                filtrar = EstadoPaso.HECHO,
                contactos = EstadoPaso.PENDIENTE,
                avisos = EstadoPaso.EN_AJUSTES,
                llamadas = EstadoPaso.PENDIENTE,
            )
        val todoMenosElRol =
            EstadoBienvenida(
                filtrar = EstadoPaso.PENDIENTE,
                contactos = EstadoPaso.HECHO,
                avisos = EstadoPaso.HECHO,
                llamadas = EstadoPaso.HECHO,
            )
        assertTrue(soloRol.puedeContinuar)
        assertFalse(todoMenosElRol.puedeContinuar)
    }
}
