// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/** Una de las opciones de una lista en la que solo se elige una. Toda la tarjeta es el botón. */
@Composable
fun Opcion(
    titulo: String,
    elegida: Boolean,
    alElegir: () -> Unit,
    explicacion: String? = null,
) {
    val colores = Tema.colores
    val forma = RoundedCornerShape(20.dp)
    Row(
        modifier =
        Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(colores.superficie)
            .border(
                if (elegida) 2.5.dp else 1.5.dp,
                if (elegida) colores.acentoTexto else colores.borde,
                forma,
            )
            .selectable(selected = elegida, role = Role.RadioButton, onClick = alElegir)
            .heightIn(min = 64.dp)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
            Modifier
                .size(28.dp)
                .border(2.5.dp, if (elegida) colores.acentoTexto else colores.control, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (elegida) Box(Modifier.size(14.dp).background(colores.acentoTexto, CircleShape))
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(titulo, style = Letra.tituloTarjeta)
            explicacion?.let { Text(it, color = colores.secundario, style = Letra.cuerpo) }
        }
    }
}
