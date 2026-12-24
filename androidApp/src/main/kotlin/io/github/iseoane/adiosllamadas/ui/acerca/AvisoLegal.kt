// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.acerca

/** Una parte ajena que incluye la app: [entrada] dice cuál es y [licencia] es su aviso, sin traducir. */
data class AvisoLegal(
    val titulo: String,
    val entrada: String,
    val licencia: String,
)
