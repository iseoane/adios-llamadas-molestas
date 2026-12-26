// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ayuda

import android.content.ActivityNotFoundException
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import io.github.iseoane.adiosllamadas.MarcaMovil
import io.github.iseoane.adiosllamadas.ui.bienvenida.ajustesDeLaApp

/** Une la ayuda con la marca del móvil y los ajustes del sistema. */
@Composable
fun RutaAyuda(
    enBienvenida: Boolean,
    alSalir: () -> Unit,
) {
    val contexto = LocalContext.current
    var sinAjustes by rememberSaveable { mutableStateOf(false) }
    PantallaAyuda(
        marca = MarcaMovil.de(Build.MANUFACTURER, Build.BRAND),
        sinAjustes = sinAjustes,
        alAbrirAjustes = {
            sinAjustes =
                try {
                    contexto.startActivity(ajustesDeLaApp(contexto))
                    false
                } catch (_: ActivityNotFoundException) {
                    true
                }
        },
        enBienvenida = enBienvenida,
        alSalir = alSalir,
    )
}
