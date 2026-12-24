// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.bienvenida

import android.Manifest
import android.app.Activity
import android.app.NotificationManager
import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings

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

/** Lee del sistema el estado de cada paso y olvida los bloqueos que ya no lo son. */
fun leerEstado(
    actividad: Activity,
    preferencias: PreferenciasBienvenida,
): EstadoBienvenida {
    fun concedido(permiso: String) = actividad.checkSelfPermission(permiso) == PackageManager.PERMISSION_GRANTED

    fun bloqueado(permiso: String): Boolean {
        if (concedido(permiso) || actividad.shouldShowRequestPermissionRationale(permiso)) {
            preferencias.recordarBloqueo(permiso, false)
        }
        return preferencias.bloqueado(permiso)
    }

    fun estado(paso: Paso): EstadoPaso {
        val permiso = checkNotNull(permisoDe(paso))
        return estadoPermiso(concedido(permiso), bloqueado(permiso))
    }

    val roles = actividad.getSystemService(RoleManager::class.java)
    val rolConcedido = tieneRolDeFiltrado(actividad)
    if (rolConcedido) preferencias.rechazosRol = 0

    // Con el permiso concedido, los avisos pueden seguir desactivados.
    val avisos = permisoDe(Paso.AVISOS)
    val avisosEnAjustes = avisos == null || bloqueado(avisos) || concedido(avisos)

    return EstadoBienvenida(
        filtrar =
        estadoRol(
            disponible = roles.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING),
            concedido = rolConcedido,
            rechazos = preferencias.rechazosRol,
        ),
        contactos = estado(Paso.CONTACTOS),
        avisos =
        estadoPermiso(
            actividad.getSystemService(NotificationManager::class.java).areNotificationsEnabled(),
            avisosEnAjustes,
        ),
        llamadas = estado(Paso.LLAMADAS),
    )
}

/** Abre los ajustes del sistema donde se concede lo que pide [paso]. */
fun abrirAjustes(
    contexto: Context,
    paso: Paso,
) {
    val app = Uri.fromParts("package", contexto.packageName, null)
    val deLaApp = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, app)
    val intent =
        when (paso) {
            Paso.FILTRAR -> Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)

            Paso.AVISOS ->
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, contexto.packageName)

            Paso.CONTACTOS, Paso.LLAMADAS -> deLaApp
        }
    try {
        contexto.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // Android avisa de que algún móvil puede no tener la pantalla de apps predeterminadas.
        contexto.startActivity(deLaApp)
    }
}
