// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.bienvenida

import android.Manifest
import android.app.Activity
import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import io.github.iseoane.adiosllamadas.notificaciones.Notificaciones

fun tieneRolDeFiltrado(contexto: Context): Boolean {
    val roles = contexto.getSystemService(RoleManager::class.java)
    return roles.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) &&
        roles.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
}

fun pedirRolDeFiltrado(contexto: Context): Intent {
    val roles = contexto.getSystemService(RoleManager::class.java)
    return roles.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
}

/** El permiso que se pide en cada paso, o nulo si el paso no se concede con un permiso. */
fun permisoDe(paso: Paso): String? = when (paso) {
    Paso.FILTRAR -> null

    Paso.CONTACTOS -> Manifest.permission.READ_CONTACTS

    // Antes de Android 13 los avisos no se piden: se activan en los ajustes.
    Paso.AVISOS ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.POST_NOTIFICATIONS
        } else {
            null
        }

    Paso.LLAMADAS -> Manifest.permission.READ_PHONE_STATE
}

/** Lee del sistema el estado de cada paso y olvida las negativas que ya no cuentan. */
fun leerEstado(
    actividad: Activity,
    preferencias: PreferenciasBienvenida,
): EstadoBienvenida {
    val notificaciones = Notificaciones(actividad)

    fun concedido(permiso: String) = actividad.checkSelfPermission(permiso) == PackageManager.PERMISSION_GRANTED

    fun estado(paso: Paso): EstadoPaso {
        val permiso = checkNotNull(permisoDe(paso))
        if (concedido(permiso) || actividad.shouldShowRequestPermissionRationale(permiso)) {
            preferencias.recordarNegativas(paso, 0)
        }
        return estadoPaso(concedido(permiso), preferencias.negativas(paso))
    }

    fun estadoFiltrar(): EstadoPaso {
        val roles = actividad.getSystemService(RoleManager::class.java)
        if (!roles.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) return EstadoPaso.NO_DISPONIBLE
        val concedido = tieneRolDeFiltrado(actividad)
        if (concedido) preferencias.recordarNegativas(Paso.FILTRAR, 0)
        return estadoPaso(concedido, preferencias.negativas(Paso.FILTRAR))
    }

    fun estadoAvisos(): EstadoPaso {
        val permiso = permisoDe(Paso.AVISOS)
        if (permiso != null && !concedido(permiso)) return estado(Paso.AVISOS)
        // Con el permiso concedido, los avisos pueden seguir desactivados en los ajustes.
        preferencias.recordarNegativas(Paso.AVISOS, 0)
        return estadoSoloEnAjustes(notificaciones.seVen)
    }

    return EstadoBienvenida(
        filtrar = estadoFiltrar(),
        contactos = estado(Paso.CONTACTOS),
        avisos = estadoAvisos(),
        llamadas = estado(Paso.LLAMADAS),
        seAvisaDeDesconocidos = notificaciones.seVeElDeDesconocidos,
    )
}

/** La pantalla de esta app en los ajustes del sistema. */
fun ajustesDeLaApp(contexto: Context): Intent {
    val app = Uri.fromParts("package", contexto.packageName, null)
    return Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, app)
}

/** Abre los ajustes del sistema donde se concede lo que pide [paso]. */
fun abrirAjustes(
    contexto: Context,
    paso: Paso,
) {
    val deLaApp = ajustesDeLaApp(contexto)
    val intent =
        when (paso) {
            Paso.FILTRAR -> Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
            Paso.AVISOS -> Notificaciones(contexto).ajustes()
            Paso.CONTACTOS, Paso.LLAMADAS -> deLaApp
        }
    try {
        contexto.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // Android avisa de que algún móvil puede no tener la pantalla de apps predeterminadas.
        contexto.startActivity(deLaApp)
    }
}
