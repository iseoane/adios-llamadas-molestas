// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.notificaciones

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.net.Uri
import android.provider.Settings
import io.github.iseoane.adiosllamadas.ActividadPrincipal
import io.github.iseoane.adiosllamadas.Avisador
import io.github.iseoane.adiosllamadas.Aviso
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.TipoAviso

/** La app se ha abierto desde un aviso. [idLlamada] es nulo si el aviso no lo traía. */
data class AvisoAbierto(
    val idLlamada: Long?,
)

/** Muestra un aviso por llamada. Tocarlo abre la app con el identificador de la llamada. */
class Notificaciones(
    private val contexto: Context,
) : Avisador {
    private val gestor = contexto.getSystemService(NotificationManager::class.java)

    // Aunque la app tenga los avisos activados, el canal se puede bloquear aparte.
    private val canalBloqueado: Boolean
        get() = gestor.getNotificationChannel(CANAL)?.importance == NotificationManager.IMPORTANCE_NONE

    /** Si los avisos llegan a verse. */
    val seVen: Boolean
        get() = gestor.areNotificationsEnabled() && !canalBloqueado

    /** Los ajustes del sistema donde se activa lo que impide ver los avisos. */
    fun ajustes(): Intent {
        val soloElCanal = gestor.areNotificationsEnabled() && canalBloqueado
        val intent =
            if (soloElCanal) {
                Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_CHANNEL_ID, CANAL)
            } else {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            }
        return intent.putExtra(Settings.EXTRA_APP_PACKAGE, contexto.packageName)
    }

    override fun mostrar(aviso: Aviso) {
        // Falso sin el permiso o con los avisos de la app desactivados.
        if (!gestor.areNotificationsEnabled()) return
        crearCanal()

        val (titulo, texto) = textos(aviso.tipo)
        val textoConNumero = contexto.getString(texto, aviso.numero)
        val datos = datos(aviso.instanteMs)
        val abrir = abrir(datos, idLlamada = null)
        val icono = Icon.createWithResource(contexto, R.drawable.ic_notificacion)
        val verLlamada =
            Notification.Action.Builder(icono, contexto.getString(R.string.aviso_ver_llamada), abrir).build()
        val notificacion =
            Notification.Builder(contexto, CANAL)
                .setSmallIcon(R.drawable.ic_notificacion)
                .setColor(contexto.getColor(R.color.acento))
                .setContentTitle(contexto.getString(titulo))
                .setContentText(textoConNumero)
                // Con la letra grande el texto no cabe en una línea.
                .setStyle(Notification.BigTextStyle().bigText(textoConNumero))
                .setWhen(aviso.instanteMs)
                .setShowWhen(true)
                // Lo que se ve en la pantalla de bloqueo lo decide la persona en los ajustes del móvil.
                .setVisibility(Notification.VISIBILITY_PRIVATE)
                .setContentIntent(abrir)
                .addAction(verLlamada)
                .setAutoCancel(true)
                .build()
        gestor.notify(datos.toString(), ID_AVISO, notificacion)
    }

    override fun enlazar(
        aviso: Aviso,
        idLlamada: Long,
    ) {
        // Cambia el extra del PendingIntent que ya tiene el aviso, sin volver a avisar.
        abrir(datos(aviso.instanteMs), idLlamada)
    }

    /** Quita el aviso con el que se ha abierto [intent], si se ha abierto con uno. */
    fun retirar(intent: Intent) {
        intent.data?.let { gestor.cancel(it.toString(), ID_AVISO) }
    }

    // El canal no suena ni vibra: una llamada silenciada o colgada no puede molestar por el aviso, y
    // mientras suena una llamada ya se oye el timbre.
    private fun crearCanal() {
        val nombre = contexto.getString(R.string.canal_llamadas_comerciales)
        val canal = NotificationChannel(CANAL, nombre, NotificationManager.IMPORTANCE_HIGH)
        canal.setSound(null, null)
        canal.enableVibration(false)
        gestor.createNotificationChannel(canal)
    }

    // Distingue el aviso, y su PendingIntent, de los de otras llamadas: los extras no cuentan para eso.
    private fun datos(instanteMs: Long) = Uri.parse("$ESQUEMA://llamada/$instanteMs")

    private fun abrir(
        datos: Uri,
        idLlamada: Long?,
    ): PendingIntent {
        val intent =
            Intent(contexto, ActividadPrincipal::class.java)
                .setData(datos)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        idLlamada?.let { intent.putExtra(EXTRA_ID_LLAMADA, it) }
        val banderas = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        return PendingIntent.getActivity(contexto, 0, intent, banderas)
    }

    private fun textos(tipo: TipoAviso) = when (tipo) {
        TipoAviso.SILENCIADA -> R.string.aviso_silenciada_titulo to R.string.aviso_silenciada_texto

        TipoAviso.COLGADA -> R.string.aviso_colgada_titulo to R.string.aviso_colgada_texto

        TipoAviso.PUBLICIDAD -> R.string.aviso_publicidad_titulo to R.string.aviso_publicidad_texto

        TipoAviso.DESCONOCIDO -> R.string.aviso_desconocido_titulo to R.string.aviso_desconocido_texto

        TipoAviso.SILENCIADA_POR_TI ->
            R.string.aviso_silenciada_por_ti_titulo to R.string.aviso_silenciada_por_ti_texto

        TipoAviso.SILENCIADA_MARCADA_PUBLICIDAD ->
            R.string.aviso_silenciada_por_ti_titulo to R.string.aviso_marcada_publicidad_texto

        TipoAviso.SILENCIADA_MARCADA_ESTAFA ->
            R.string.aviso_silenciada_por_ti_titulo to R.string.aviso_marcada_estafa_texto
    }

    companion object {
        private const val CANAL = "llamadas_comerciales"
        private const val ESQUEMA = "adiosllamadas"

        // Cada aviso se distingue por su etiqueta.
        private const val ID_AVISO = 1
        private const val EXTRA_ID_LLAMADA = "id_llamada"

        /**
         * El aviso con el que se ha abierto [intent], o nulo si no se ha abierto con ninguno. La
         * actividad está exportada, así que los extras pueden venir de otra app y no ser lo esperado.
         */
        fun avisoAbierto(intent: Intent): AvisoAbierto? {
            val deUnAviso = intent.data?.scheme == ESQUEMA
            // Leer un extra de una clase que la app no conoce lanza una excepción en Android 10 a 12.
            val id = runCatching { intent.getLongExtra(EXTRA_ID_LLAMADA, 0) }.getOrDefault(0)
            if (!deUnAviso && id <= 0) return null
            return AvisoAbierto(id.takeIf { it > 0 })
        }
    }
}
