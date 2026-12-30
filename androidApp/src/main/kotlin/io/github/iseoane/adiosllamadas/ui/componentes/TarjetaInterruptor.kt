// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.ui.llamadas.letraMuyGrande
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/** Una tarjeta que es toda ella un interruptor, para que TalkBack la lea de una vez. */
@Composable
fun TarjetaInterruptor(
    nombre: String,
    encendido: Boolean,
    debajo: String?,
    alCambiar: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tarjeta =
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Tema.colores.superficie)
            .toggleable(value = encendido, role = Role.Switch, onValueChange = alCambiar)
            .padding(16.dp)
    // Con la letra muy grande, el interruptor al lado parte las palabras del nombre: pasa debajo.
    if (letraMuyGrande()) {
        Column(tarjeta, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Textos(nombre, debajo)
            Interruptor(encendido)
        }
    } else {
        Row(
            modifier = tarjeta,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Textos(nombre, debajo, Modifier.weight(1f))
            Interruptor(encendido)
        }
    }
}

@Composable
private fun Textos(
    nombre: String,
    debajo: String?,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(nombre, style = Letra.tituloTarjeta)
        debajo?.let { Text(it, style = Letra.cuerpo) }
    }
}

// Solo el dibujo: quien lo contiene es el que se pulsa y dice su estado.
@Composable
private fun Interruptor(encendido: Boolean) {
    val colores = Tema.colores
    Box(
        modifier =
        Modifier
            .size(width = 64.dp, height = 40.dp)
            .background(if (encendido) colores.acento else colores.superficie, CircleShape)
            .border(2.dp, if (encendido) colores.acentoTexto else colores.control, CircleShape)
            .padding(horizontal = 6.dp),
        contentAlignment = if (encendido) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(Modifier.size(28.dp).background(if (encendido) colores.sobreAcento else colores.control, CircleShape))
    }
}
