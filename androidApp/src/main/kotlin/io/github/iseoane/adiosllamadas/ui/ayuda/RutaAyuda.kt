// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ayuda

import android.content.ActivityNotFoundException
import android.content.Context
import android.os.Build
import android.os.PowerManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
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
    // Sobreviven a que el sistema cierre la app mientras se está en los ajustes.
    var abiertos by rememberSaveable { mutableStateOf(false) }
    var haVuelto by rememberSaveable { mutableStateOf(false) }
    var sinLimite by remember { mutableStateOf(sinLimiteDeBateria(contexto)) }
    LifecycleResumeEffect(contexto) {
        sinLimite = sinLimiteDeBateria(contexto)
        if (abiertos) haVuelto = true
        onPauseOrDispose {}
    }
    PantallaAyuda(
        marca = MarcaMovil.de(Build.MANUFACTURER, Build.BRAND),
        estado = EstadoAyuda(sinAjustes, haVuelto, sinLimite),
        alAbrirAjustes = {
            sinAjustes =
                try {
                    contexto.startActivity(ajustesDeLaApp(contexto))
                    abiertos = true
                    false
                } catch (_: ActivityNotFoundException) {
                    true
                }
        },
        enBienvenida = enBienvenida,
        alSalir = alSalir,
    )
}

/** Si la app está en «Sin restricciones». No pide permiso, y no dice nada de los ajustes propios de cada marca. */
private fun sinLimiteDeBateria(contexto: Context): Boolean {
    val bateria = contexto.getSystemService(PowerManager::class.java)
    return bateria.isIgnoringBatteryOptimizations(contexto.packageName)
}
