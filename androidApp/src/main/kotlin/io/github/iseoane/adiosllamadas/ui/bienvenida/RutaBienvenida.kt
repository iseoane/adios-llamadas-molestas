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

    // Sobreviven a que la actividad se recree con un diálogo abierto.
    var pedidoMs by rememberSaveable { mutableLongStateOf(0L) }
    var explicaba by rememberSaveable { mutableStateOf(false) }
    val pedirRol =
        rememberLauncherForActivityResult(StartActivityForResult()) { resultado ->
            if (resultado.resultCode != Activity.RESULT_OK) {
                val esperaMs = SystemClock.elapsedRealtime() - pedidoMs
                val negativas = negativasTrasCancelarRol(preferencias.negativas(Paso.FILTRAR), esperaMs)
                preferencias.recordarNegativas(Paso.FILTRAR, negativas)
            }
            estado = leerEstado(actividad, preferencias)
        }
    val pedirPermiso =
        rememberLauncherForActivityResult(RequestMultiplePermissions()) { resultados ->
            val esperaMs = SystemClock.elapsedRealtime() - pedidoMs
            for (paso in Paso.entries) {
                val permiso = permisoDe(paso)
                if (permiso == null || resultados[permiso] != false) continue
                val explica = actividad.shouldShowRequestPermissionRationale(permiso)
                val negativas =
                    negativasTrasNegarPermiso(preferencias.negativas(paso), explicaba, explica, esperaMs)
                preferencias.recordarNegativas(paso, negativas)
            }
            estado = leerEstado(actividad, preferencias)
        }

    PantallaBienvenida(
        estado = estado,
        alPulsar = { paso ->
            val permiso = permisoDe(paso)
            pedidoMs = SystemClock.elapsedRealtime()
            when {
                estado[paso] == EstadoPaso.EN_AJUSTES -> abrirAjustes(actividad, paso)

                paso == Paso.FILTRAR -> pedirRol.launch(pedirRolDeFiltrado(actividad))

                permiso != null -> {
                    explicaba = actividad.shouldShowRequestPermissionRationale(permiso)
                    pedirPermiso.launch(arrayOf(permiso))
                }
            }
        },
        alContinuar = {
            preferencias.terminada = true
            alContinuar()
        },
    )
}
