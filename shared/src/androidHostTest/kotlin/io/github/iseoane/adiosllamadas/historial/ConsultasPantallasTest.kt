// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.historial

import io.github.iseoane.adiosllamadas.datos.RepositorioLlamadas
import io.github.iseoane.adiosllamadas.datos.crearBaseDatos
import io.github.iseoane.adiosllamadas.datos.datos
import io.github.iseoane.adiosllamadas.datos.driverEnMemoria
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ConsultasPantallasTest {
    private val base = crearBaseDatos(driverEnMemoria())
    private val repositorio = RepositorioLlamadas(base, Dispatchers.Unconfined)
    private val calendario = Calendario(LocalDate(2026, 12, 24), TimeZone.UTC)

    @Test
    fun elHistorialSeCargaPorPartesYResumeTambienLoNoCargado() = runBlocking {
        val inicio = calendario.inicioDeLaSemanaMs()
        repositorio.guardar(datos("400123456", instanteMs = inicio - 1))
        repositorio.guardar(datos("400123456", instanteMs = inicio))
        repositorio.guardar(datos("612345678", instanteMs = inicio + 1))

        val primera = repositorio.historial(calendario, limite = 1).first()
        val todo = repositorio.historial(calendario, limite = 4).first()

        assertEquals(1 to true, primera.cargadas to primera.hayMas)
        assertEquals(ResumenSemanal(frenadas = 1, sonaron = 0), primera.resumen)
        assertEquals(3 to false, todo.cargadas to todo.hayMas)
        assertEquals(listOf(LocalDate(2026, 12, 18), LocalDate(2026, 12, 17)), todo.dias.map { it.fecha })
    }

    @Test
    fun elDetalleTraeLasOtrasLlamadasDelNumero() = runBlocking {
        val anterior = repositorio.guardar(datos("400123456", instanteMs = 1_000))
        val elegida = repositorio.guardar(datos("400123456", instanteMs = 2_000))
        repositorio.guardar(datos("612345678"))

        val detalle = repositorio.detalle(elegida).first()!!

        assertEquals(elegida, detalle.llamada.id)
        assertEquals(listOf(anterior), detalle.otras.map { it.id })
    }

    @Test
    fun unaLlamadaQueNoExisteNoTieneDetalle() = runBlocking {
        repositorio.guardar(datos("400123456"))

        assertNull(repositorio.detalle(0).first())
        assertNull(repositorio.detalle(99).first())
    }
}
