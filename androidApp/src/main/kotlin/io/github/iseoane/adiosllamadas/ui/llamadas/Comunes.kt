// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

private const val ESCALA_MUY_GRANDE = 1.5f

/** Con la letra muy grande, lo que va al lado del icono no cabe y pasa debajo. */
@Composable
fun letraMuyGrande(): Boolean = LocalDensity.current.fontScale >= ESCALA_MUY_GRANDE

/** Sale en lugar de las llamadas cuando la base no se puede leer. */
@Composable
fun AvisoFalloLectura(modifier: Modifier = Modifier) {
    Text(
        stringResource(R.string.fallo_al_leer),
        modifier.padding(horizontal = 4.dp, vertical = 16.dp),
        style = Letra.dato,
    )
}

/** El icono de la categoría; el texto que lo acompaña dice lo mismo, así que no se anuncia. */
@Composable
fun IconoCategoria(
    categoria: Categoria,
    diametro: Dp,
) {
    val colores = Tema.colores
    val comercial = categoria == Categoria.COMERCIAL
    IconoEnCirculo(
        if (comercial) R.drawable.ic_publicidad else R.drawable.ic_telefono,
        fondo = if (comercial) colores.publicidadFondo else colores.neutro,
        tinta = if (comercial) colores.publicidadTinta else colores.secundario,
        diametro = diametro,
    )
}

/** Un dibujo que acompaña a un texto, así que no se anuncia. */
@Composable
internal fun IconoEnCirculo(
    @DrawableRes icono: Int,
    fondo: Color,
    tinta: Color,
    diametro: Dp,
) {
    Box(Modifier.size(diametro).background(fondo, CircleShape), contentAlignment = Alignment.Center) {
        Icon(painterResource(icono), contentDescription = null, Modifier.size(diametro / 2), tint = tinta)
    }
}
