// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.ui.componentes.PantallaConVolver
import io.github.iseoane.adiosllamadas.ui.componentes.TextoDeFallo
import io.github.iseoane.adiosllamadas.ui.llamadas.Lectura
import io.github.iseoane.adiosllamadas.ui.tema.Letra

/**
 * La pantalla de un ajuste que se guarda. El [control] enseña lo guardado: mientras no se ha leído no sale,
 * y si no se puede leer o guardar, se dice.
 */
@Suppress("LongParameterList") // Lo que cambia de un apartado a otro.
@Composable
internal fun <T> ApartadoDeAjuste(
    titulo: String,
    ajustes: Lectura<T>?,
    sinGuardar: Boolean,
    alVolver: () -> Unit,
    abajo: (@Composable ColumnScope.() -> Unit)? = null,
    control: @Composable (T) -> Unit,
) {
    PantallaConVolver(titulo, alVolver, abajo = abajo) {
        when (ajustes) {
            is Lectura.Hecha -> control(ajustes.valor)
            Lectura.Fallida -> Text(stringResource(R.string.ajustes_fallo_al_leer), style = Letra.dato)
            null -> Unit
        }
        if (sinGuardar) TextoDeFallo(stringResource(R.string.fallo_al_guardar))
    }
}
