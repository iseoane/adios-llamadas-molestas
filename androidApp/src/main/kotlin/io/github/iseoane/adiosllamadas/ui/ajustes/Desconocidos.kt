// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import androidx.annotation.StringRes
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.ui.bienvenida.EstadoBienvenida
import io.github.iseoane.adiosllamadas.ui.bienvenida.EstadoPaso
import io.github.iseoane.adiosllamadas.ui.llamadas.Lectura
import io.github.iseoane.adiosllamadas.ui.llamadas.letraMuyGrande
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/** Si se avisa de los números que no están en los contactos. */
@Composable
fun PantallaDesconocidos(
    ajustes: Lectura<Ajustes>?,
    permisos: EstadoBienvenida,
    sinGuardar: Boolean,
    alCambiar: (Boolean) -> Unit,
    alVolver: () -> Unit,
) {
    ApartadoDeAjuste(stringResource(R.string.apartado_desconocidos), ajustes, sinGuardar, alVolver) {
        Desconocidos(it.avisarDesconocidos, permisos, alCambiar)
    }
}

@Composable
private fun Desconocidos(
    avisar: Boolean,
    permisos: EstadoBienvenida,
    alCambiar: (Boolean) -> Unit,
) {
    val colores = Tema.colores
    val falta = faltaParaAvisarDeDesconocidos(permisos)
    // Toda la tarjeta es el interruptor: TalkBack la lee de una vez.
    val tarjeta =
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colores.superficie)
            .toggleable(value = avisar, role = Role.Switch, onValueChange = alCambiar)
            .padding(16.dp)
    // Con la letra muy grande, el interruptor al lado parte las palabras del título: pasa debajo.
    if (letraMuyGrande()) {
        Column(tarjeta, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Explicacion(falta)
            Interruptor(avisar)
        }
    } else {
        Row(
            modifier = tarjeta,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Explicacion(falta, Modifier.weight(1f))
            Interruptor(avisar)
        }
    }
}

@Composable
private fun Explicacion(
    @StringRes falta: Int?,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.ajustes_desconocidos_interruptor), style = Letra.tituloTarjeta)
        falta?.let { Text(stringResource(it), style = Letra.cuerpo) }
    }
}

@StringRes
private fun faltaParaAvisarDeDesconocidos(permisos: EstadoBienvenida): Int? {
    val contactos = permisos.contactos != EstadoPaso.HECHO
    val avisos = !permisos.seAvisaDeDesconocidos
    return when {
        contactos && avisos -> R.string.desconocidos_sin_nada
        contactos -> R.string.desconocidos_sin_contactos
        avisos -> R.string.desconocidos_sin_avisos
        else -> null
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
