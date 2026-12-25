// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import java.io.File

/** Guarda en [fichero] el nombre del modo. */
class CopiaModo400EnFichero(
    fichero: File,
) : CopiaEnFichero<Modo400>(
    fichero,
    aTexto = { it.name },
    deTexto = { texto -> Modo400.entries.firstOrNull { it.name == texto } },
),
    CopiaModo400
