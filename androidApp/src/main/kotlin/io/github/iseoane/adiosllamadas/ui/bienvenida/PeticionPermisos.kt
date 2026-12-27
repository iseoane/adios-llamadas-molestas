// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.bienvenida

import android.app.Activity
import android.os.SystemClock
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect

/** Cómo está cada paso, y cómo pedir el que falta. */
class PeticionPermisos(
    val estado: EstadoBienvenida,
    val pedir: (Paso) -> Unit,
)

/** El rol y los permisos, leídos al entrar y cada vez que se vuelve. */
@Composable
fun recordarEstadoPermisos(preferencias: PreferenciasBienvenida): MutableState<EstadoBienvenida> {
    val actividad: Activity = checkNotNull(LocalActivity.current)
    val estado = remember { mutableStateOf(leerEstado(actividad, preferencias)) }
    // También al volver de los ajustes del sistema o de un diálogo.
    LifecycleResumeEffect(actividad) {
        estado.value = leerEstado(actividad, preferencias)
        onPauseOrDispose {}
    }
    return estado
}

/** Une el rol, los permisos y los ajustes del sistema con la pantalla que los pide. */
@Composable
fun recordarPeticionPermisos(preferencias: PreferenciasBienvenida): PeticionPermisos {
    val actividad: Activity = checkNotNull(LocalActivity.current)
    var estado by recordarEstadoPermisos(preferencias)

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

    return PeticionPermisos(estado) { paso ->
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
    }
}
