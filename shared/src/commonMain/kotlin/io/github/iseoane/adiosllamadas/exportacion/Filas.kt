// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.exportacion

import io.github.iseoane.adiosllamadas.TipoNumero
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.ModoAplicado
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.formatearNumero
import io.github.iseoane.adiosllamadas.historial.Calendario
import io.github.iseoane.adiosllamadas.historial.Desenlace
import io.github.iseoane.adiosllamadas.historial.desenlace
import kotlinx.datetime.LocalDateTime

/** Una llamada tal como sale en el fichero. No lleva puntuación ni motivos. */
data class FilaExportada(
    val fecha: String,
    val hora: String,
    val numero: String,
    val tipo: String,
    val resultado: String,
    val modo: String,
    val respuesta: String,
) {
    /** En el orden de [TextosExportacion.columnas]. */
    val celdas: List<String>
        get() = listOf(fecha, hora, numero, tipo, resultado, modo, respuesta)
}

/**
 * Las palabras del fichero, que pone la app desde sus textos, y la forma de escribir la fecha y la hora.
 * [noEraPublicidad] sustituye a «Alguien que conozco» en una llamada 400.
 */
@Suppress("LongParameterList") // Cada grupo de palabras con su nombre.
class TextosExportacion(
    val columnas: List<String>,
    val tipos: Map<TipoNumero, String>,
    val desenlaces: Map<Desenlace, String>,
    val modos: Map<ModoAplicado, String>,
    val respuestas: Map<Respuesta, String>,
    val noEraPublicidad: String,
    val fecha: (LocalDateTime) -> String,
    val hora: (LocalDateTime) -> String,
)

/** La fila de una llamada, con la hora del móvil de [calendario]. */
fun TextosExportacion.fila(
    calendario: Calendario,
    datos: DatosEvento,
    respuesta: Respuesta?,
): FilaExportada {
    val momento = calendario.momento(datos.instanteMs)
    val dijoQueNoEra = respuesta == Respuesta.CONOCIDO && datos.tipoNumero == TipoNumero.COMERCIAL_400
    return FilaExportada(
        fecha = fecha(momento),
        hora = hora(momento),
        numero = formatearNumero(datos.numeroOriginal, datos.numeroNacional).orEmpty(),
        tipo = tipos.getValue(datos.tipoNumero),
        resultado = desenlaces.getValue(datos.desenlace),
        modo = modos.getValue(datos.modoAplicado),
        respuesta = if (dijoQueNoEra) noEraPublicidad else respuesta?.let { respuestas.getValue(it) }.orEmpty(),
    )
}
