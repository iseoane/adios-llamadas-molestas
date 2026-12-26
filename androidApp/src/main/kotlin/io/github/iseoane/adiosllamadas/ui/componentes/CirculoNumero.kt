// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.sp
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/** El número de un paso. */
@Composable
fun CirculoNumero(numero: Int) {
    // El círculo crece con la letra para que el número no se corte.
    val diametro = with(LocalDensity.current) { 32.sp.toDp() }
    Box(
        modifier = Modifier.size(diametro).background(Tema.colores.neutro, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(numero.toString(), style = Letra.numero)
    }
}
