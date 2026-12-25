// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.componentes

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

private val ALTURA_TACTIL = 56.dp
private val MARGEN_DE_VARIAS_LINEAS = 12.dp

/** La apariencia de un botón relleno; [alturaMinima] nunca baja de la zona táctil. */
data class EstiloBoton(
    val fondo: Color,
    val tinta: Color,
    val letra: TextStyle,
    val alturaMinima: Dp = ALTURA_TACTIL,
)

object EstilosBoton {
    val accion: EstiloBoton
        @Composable
        @ReadOnlyComposable
        get() = EstiloBoton(Tema.colores.acento, Tema.colores.sobreAcento, Letra.boton)

    /** El que cierra una pantalla. */
    val final: EstiloBoton
        @Composable
        @ReadOnlyComposable
        get() = EstiloBoton(Tema.colores.tinta, Tema.colores.sobreTinta, Letra.botonFinal, 60.dp)
}

/** Botón relleno a todo el ancho, que crece con la letra. */
@Composable
fun BotonPrincipal(
    texto: String,
    alPulsar: () -> Unit,
    modifier: Modifier = Modifier,
    activado: Boolean = true,
    estilo: EstiloBoton = EstilosBoton.accion,
) {
    Button(
        onClick = alPulsar,
        modifier = modifier.fillMaxWidth().heightIn(min = estilo.alturaMinima),
        enabled = activado,
        shape = CircleShape,
        colors =
        ButtonDefaults.buttonColors(
            containerColor = estilo.fondo,
            contentColor = estilo.tinta,
            disabledContainerColor = Tema.colores.neutro,
            disabledContentColor = Tema.colores.secundario,
        ),
    ) {
        Text(texto, style = estilo.letra, textAlign = TextAlign.Center)
    }
}

@Composable
fun BotonVolver(
    alPulsar: () -> Unit,
    modifier: Modifier = Modifier,
) = BotonContorno(stringResource(R.string.volver), R.drawable.ic_volver, alPulsar, modifier)

/** Botón con contorno, con la palabra que dice lo que hace y, delante, un [icono] si lo tiene. */
@Composable
fun BotonContorno(
    texto: String,
    @DrawableRes icono: Int?,
    alPulsar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Con una línea basta la altura táctil; con más, el texto tocaría el borde.
    var variasLineas by remember { mutableStateOf(false) }
    val margen = if (variasLineas) MARGEN_DE_VARIAS_LINEAS else 0.dp
    OutlinedButton(
        onClick = alPulsar,
        modifier = modifier.heightIn(min = ALTURA_TACTIL),
        shape = CircleShape,
        border = BorderStroke(1.5.dp, Tema.colores.borde),
        colors =
        ButtonDefaults.outlinedButtonColors(
            containerColor = Tema.colores.superficie,
            contentColor = Tema.colores.tinta,
        ),
        contentPadding =
        PaddingValues(
            start = if (icono == null) 20.dp else 14.dp,
            top = margen,
            end = 20.dp,
            bottom = margen,
        ),
    ) {
        if (icono != null) {
            Icon(painterResource(icono), contentDescription = null, Modifier.size(24.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(texto, style = Letra.boton, onTextLayout = { variasLineas = it.lineCount > 1 })
    }
}
