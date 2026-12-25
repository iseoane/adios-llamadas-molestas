// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.notificaciones

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import io.github.iseoane.adiosllamadas.Avisador
import io.github.iseoane.adiosllamadas.Aviso
import io.github.iseoane.adiosllamadas.Plazos
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.TipoAviso

/** La app se ha abierto desde un aviso. [idLlamada] es nulo si el aviso no lo traía. */
data class AvisoAbierto(
    val idLlamada: Long?,
)

/** Muestra un aviso por llamada, que abre la app al tocarlo. Los de llamadas silenciadas se agrupan. */
class Notificaciones(
    private val contexto: Context,
) : Avisador {
    private val gestor = contexto.getSystemService(NotificationManager::class.java)
    private val resumen = ResumenSilenciadas(contexto)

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
        val abrir = contexto.abrirApp(datos, idLlamada = null)
        val constructor =
            contexto.constructorDeAviso(CANAL, contexto.getString(titulo), textoConNumero)
                .setWhen(aviso.instanteMs)
                .setShowWhen(true)
                .setContentIntent(abrir)
                .addAction(contexto.accionDeAviso(R.string.aviso_ver_llamada, abrir))
        val silenciada = aviso.tipo in SILENCIADAS
        val dePublicidad = aviso.tipo == TipoAviso.SILENCIADA
        if (silenciada) {
            constructor
                .setTimeoutAfter(Plazos.NOTIFICACION_SILENCIADA.inWholeMilliseconds)
                .setGroup(GRUPO_SILENCIADAS)
                .setGroupAlertBehavior(Notification.GROUP_ALERT_CHILDREN)
                // El sistema también lo envía al caducar, y el resumen deja de contarlo.
                .setDeleteIntent(ReceptorAvisos.alRetirar(contexto, datos))
                .addExtras(Bundle().apply { putBoolean(EXTRA_PUBLICIDAD, dePublicidad) })
        }
        gestor.notify(datos.toString(), ID_AVISO, constructor.build())
        if (silenciada) resumen.actualizar(nueva = datos.toString() to dePublicidad)
    }

    override fun enlazar(
        aviso: Aviso,
        idLlamada: Long,
    ) {
        // Cambia el extra del PendingIntent que ya tiene el aviso, sin volver a avisar.
        contexto.abrirApp(datos(aviso.instanteMs), idLlamada)
    }

    /** Quita el aviso con el que se ha abierto [intent], si se ha abierto con uno. */
    fun retirar(intent: Intent) {
        val etiqueta = intent.data?.toString() ?: return
        gestor.cancel(etiqueta, ID_AVISO)
        resumen.actualizar(retirada = etiqueta)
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
        internal const val CANAL = "llamadas_comerciales"

        private val SILENCIADAS =
            setOf(
                TipoAviso.SILENCIADA,
                TipoAviso.SILENCIADA_POR_TI,
                TipoAviso.SILENCIADA_MARCADA_PUBLICIDAD,
                TipoAviso.SILENCIADA_MARCADA_ESTAFA,
            )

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
