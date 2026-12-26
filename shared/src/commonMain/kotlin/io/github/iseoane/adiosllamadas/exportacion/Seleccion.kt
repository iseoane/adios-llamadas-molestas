// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.exportacion

import io.github.iseoane.adiosllamadas.historial.Calendario

private const val DIAS_DE_UNA_SEMANA = 7
private const val DIAS_DE_UN_MES = 30

/** Las llamadas que entran en el fichero: las de los últimos [dias] días, contando hoy; todas si es nulo. */
enum class PeriodoExportacion(
    val dias: Int?,
) {
    SIETE_DIAS(DIAS_DE_UNA_SEMANA),
    TREINTA_DIAS(DIAS_DE_UN_MES),
    TODAS(null),
}

/** Primer instante que entra en el [periodo]. */
fun Calendario.desdeMs(periodo: PeriodoExportacion): Long {
    val dias = periodo.dias ?: return Long.MIN_VALUE
    return inicioDeLosUltimosMs(dias)
}

enum class FormatoExportacion(
    val extension: String,
    val tipoMime: String,
) {
    PDF("pdf", "application/pdf"),
    CSV("csv", "text/csv"),
}
