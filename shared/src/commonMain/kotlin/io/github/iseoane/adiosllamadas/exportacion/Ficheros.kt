// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.exportacion

import io.github.iseoane.adiosllamadas.Plazos
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.number

/** Lo que termina el nombre de un fichero que se está escribiendo. */
const val SUFIJO_PARCIAL = ".parcial"

data class FicheroExportado(
    val nombre: String,
    val modificadoMs: Long,
)

/**
 * Un nombre sin datos personales y distinto cada vez, para no escribir encima de un fichero que otra app
 * puede estar leyendo.
 */
fun nombreDeFichero(
    formato: FormatoExportacion,
    momento: LocalDateTime,
): String = with(momento) {
    val dia = "$year-${dos(month.number)}-${dos(day)}"
    val instante = "${dos(hour)}${dos(minute)}${dos(second)}-${nanosecond / NANOS_POR_MILISEGUNDO}"
    "llamadas-$dia-$instante.${formato.extension}"
}

/**
 * Los [ficheros] de la carpeta que hay que borrar: todos menos el último terminado, que se acaba de
 * compartir si tiene menos de [Plazos.CONSERVAR_EXPORTACION].
 */
fun sobrantes(
    ficheros: List<FicheroExportado>,
    ahoraMs: Long,
): List<String> {
    val ultimo = ficheros.filterNot { it.nombre.endsWith(SUFIJO_PARCIAL) }.maxByOrNull { it.modificadoMs }
    val conservado = ultimo?.takeIf { ahoraMs - it.modificadoMs < Plazos.CONSERVAR_EXPORTACION.inWholeMilliseconds }
    return ficheros.filter { it != conservado }.map { it.nombre }
}

private const val NANOS_POR_MILISEGUNDO = 1_000_000

private fun dos(valor: Int) = valor.toString().padStart(2, '0')
