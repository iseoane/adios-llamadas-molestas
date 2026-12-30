// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.bienvenida

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EstadoBienvenidaTest {
    @Test
    fun loConcedidoEstaHechoAunqueConstenNegativas() {
        assertEquals(EstadoPaso.HECHO, estadoPaso(concedido = true, negativas = 2))
        assertEquals(EstadoPaso.PENDIENTE, estadoPaso(concedido = false, negativas = 1))
        assertEquals(EstadoPaso.EN_AJUSTES, estadoPaso(concedido = false, negativas = 2))
    }

    @Test
    fun unaCancelacionDelRolSinDialogoVaDirectaALosAjustes() {
        assertEquals(1, negativasTrasCancelarRol(negativas = 0, esperaMs = 3_000))
        assertEquals(2, negativasTrasCancelarRol(negativas = 0, esperaMs = 120))
    }

    @Test
    fun cerrarUnaVezElDialogoDeUnPermisoDejaVolverAPedirlo() {
        val trasCerrar = negarPermiso(explicaba = false, explica = false)

        assertEquals(EstadoPaso.PENDIENTE, estadoPaso(concedido = false, trasCerrar))
        // Un segundo cierre seguido puede ser un bloqueo que no se ha notado.
        val otroCierre = negarPermiso(negativas = trasCerrar, explicaba = false, explica = false)
        assertEquals(EstadoPaso.EN_AJUSTES, estadoPaso(concedido = false, otroCierre))
    }

    @Test
    fun unPermisoSeBloqueaAlSegundoRechazo() {
        val primerRechazo = negarPermiso(negativas = 1, explicaba = false, explica = true)
        val cierreTrasRechazo = negarPermiso(negativas = primerRechazo, explicaba = true, explica = true)
        val segundoRechazo = negarPermiso(negativas = cierreTrasRechazo, explicaba = true, explica = false)

        assertEquals(EstadoPaso.PENDIENTE, estadoPaso(concedido = false, primerRechazo))
        assertEquals(EstadoPaso.PENDIENTE, estadoPaso(concedido = false, cierreTrasRechazo))
        assertEquals(EstadoPaso.EN_AJUSTES, estadoPaso(concedido = false, segundoRechazo))
    }

    @Test
    fun unPermisoYaBloqueadoVuelveSinDialogoYVaALosAjustes() {
        val negativas = negarPermiso(explicaba = false, explica = false, esperaMs = 100)

        assertEquals(EstadoPaso.EN_AJUSTES, estadoPaso(concedido = false, negativas))
    }

    private fun negarPermiso(
        negativas: Int = 0,
        explicaba: Boolean,
        explica: Boolean,
        esperaMs: Long = 3_000,
    ) = negativasTrasNegarPermiso(negativas, explicaba, explica, esperaMs)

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

    private val soloElRol =
        EstadoBienvenida(EstadoPaso.HECHO, EstadoPaso.PENDIENTE, EstadoPaso.PENDIENTE, EstadoPaso.PENDIENTE)

    @Test
    fun sinElRolSeVeSiempreElPrimerPaso() {
        val sinRol = soloElRol.copy(filtrar = EstadoPaso.PENDIENTE)

        assertEquals(0, sinRol.pasoEnPantalla(posicion = 0))
        assertEquals(0, sinRol.pasoEnPantalla(posicion = 3))
        assertNull(sinRol.pasoAnterior(0))
    }

    @Test
    fun losPasosConcedidosSeSaltanHaciaDelanteYHaciaAtras() {
        val estado = soloElRol.copy(avisos = EstadoPaso.HECHO)

        assertEquals(1, estado.pasoEnPantalla(posicion = 0))
        assertEquals(3, estado.pasoEnPantalla(posicion = 2))
        assertEquals(PASO_FINAL, estado.pasoEnPantalla(posicion = 4))
        assertEquals(1, estado.pasoAnterior(3))
        assertNull(estado.pasoAnterior(1))
    }

    @Test
    fun desdeLaPreguntaDeAvisarSeVuelveALosBloqueosConOSinPermisosPorConceder() {
        val hecho = EstadoPaso.HECHO
        listOf(hecho, EstadoPaso.PENDIENTE).forEach { avisos ->
            val estado = EstadoBienvenida(filtrar = hecho, contactos = hecho, avisos = avisos, llamadas = hecho)
            assertEquals(PASO_FINAL, estado.pasoAnterior(PASO_AVISAR))
        }
    }
}
