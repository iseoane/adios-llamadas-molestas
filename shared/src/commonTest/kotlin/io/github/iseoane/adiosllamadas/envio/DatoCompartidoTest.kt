// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.envio

import io.github.iseoane.adiosllamadas.Senal
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import kotlin.test.Test
import kotlin.test.assertEquals

class DatoCompartidoTest {
    @Test
    fun todoCampoQueSeEnviaLoCuentaQueSeComparte() {
        // Con todos los datos: los que faltan no van en el JSON.
        val llamada =
            LlamadaCompartida(
                id = "a",
                numero = "612345678",
                hora = "2026-12-20T10",
                orden = 1,
                resultado = ResultadoLlamada.CONTESTADA,
                conversacion = ConversacionCompartida.CORTA,
                timbreSegundos = 12,
                respuesta = Respuesta.PUBLICIDAD,
                puntuacion = 45,
                senales = Senal.entries.toSet(),
            )

        // El «id» es al azar y no dice nada de la llamada ni de la persona: no hay qué contar.
        assertEquals(DatoCompartido.entries.flatMap { it.campos }.toSet(), llamada.aJson().keys - "id")
    }
}
