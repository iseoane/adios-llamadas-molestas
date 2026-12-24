// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.ui.tema.Tema

@Composable
fun Tarjeta(
    modifier: Modifier = Modifier,
    color: Color = Tema.colores.superficie,
    contenido: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier =
        modifier
            .fillMaxWidth()
            .background(color, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = contenido,
    )
}
