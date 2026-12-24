// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.RepositorioLlamadas
import io.github.iseoane.adiosllamadas.datos.RepositorioSeguimiento
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import io.github.iseoane.adiosllamadas.datos.crearBaseDatos
import io.github.iseoane.adiosllamadas.datos.datos
import io.github.iseoane.adiosllamadas.datos.driverEnMemoria
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SeguimientoLlamadasTest {
    private val driver = driverEnMemoria()
    private val baseDatos = crearBaseDatos(driver)
    private val llamadas = RepositorioLlamadas(baseDatos, Dispatchers.IO)

    @Test
    fun loPendienteSobreviveAlProceso() = runBlocking {
        val evento = datos("612345678", instanteMs = 1_000).copy(resultado = ResultadoLlamada.DESCONOCIDO)
        val primero = proceso()
        primero.llegada(evento).join()
        primero.cambio(EstadoTelefono.SONANDO, 1_100).join()
        primero.guardada(evento.instanteMs, llamadas.guardar(evento)).join()

        proceso().cambio(EstadoTelefono.DESCOLGADO, 66_100).join()

        comprobar(ResultadoLlamada.CONTESTADA, 65_000)
    }

    @Test
    fun losEstadosPedidosSinEsperarSeAplicanEnOrden() = runBlocking {
        val evento = datos("612345678", instanteMs = 1_000).copy(resultado = ResultadoLlamada.SILENCIADA)
        val id = llamadas.guardar(evento)
        val seguimiento = proceso()

        joinAll(
            seguimiento.llegada(evento),
            seguimiento.cambio(EstadoTelefono.SONANDO, 1_100),
            seguimiento.cambio(EstadoTelefono.EN_REPOSO, 4_100),
            seguimiento.guardada(evento.instanteMs, id),
        )

        comprobar(ResultadoLlamada.SILENCIADA, 3_000)
    }

    @Test
    fun siNoSePuedeGuardarElSeguimientoTampocoCambiaElEvento() = runBlocking {
        val evento = datos("612345678", instanteMs = 1_000).copy(resultado = ResultadoLlamada.DESCONOCIDO)
        val id = llamadas.guardar(evento)
        val sinGuardar = "BEFORE INSERT ON ajustes BEGIN SELECT RAISE(ABORT, 'lleno'); END"
        driver.execute(null, "CREATE TRIGGER falla $sinGuardar", 0)

        assertFailsWith<Exception> {
            val completa = Actualizacion(id, EstadoFinal(ResultadoLlamada.CONTESTADA, 4_000))
            RepositorioSeguimiento(baseDatos, Dispatchers.IO).guardar(Transicion(Seguimiento(), completa))
        }

        comprobar(ResultadoLlamada.DESCONOCIDO, null)
    }

    private fun proceso(): SeguimientoLlamadas {
        val repositorio = RepositorioSeguimiento(baseDatos, Dispatchers.IO)
        return SeguimientoLlamadas(
            ambito = CoroutineScope(SupervisorJob() + Dispatchers.Default),
            despachador = Dispatchers.IO,
            leer = { repositorio.leer() },
            guardar = { repositorio.guardar(it) },
            alFallar = { throw it },
        )
    }

    private suspend fun comprobar(
        resultado: ResultadoLlamada,
        timbreMs: Long?,
    ) {
        val guardado = llamadas.recientes(1).first().single().datos
        assertEquals(resultado, guardado.resultado)
        assertEquals(timbreMs, guardado.timbreMs)
    }
}
