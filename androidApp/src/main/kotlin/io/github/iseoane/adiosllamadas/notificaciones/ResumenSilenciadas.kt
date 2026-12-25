// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.notificaciones

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import io.github.iseoane.adiosllamadas.Plazos
import io.github.iseoane.adiosllamadas.R

internal const val GRUPO_SILENCIADAS = "llamadas_silenciadas"
internal const val EXTRA_PUBLICIDAD = "publicidad"

/**
 * La notificación que agrupa los avisos de llamadas silenciadas. Cuenta las de publicidad, que cada aviso
 * señala con [EXTRA_PUBLICIDAD].
 */
internal class ResumenSilenciadas(
    private val contexto: Context,
) {
    private val gestor = contexto.getSystemService(NotificationManager::class.java)

    // [nueva] y [retirada] cuentan aparte porque el sistema puede tardar en reflejarlas. Hay resumen desde el
    // primer aviso: un grupo sin él, Android 17 lo junta con la pregunta y esconde sus botones. Y solo se quita
    // sin ningún aviso en el grupo, porque quitarlo antes se llevaría los que quedan.
    fun actualizar(
        nueva: Pair<String, Boolean>? = null,
        retirada: String? = null,
    ) {
        val activos = gestor.activeNotifications
        val grupo =
            activos
                .filter { it.id == ID_AVISO && it.notification.group == GRUPO_SILENCIADAS }
                .associate { it.tag to it.notification.extras.getBoolean(EXTRA_PUBLICIDAD) }
                .toMutableMap()
        nueva?.let { grupo[it.first] = it.second }
        retirada?.let { grupo.remove(it) }
        if (grupo.isEmpty()) {
            gestor.cancel(ID_RESUMEN)
        } else {
            gestor.notify(ID_RESUMEN, resumen(grupo.values.count { it }))
        }
    }

    private fun resumen(dePublicidad: Int): Notification {
        val titulo =
            if (dePublicidad == 0) {
                contexto.getString(R.string.resumen_silenciadas_sin_publicidad)
            } else {
                contexto.resources.getQuantityString(R.plurals.resumen_silenciadas, dePublicidad, dePublicidad)
            }
        return contexto
            .constructorDeAviso(Notificaciones.CANAL, titulo, texto = null)
            // La sombra no enseña el título de un resumen: su cabecera solo toma este texto.
            .setSubText(titulo)
            .setGroup(GRUPO_SILENCIADAS)
            .setGroupSummary(true)
            .setGroupAlertBehavior(Notification.GROUP_ALERT_CHILDREN)
            .setTimeoutAfter(Plazos.NOTIFICACION_SILENCIADA.inWholeMilliseconds)
            .setContentIntent(contexto.abrirApp(Uri.parse("$ESQUEMA://llamada/resumen"), idLlamada = null))
            .build()
    }
}
