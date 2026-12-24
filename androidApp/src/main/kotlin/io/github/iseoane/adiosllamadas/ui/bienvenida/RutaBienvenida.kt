// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.bienvenida

import android.app.Activity
import android.os.SystemClock
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect

/** Une la pantalla de bienvenida con el rol, los permisos y los ajustes del sistema. */
@Composable
fun RutaBienvenida(
    preferencias: PreferenciasBienvenida,
    alContinuar: () -> Unit,
) {
    val actividad: Activity = checkNotNull(LocalActivity.current)
    var estado by remember { mutableStateOf(leerEstado(actividad, preferencias)) }
    // También al volver de los ajustes del sistema o de un diálogo.
    LifecycleResumeEffect(actividad) {
        estado = leerEstado(actividad, preferencias)
        onPauseOrDispose {}
    }

    var rolPedidoMs by rememberSaveable { mutableLongStateOf(0L) }
    val pedirRol =
        rememberLauncherForActivityResult(StartActivityForResult()) { resultado ->
            if (resultado.resultCode != Activity.RESULT_OK) {
                val esperaMs = SystemClock.elapsedRealtime() - rolPedidoMs
                preferencias.rechazosRol = rechazosTrasCancelar(preferencias.rechazosRol, esperaMs)
            }
            estado = leerEstado(actividad, preferencias)
        }
    val pedirPermiso =
        rememberLauncherForActivityResult(RequestMultiplePermissions()) { resultados ->
            resultados
                .filter { (permiso, concedido) ->
                    !concedido && !actividad.shouldShowRequestPermissionRationale(permiso)
                }.keys
                .forEach { preferencias.recordarBloqueo(it, true) }
            estado = leerEstado(actividad, preferencias)
        }

    PantallaBienvenida(
        estado = estado,
        alPulsar = { paso ->
            val permiso = permisoDe(paso)
            when {
                estado[paso] == EstadoPaso.EN_AJUSTES -> abrirAjustes(actividad, paso)

                paso == Paso.FILTRAR -> {
                    rolPedidoMs = SystemClock.elapsedRealtime()
                    pedirRol.launch(pedirRolDeFiltrado(actividad))
                }

                permiso != null -> pedirPermiso.launch(arrayOf(permiso))
            }
        },
        alContinuar = {
            preferencias.terminada = true
            alContinuar()
        },
    )
}
