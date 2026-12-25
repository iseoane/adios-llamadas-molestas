// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.TipoNumero
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.Direccion
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.ModoAplicado
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import io.github.iseoane.adiosllamadas.historial.Calendario
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant

val ZONA = TimeZone.of("Europe/Madrid")
val CALENDARIO = Calendario(LocalDate(2026, 12, 20), ZONA)

fun instante(momento: String) = LocalDateTime.parse(momento).toInstant(ZONA)

private fun ms(momento: String) = instante(momento).toEpochMilliseconds()

fun publicidad(
    id: Long,
    momento: String,
) = EventoLlamada(
    id,
    DatosEvento(
        numeroOriginal = "400123456",
        numeroNacional = "400123456",
        tipoNumero = TipoNumero.COMERCIAL_400,
        direccion = Direccion.ENTRANTE,
        instanteMs = ms(momento),
        timbreMs = null,
        resultado = ResultadoLlamada.SILENCIADA,
        modoAplicado = ModoAplicado.SILENCIAR,
        puntuacion = 100,
        categoria = Categoria.COMERCIAL,
        motivos = emptyList(),
    ),
)

fun desconocida(
    id: Long,
    momento: String,
    numero: String = "612345678",
    duracionMs: Long? = null,
    resultado: ResultadoLlamada = ResultadoLlamada.CONTESTADA,
) = EventoLlamada(
    id,
    DatosEvento(
        numeroOriginal = numero,
        numeroNacional = numero,
        tipoNumero = TipoNumero.MOVIL,
        direccion = Direccion.ENTRANTE,
        instanteMs = ms(momento),
        timbreMs = null,
        resultado = resultado,
        modoAplicado = ModoAplicado.NINGUNO,
        puntuacion = 0,
        categoria = Categoria.NINGUNA,
        motivos = emptyList(),
        duracionMs = duracionMs,
    ),
)
