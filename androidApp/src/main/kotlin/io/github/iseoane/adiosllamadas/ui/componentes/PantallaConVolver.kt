// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/**
 * Una pantalla que se desplaza, con su título y, si hay a dónde, «Volver». Lo de [abajo] va al pie de la
 * pantalla o, si no cabe, al final de lo que se desplaza.
 */
@Composable
fun PantallaConVolver(
    titulo: String,
    alVolver: (() -> Unit)?,
    conFoco: Boolean = false,
    abajo: (@Composable ColumnScope.() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit,
) {
    Surface(Modifier.fillMaxSize(), color = Tema.colores.fondo, contentColor = Tema.colores.tinta) {
        BoxWithConstraints(Modifier.safeDrawingPadding()) {
            Column(
                modifier =
                Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
                    .heightIn(min = maxHeight)
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (alVolver != null) BotonVolver(alVolver)
                    val foco = if (conFoco) Modifier.focoAlLlegar() else Modifier
                    Text(
                        titulo,
                        Modifier.padding(horizontal = 4.dp).semantics { heading() }.then(foco),
                        style = Letra.tituloHistorial,
                    )
                    contenido()
                }
                if (abajo != null) {
                    Column(Modifier.padding(top = 24.dp), Arrangement.spacedBy(12.dp), content = abajo)
                }
            }
        }
    }
}
