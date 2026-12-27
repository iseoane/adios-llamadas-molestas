// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.NivelAviso
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.ui.componentes.CabeceraDesplegable
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/** Cómo se enseña un nivel de aviso: el rojo se distingue por el texto y el icono, además del color. */
internal enum class AspectoNivel(
    val texto: Int,
    /** El nivel en una o dos palabras, para las filas del historial. */
    val palabra: Int,
    val icono: Int,
) {
    AMARILLO(R.string.nivel_amarillo, R.string.aviso_sospechosa_titulo, R.drawable.ic_sospechosa),
    ROJO(R.string.nivel_rojo, R.string.aviso_muy_sospechosa_titulo, R.drawable.ic_muy_sospechosa),
}

internal val NivelAviso.aspecto: AspectoNivel?
    get() = when (this) {
        NivelAviso.NINGUNO -> null
        NivelAviso.AMARILLO -> AspectoNivel.AMARILLO
        NivelAviso.ROJO -> AspectoNivel.ROJO
    }

/** Un icono y unas palabras, en una línea o en las que hagan falta. */
@Composable
internal fun Etiqueta(
    texto: String,
    icono: Int,
    fondo: Color,
    tinta: Color,
) {
    Row(
        Modifier
            .background(fondo, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icono), contentDescription = null, Modifier.size(22.dp), tint = tinta)
        Text(texto, color = tinta, style = Letra.cuerpo.copy(fontWeight = FontWeight.Bold))
    }
}

/** El icono y las palabras de un nivel. */
@Composable
internal fun EtiquetaNivel(aspecto: AspectoNivel) {
    val colores = Tema.colores
    val rojo = aspecto == AspectoNivel.ROJO
    Etiqueta(
        stringResource(aspecto.texto),
        aspecto.icono,
        fondo = if (rojo) colores.publicidadFondo else colores.neutro,
        tinta = if (rojo) colores.publicidadTinta else colores.tinta,
    )
}

/**
 * «Por qué es sospechosa», con el icono del nivel, y sus motivos, cada uno en su frase. Sin motivos no hay
 * nada que abrir: solo el nivel.
 */
@Composable
internal fun PorQueEsSospechosa(
    aspecto: AspectoNivel,
    motivos: List<String>,
    abierto: Boolean,
    alCambiar: (Boolean) -> Unit,
) {
    if (motivos.isEmpty()) {
        EtiquetaNivel(aspecto)
        return
    }
    val titulo =
        if (aspecto == AspectoNivel.ROJO) R.string.por_que_muy_sospechosa else R.string.por_que_sospechosa
    CabeceraDesplegable(stringResource(titulo), abierto, alCambiar, aspecto.icono)
    if (abierto) {
        Bloque {
            Column(
                Modifier.fillMaxWidth().padding(vertical = 14.dp).semantics(mergeDescendants = true) {},
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                motivos.forEach { Text(stringResource(R.string.detalle_motivo, it), style = Letra.entrada) }
            }
        }
    }
}
