// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.datos.Modo400
import io.github.iseoane.adiosllamadas.ui.componentes.Opcion
import io.github.iseoane.adiosllamadas.ui.llamadas.Lectura

/** Qué se hace con las llamadas 400. */
@Composable
fun PantallaPublicidad(
    ajustes: Lectura<Ajustes>?,
    sinGuardar: Boolean,
    alElegir: (Modo400) -> Unit,
    alVolver: () -> Unit,
) {
    ApartadoDeAjuste(stringResource(R.string.ajustes_pregunta), ajustes, sinGuardar, alVolver) {
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Modo400.entries.forEach { modo ->
                val (titulo, explicacion) = textosDe(modo)
                Opcion(
                    stringResource(titulo),
                    elegida = modo == it.modo400,
                    alElegir = { alElegir(modo) },
                    explicacion = stringResource(explicacion),
                )
            }
        }
    }
}

private fun textosDe(modo: Modo400): Pair<Int, Int> = when (modo) {
    Modo400.SILENCIAR -> R.string.modo_silenciar_titulo to R.string.modo_silenciar_explicacion
    Modo400.RECHAZAR -> R.string.modo_rechazar_titulo to R.string.modo_rechazar_explicacion
    Modo400.AVISAR -> R.string.modo_avisar_titulo to R.string.modo_avisar_explicacion
}
