// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.notificaciones

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import io.github.iseoane.adiosllamadas.Plazos
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.TipoAviso

internal const val GRUPO_AVISOS = "avisos_llamadas"
internal const val EXTRA_TIPO = "tipo"

private val SILENCIADAS =
    setOf(
        TipoAviso.SILENCIADA,
        TipoAviso.SILENCIADA_POR_TI,
        TipoAviso.SILENCIADA_MARCADA_PUBLICIDAD,
        TipoAviso.SILENCIADA_MARCADA_ESTAFA,
    )

/** La notificación que agrupa los avisos de llamadas. Cuenta las de publicidad silenciadas, si las hay. */
internal class ResumenAvisos(
    private val contexto: Context,
) {
    private val gestor = contexto.getSystemService(NotificationManager::class.java)

    // [nuevo] y [retirados] cuentan aparte porque el sistema puede tardar en reflejarlos. Hay resumen desde el
    // primer aviso: a los que van sin él, Android 17 los junta con la pregunta y esconde sus botones. Y solo se
    // quita sin ningún aviso en el grupo, porque quitarlo antes se llevaría los que quedan.
    fun actualizar(
        nuevo: Pair<String, TipoAviso>? = null,
        retirados: List<String> = emptyList(),
    ) {
        val grupo =
            gestor.activeNotifications
                .filter { it.id == ID_AVISO && it.notification.group == GRUPO_AVISOS }
                .associate { it.tag to it.notification.extras.getString(EXTRA_TIPO)?.let(TipoAviso::valueOf) }
                .toMutableMap()
        nuevo?.let { grupo[it.first] = it.second }
        retirados.forEach(grupo::remove)
        if (grupo.isEmpty()) {
            gestor.cancel(ID_RESUMEN)
        } else {
            gestor.notify(ID_RESUMEN, resumen(grupo.values))
        }
    }

    private fun resumen(tipos: Collection<TipoAviso?>): Notification {
        val dePublicidad = tipos.count { it == TipoAviso.SILENCIADA }
        val titulo =
            when {
                dePublicidad > 0 ->
                    contexto.resources.getQuantityString(R.plurals.resumen_silenciadas, dePublicidad, dePublicidad)

                SILENCIADAS.containsAll(tipos) -> contexto.getString(R.string.resumen_silenciadas_sin_publicidad)

                else -> contexto.getString(R.string.resumen_avisos)
            }
        // Va por un canal que se vea: hay algún aviso, así que los dos no están bloqueados.
        val canal =
            Notificaciones.CANAL.takeUnless(gestor::estaBloqueado) ?: Notificaciones.CANAL_SOSPECHOSAS
        return contexto
            .constructorDeAviso(canal, titulo, texto = null)
            // La sombra no enseña el título de un resumen: su cabecera solo toma este texto.
            .setSubText(titulo)
            .setGroup(GRUPO_AVISOS)
            .setGroupSummary(true)
            .setGroupAlertBehavior(Notification.GROUP_ALERT_CHILDREN)
            .setTimeoutAfter(Plazos.NOTIFICACION_SILENCIADA.inWholeMilliseconds)
            .setContentIntent(contexto.abrirApp(Uri.parse("$ESQUEMA://llamada/resumen"), idLlamada = null))
            .build()
    }
}
