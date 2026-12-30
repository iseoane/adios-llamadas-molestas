// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.avisar

import androidx.annotation.StringRes
import io.github.iseoane.adiosllamadas.R

/** Una línea de «Se comparte» y los [campos] de `LlamadaCompartida.aJson` que cuenta. */
internal class LineaCompartida(
    @get:StringRes val texto: Int,
    val campos: Set<String>,
)

internal val SE_COMPARTE =
    listOf(
        LineaCompartida(R.string.se_comparte_numero, setOf("numero", "hora", "orden")),
        LineaCompartida(R.string.se_comparte_llamada, setOf("resultado", "conversacion", "timbre_s")),
        LineaCompartida(R.string.se_comparte_sospecha, setOf("respuesta", "puntuacion", "senales")),
    )
