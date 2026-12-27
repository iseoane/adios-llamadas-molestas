// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.ui.componentes.BotonContorno
import io.github.iseoane.adiosllamadas.ui.componentes.PantallaConVolver
import io.github.iseoane.adiosllamadas.ui.componentes.TextoBloqueos

/** Por qué pueden no llegar las llamadas o los avisos: los bloqueos ajenos y los móviles que paran la app. */
@Composable
fun PantallaNoTeAvisa(
    alVerAyuda: () -> Unit,
    alVolver: () -> Unit,
) {
    PantallaConVolver(stringResource(R.string.apartado_no_te_avisa), alVolver) {
        Column(Modifier.padding(horizontal = 4.dp)) { TextoBloqueos() }
        BotonContorno(
            stringResource(R.string.ayuda_marca_titulo),
            icono = null,
            alVerAyuda,
            Modifier.fillMaxWidth(),
        )
    }
}
