// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.componentes

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.ui.tema.Letra

/** Lo de [arriba], el [contenido] en medio y los [botones] abajo; se desplaza si no cabe. */
@Composable
fun Pagina(
    arriba: @Composable () -> Unit,
    botones: @Composable () -> Unit,
    contenido: @Composable () -> Unit,
) {
    BoxWithConstraints(Modifier.safeDrawingPadding()) {
        Column(
            modifier =
            Modifier
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
                .heightIn(min = maxHeight)
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Siempre ocupa su sitio, para que el contenido quede en medio también sin nada arriba.
            Column { arriba() }
            Column(
                Modifier.fillMaxWidth().padding(vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) { contenido() }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { botones() }
        }
    }
}

/** El título de un paso, con el foco al llegar. */
@Composable
fun TituloDePaso(
    texto: String,
    alineacion: TextAlign,
) {
    Text(
        texto,
        Modifier.semantics { heading() }.focoAlLlegar(),
        textAlign = alineacion,
        style = Letra.tituloPantalla,
    )
}

/** Recibe el foco al llegar a la pantalla, para que TalkBack empiece por aquí. */
@Composable
internal fun Modifier.focoAlLlegar(): Modifier {
    val foco = remember { FocusRequester() }
    // Al girar o recrear la pantalla no se repite: movería lo que se está leyendo.
    var enfocado by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!enfocado) foco.requestFocus()
        enfocado = true
    }
    return focusRequester(foco).focusable()
}
