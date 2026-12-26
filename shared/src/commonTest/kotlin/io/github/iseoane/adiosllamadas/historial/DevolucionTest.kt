// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.historial

import io.github.iseoane.adiosllamadas.COMERCIAL
import io.github.iseoane.adiosllamadas.FIJO
import io.github.iseoane.adiosllamadas.MOVIL
import io.github.iseoane.adiosllamadas.NivelAviso
import io.github.iseoane.adiosllamadas.datos.ModoAplicado
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.evento
import kotlin.test.Test
import kotlin.test.assertEquals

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
}
