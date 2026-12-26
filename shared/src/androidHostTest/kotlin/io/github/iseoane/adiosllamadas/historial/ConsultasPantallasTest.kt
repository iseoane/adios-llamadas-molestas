// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.historial

import io.github.iseoane.adiosllamadas.datos.RepositorioLlamadas
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.crearBaseDatos
import io.github.iseoane.adiosllamadas.datos.datos
import io.github.iseoane.adiosllamadas.datos.driverEnMemoria
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

private val LLAMADA = Instant.parse("2026-12-24T09:00:00Z")

private class RelojDePrueba(
    var ahora: Instant,
) : Clock {
    override fun now() = ahora
}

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
    fun laPreguntaPendienteDesapareceAlResponder() = runBlocking {
        val id = repositorio.guardar(contestada())
        val reloj = RelojDePrueba(LLAMADA + 1.hours)

        assertEquals(id, repositorio.historial(calendario, limite = 1, reloj).first().pendiente?.id)

        base.etiquetaUsuarioQueries.insertar(id, "612345678", Respuesta.NO_LO_SE, 0, 0, false)

        assertNull(repositorio.historial(calendario, limite = 1, reloj).first().pendiente)
    }

    @Test
    fun laPreguntaPendienteDesapareceSolaAlVencerElPlazo() = runBlocking {
        val id = repositorio.guardar(contestada())
        val reloj = RelojDePrueba(LLAMADA + 24.hours - 50.milliseconds)
        val vistas = mutableListOf<Long?>()

        withTimeout(5.seconds) {
            repositorio.historial(calendario, limite = 1, reloj).take(2).collect {
                vistas += it.pendiente?.id
                reloj.ahora = LLAMADA + 24.hours + 1.milliseconds
            }
        }

        assertEquals(listOf(id, null), vistas)
    }

    private fun contestada() = datos("612345678", LLAMADA.toEpochMilliseconds()).copy(duracionMs = 8_000)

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
