// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.avisar

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.iseoane.adiosllamadas.AplicacionAdiosLlamadas
import io.github.iseoane.adiosllamadas.ui.bienvenida.PreferenciasBienvenida

/** Une la decisión con lo que se comparte. Solo se abre si la app lleva la dirección del servidor. */
@Composable
fun RutaAvisar(
    preferencias: PreferenciasBienvenida,
    @StringRes textoFinal: Int,
    alTerminar: () -> Unit,
    alAtras: () -> Unit,
    arriba: @Composable () -> Unit = {},
    atender: (() -> Unit) -> Unit = { it() },
) {
    val dependencias = (LocalContext.current.applicationContext as AplicacionAdiosLlamadas).dependencias
    val modelo =
        viewModel {
            val compartir = checkNotNull(dependencias.compartir)
            ModeloAvisar(
                PeticionesAvisar(compartir::activar, compartir::desactivar) { compartir.borrados },
                ambito = dependencias.ambitoDePantallas,
                alDecidir = preferencias::decidirAvisar,
                alFallar = dependencias::anotarFalloCompartir,
            )
        }
    PantallaAvisar(modelo, textoFinal, alTerminar, alAtras, arriba, atender)
}
