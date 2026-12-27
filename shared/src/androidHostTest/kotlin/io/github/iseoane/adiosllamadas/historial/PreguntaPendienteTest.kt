// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.historial

import io.github.iseoane.adiosllamadas.TipoNumero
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
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

private val LLAMADA = Instant.parse("2026-12-24T09:00:00Z")

private class RelojDePrueba(
    var ahora: Instant,
) : Clock {
    override fun now() = ahora
}

/** La llamada por la que el historial pregunta «¿Quién era?». */
class PreguntaPendienteTest {
    private val base = crearBaseDatos(driverEnMemoria())
    private val repositorio = RepositorioLlamadas(base, Dispatchers.Unconfined)
    private val calendario = Calendario(LocalDate(2026, 12, 24), TimeZone.UTC)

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

    @Test
    fun deUnNumeroConocidoNoQuedaNadaPorPreguntar() = runBlocking {
        val anterior = repositorio.guardar(contestada())
        val respondida = repositorio.guardar(contestada(LLAMADA + 5.minutes))
        assertEquals(respondida, pendiente())

        responder(respondida, Respuesta.PUBLICIDAD)
        assertNull(pendiente())

        responder(anterior, Respuesta.CONOCIDO)
        repositorio.guardar(contestada(LLAMADA + 10.minutes))
        assertNull(pendiente())
    }

    @Test
    fun trasUnNoLoSeSoloSePreguntaSiVuelveALlamar() = runBlocking {
        repositorio.guardar(contestada())
        responder(repositorio.guardar(contestada(LLAMADA + 5.minutes)), Respuesta.NO_LO_SE)
        assertNull(pendiente())

        val nueva = repositorio.guardar(contestada(LLAMADA + 10.minutes))
        assertEquals(nueva, pendiente())
    }

    @Test
    fun unNumeroRespondidoNoTapaLaPreguntaPorOtro() = runBlocking {
        val otro = repositorio.guardar(contestada(numero = "912345678"))
        responder(repositorio.guardar(contestada(LLAMADA + 5.minutes)), Respuesta.CONOCIDO)

        assertEquals(otro, pendiente())
    }

    @Test
    fun unExtranjeroRespondidoTampocoSeVuelveAPreguntar() = runBlocking {
        val extranjero =
            contestada().copy(
                numeroOriginal = "+10000000000",
                numeroNacional = null,
                tipoNumero = TipoNumero.INTERNACIONAL,
            )
        val otro = repositorio.guardar(extranjero.copy(numeroOriginal = "+10000000001"))
        val respondida = repositorio.guardar(extranjero)
        repositorio.guardar(extranjero.copy(instanteMs = extranjero.instanteMs + 1))
        base.etiquetaUsuarioQueries.insertar(respondida, null, Respuesta.CONOCIDO, 0, 0, false)

        assertEquals(otro, pendiente())
    }

    private suspend fun pendiente(): Long? {
        val reloj = RelojDePrueba(LLAMADA + 1.hours)
        return repositorio.historial(calendario, limite = 1, reloj).first().pendiente?.id
    }

    private fun responder(
        id: Long,
        respuesta: Respuesta,
    ) = base.etiquetaUsuarioQueries.insertar(id, "612345678", respuesta, 0, 0, false)

    private fun contestada(
        cuando: Instant = LLAMADA,
        numero: String = "612345678",
    ) = datos(numero, cuando.toEpochMilliseconds()).copy(duracionMs = 8_000)
}
