// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import io.github.iseoane.adiosllamadas.R

/** Cada apartado de Ajustes, en el orden en que salen. */
enum class Apartado(
    @get:StringRes val titulo: Int,
    @get:DrawableRes val icono: Int,
) {
    PUBLICIDAD(R.string.apartado_publicidad, R.drawable.ic_silenciar),
    DESCONOCIDOS(R.string.apartado_desconocidos, R.drawable.ic_sospechosa),
    AVISAR_A_OTROS(R.string.apartado_avisar_a_otros, R.drawable.ic_personas),
    SILENCIADOS(R.string.apartado_silenciados, R.drawable.ic_telefono),
    NO_TE_AVISA(R.string.apartado_no_te_avisa, R.drawable.ic_pregunta),
    MAS(R.string.apartado_mas, R.drawable.ic_ajustes),
}
