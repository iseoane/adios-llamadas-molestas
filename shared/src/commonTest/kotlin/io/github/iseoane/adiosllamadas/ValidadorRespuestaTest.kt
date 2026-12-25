// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.Direccion
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.ModoAplicado
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class ValidadorRespuestaTest {
    private val validador = ValidadorRespuesta(Plazos)
    private val llamada = Instant.fromEpochMilliseconds(1_000_000)
    private val todas = Respuesta.entries.toSet()
    private val soloConocido = setOf(Respuesta.CONOCIDO)

    @Test
    fun contestadaDesdeCincoSegundosAdmiteLasCuatro() {
        assertEquals(todas, opciones(duracionMs = 5_000))
        assertEquals(todas, opciones(duracionMs = 60_000))
    }

    @Test
    fun sinContestarOSinDuracionSoloAdmiteConocido() {
        assertEquals(soloConocido, opciones(duracionMs = 4_999))
        assertEquals(soloConocido, opciones(duracionMs = null))
    }

    @Test
    fun alCumplirse24HorasTodaviaSePuedeYUnMilisegundoDespuesNo() {
        for (duracionMs in listOf(5_000L, null)) {
            val esperadas = if (duracionMs == null) soloConocido else todas

            assertEquals(esperadas, opciones(duracionMs, 24.hours - 1.minutes))
            assertEquals(esperadas, opciones(duracionMs, 24.hours))
            assertEquals(emptySet(), opciones(duracionMs, 24.hours + 1.milliseconds))
        }
    }

    @Test
    fun un400NoAdmiteNinguna() {
        assertEquals(emptySet(), opciones(duracionMs = 60_000, numero = "400123456"))
        assertEquals(emptySet(), opciones(duracionMs = null, numero = "400123456"))
    }

    private fun opciones(
        duracionMs: Long?,
        transcurrido: Duration = 1.minutes,
        numero: String = "612345678",
    ): Set<Respuesta> {
        val normalizado = NormalizadorTelefono.normalizar(numero)
        val datos =
            DatosEvento(
                numeroOriginal = numero,
                numeroNacional = normalizado.nacional,
                tipoNumero = normalizado.tipo,
                direccion = Direccion.ENTRANTE,
                instanteMs = llamada.toEpochMilliseconds(),
                timbreMs = null,
                resultado = ResultadoLlamada.CONTESTADA,
                modoAplicado = ModoAplicado.NINGUNO,
                puntuacion = 0,
                categoria = Categoria.NINGUNA,
                motivos = emptyList(),
                duracionMs = duracionMs,
            )
        return validador.opcionesPermitidas(EventoLlamada(1, datos), llamada + transcurrido)
    }
}
