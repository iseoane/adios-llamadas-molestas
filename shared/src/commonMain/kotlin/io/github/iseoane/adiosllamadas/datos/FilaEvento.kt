// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.NivelAviso
import io.github.iseoane.adiosllamadas.Senal
import io.github.iseoane.adiosllamadas.TipoNumero

@Suppress("LongParameterList") // Una columna por parámetro, como las entrega la consulta.
internal fun aEvento(
    id: Long,
    numeroOriginal: String?,
    numeroNacional: String?,
    tipoNumero: TipoNumero,
    direccion: Direccion,
    instanteMs: Long,
    timbreMs: Long?,
    resultado: ResultadoLlamada,
    modoAplicado: ModoAplicado,
    puntuacion: Long,
    categoria: Categoria,
    motivos: List<String>,
    duracionMs: Long?,
    resultadoSaliente: ResultadoSaliente?,
    notificacionPregunta: Boolean,
    nivel: NivelAviso,
    senales: Set<Senal>,
) = EventoLlamada(
    id = id,
    datos =
    DatosEvento(
        numeroOriginal = numeroOriginal,
        numeroNacional = numeroNacional,
        tipoNumero = tipoNumero,
        direccion = direccion,
        instanteMs = instanteMs,
        timbreMs = timbreMs,
        resultado = resultado,
        modoAplicado = modoAplicado,
        puntuacion = puntuacion.toInt(),
        categoria = categoria,
        motivos = motivos,
        duracionMs = duracionMs,
        resultadoSaliente = resultadoSaliente,
        notificacionPregunta = notificacionPregunta,
        nivel = nivel,
        senales = senales,
    ),
)
