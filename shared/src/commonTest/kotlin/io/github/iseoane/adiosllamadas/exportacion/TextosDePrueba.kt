// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.exportacion

import io.github.iseoane.adiosllamadas.TipoNumero
import io.github.iseoane.adiosllamadas.datos.ModoAplicado
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.historial.Desenlace

/** Las palabras son los nombres de los enumerados, para ver cuál se elige. */
val textosDePrueba =
    TextosExportacion(
        columnas = listOf("Fecha", "Hora", "Número", "Tipo", "Resultado", "Modo", "Respuesta"),
        tipos = TipoNumero.entries.associateWith { it.name },
        desenlaces = Desenlace.entries.associateWith { it.name },
        modos = ModoAplicado.entries.associateWith { it.name },
        respuestas = Respuesta.entries.associateWith { it.name },
        noEraPublicidad = "NO_ERA",
        fecha = { it.date.toString() },
        hora = { it.time.toString() },
    )
