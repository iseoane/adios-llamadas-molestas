// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.historial

import io.github.iseoane.adiosllamadas.COMERCIAL
import io.github.iseoane.adiosllamadas.FIJO
import io.github.iseoane.adiosllamadas.MOVIL
import io.github.iseoane.adiosllamadas.NivelAviso
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.ModoAplicado
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoSaliente
import io.github.iseoane.adiosllamadas.devuelta
import io.github.iseoane.adiosllamadas.evento
import io.github.iseoane.adiosllamadas.ms
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class DevolucionTest {
    private fun conAviso(
        numero: String = MOVIL,
        modo: ModoAplicado = ModoAplicado.NINGUNO,
        nivel: NivelAviso = NivelAviso.AMARILLO,
    ) = evento(numero, "2026-11-04T10:00").datos.copy(modoAplicado = modo, nivel = nivel)

    @Test
    fun soloAdmiteUnMovilOUnFijoQueSonoConAviso() {
        assertEquals(true, admiteDevolucion(conAviso(), null))
        assertEquals(true, admiteDevolucion(conAviso(FIJO, nivel = NivelAviso.ROJO), null))
        assertEquals(true, admiteDevolucion(conAviso(modo = ModoAplicado.AVISAR), null))

        val sinPregunta =
            listOf(
                conAviso(nivel = NivelAviso.NINGUNO),
                conAviso(modo = ModoAplicado.SILENCIAR),
                conAviso(modo = ModoAplicado.RECHAZAR),
                conAviso(COMERCIAL),
                conAviso("+33123456789"),
            )
        sinPregunta.forEach { assertEquals(false, admiteDevolucion(it, null), "$it") }
    }

    @Test
    fun unNumeroMarcadoYaNoLaAdmite() {
        Respuesta.entries.forEach {
            assertEquals(it == Respuesta.NO_LO_SE, admiteDevolucion(conAviso(), it), "$it")
        }
    }

    private fun cuenta(
        resultado: ResultadoSaliente?,
        hora: String = "2026-11-04T10:00",
        duracionMs: Long? = null,
        otras: List<EventoLlamada> = emptyList(),
    ): Boolean {
        val llamada = evento(MOVIL, hora, duracionMs = duracionMs)
        val detalle = Detalle(llamada.copy(datos = llamada.datos.copy(resultadoSaliente = resultado)), otras)
        return detalle.cuentaLaDevolucion(Instant.fromEpochMilliseconds(ms("2026-11-05T10:00")))
    }

    @Test
    fun cuentaTodoMenosHablarPoco() {
        val queCuentan = ResultadoSaliente.entries.filter { cuenta(it) }

        assertEquals(
            listOf(ResultadoSaliente.CONVERSACION, ResultadoSaliente.SIN_RESPUESTA, ResultadoSaliente.SIN_TONO),
            queCuentan,
        )
        assertEquals(false, cuenta(null))
    }

    @Test
    fun loDichoDeUnaLlamadaDeHaceMasDeTreintaDiasNoCuenta() {
        val conEfecto = ResultadoSaliente.entries - ResultadoSaliente.DESCONOCIDO
        conEfecto.forEach {
            // Con el cambio de hora por medio, 30 días son una hora más en el reloj.
            assertEquals(true, cuenta(it, "2026-10-06T11:00"), "$it")
            assertEquals(false, cuenta(it, "2026-10-06T10:59"), "$it")
        }
    }

    @Test
    fun conUnaConversacionRecienteNoCuentaNoHaberPodidoHablar() {
        val hablada = evento(MOVIL, "2026-11-03T10:00", duracionMs = 60_001)
        val corta = evento(MOVIL, "2026-11-03T10:00", duracionMs = 60_000)
        val antigua = evento(MOVIL, "2026-10-01T10:00", duracionMs = 60_001)
        val dicha = devuelta(MOVIL, "2026-11-03T10:00", ResultadoSaliente.CONVERSACION)

        listOf(ResultadoSaliente.SIN_RESPUESTA, ResultadoSaliente.SIN_TONO).forEach {
            assertEquals(false, cuenta(it, duracionMs = 60_001), "$it")
            assertEquals(false, cuenta(it, otras = listOf(hablada)), "$it")
            assertEquals(false, cuenta(it, otras = listOf(dicha)), "$it")
            assertEquals(true, cuenta(it, otras = listOf(corta, antigua)), "$it")
        }
        assertEquals(true, cuenta(ResultadoSaliente.CONVERSACION, otras = listOf(hablada)))
    }
}
