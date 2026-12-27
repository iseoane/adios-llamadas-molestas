// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.historial.Timbre
import io.github.iseoane.adiosllamadas.historial.timbre
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

internal val ESQUINA = 20.dp

/** Cuánto sonó la llamada; nada si el móvil no sonó. */
@Composable
internal fun CuantoSono(datos: DatosEvento) {
    val texto =
        when (val timbre = datos.timbre) {
            Timbre.NoSono -> return

            Timbre.SinMedir -> stringResource(R.string.no_disponible)

            is Timbre.Medido -> {
                val segundos = timbre.segundos.toInt()
                pluralStringResource(R.plurals.detalle_segundos, segundos, segundos)
            }
        }
    Bloque {
        // TalkBack lee el rótulo y el valor de una vez.
        Column(
            Modifier.fillMaxWidth().padding(vertical = 14.dp).semantics(mergeDescendants = true) {},
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(stringResource(R.string.detalle_cuanto_sono), color = Tema.colores.secundario, style = Letra.cuerpo)
            Text(texto, style = Letra.dato)
        }
    }
}

@Composable
internal fun Bloque(
    forma: RoundedCornerShape = RoundedCornerShape(ESQUINA),
    contenido: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().background(Tema.colores.superficie, forma).padding(horizontal = 20.dp),
        content = contenido,
    )
}
