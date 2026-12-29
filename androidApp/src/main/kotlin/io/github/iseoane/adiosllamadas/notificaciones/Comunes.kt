// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.notificaciones

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.net.Uri
import io.github.iseoane.adiosllamadas.ActividadPrincipal
import io.github.iseoane.adiosllamadas.R

internal const val ESQUEMA = "adiosllamadas"

// Cada aviso de una llamada se distingue por su etiqueta; el resumen del grupo no la lleva.
internal const val ID_AVISO = 1
internal const val ID_RESUMEN = 2

internal const val EXTRA_ID_LLAMADA = "id_llamada"

/** Distingue el aviso de una llamada, y su PendingIntent, de los de otras: los extras no cuentan para eso. */
internal fun datosDeLlamada(instanteMs: Long): Uri = Uri.parse("$ESQUEMA://llamada/$instanteMs")

/** Si la persona ha bloqueado [canal]. Uno que aún no se ha creado no lo está. */
internal fun NotificationManager.estaBloqueado(canal: String): Boolean {
    val importancia = getNotificationChannel(canal)?.importance
    return importancia == NotificationManager.IMPORTANCE_NONE
}

/** Lo que comparten todos los avisos. */
internal fun Context.constructorDeAviso(
    canal: String,
    titulo: String,
    texto: String?,
): Notification.Builder {
    val constructor =
        Notification.Builder(this, canal)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setColor(getColor(R.color.acento))
            .setContentTitle(titulo)
            // Lo que se ve en la pantalla de bloqueo lo decide la persona en los ajustes del móvil.
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
    // Con la letra grande el texto no cabe en una línea.
    texto?.let { constructor.setContentText(it).setStyle(Notification.BigTextStyle().bigText(it)) }
    return constructor
}

internal fun Context.accionDeAviso(
    texto: Int,
    intent: PendingIntent,
): Notification.Action {
    val icono = Icon.createWithResource(this, R.drawable.ic_notificacion)
    return Notification.Action.Builder(icono, getString(texto), intent).build()
}

/** Abre la app desde el aviso [datos], que también distingue su PendingIntent de los de otros avisos. */
internal fun Context.abrirApp(
    datos: Uri,
    idLlamada: Long?,
): PendingIntent {
    val intent =
        Intent(this, ActividadPrincipal::class.java)
            .setData(datos)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    idLlamada?.let { intent.putExtra(EXTRA_ID_LLAMADA, it) }
    val banderas = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    return PendingIntent.getActivity(this, 0, intent, banderas)
}
