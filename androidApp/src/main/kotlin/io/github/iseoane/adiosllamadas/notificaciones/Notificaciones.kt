// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.notificaciones

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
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

// Aparte del número de las preguntas, que se retiran por él.
private const val EXTRA_NUMERO_AVISO = "numero_aviso"

/** Los iconos de un nivel: el de la barra de estado y el de dentro del aviso. */
private class Iconos(
    val pequenio: Int,
    val grande: Int,
)

/** Muestra un aviso por llamada, que abre la app al tocarlo. Todos van en un grupo con resumen. */
class Notificaciones(
    private val contexto: Context,
) : Avisador {
    private val gestor = contexto.getSystemService(NotificationManager::class.java)
    private val resumen = ResumenAvisos(contexto)

    // Aunque la app tenga los avisos activados, cada canal se puede bloquear aparte.
    private val canalesBloqueados: List<String>
        get() = listOf(CANAL, CANAL_SOSPECHOSAS).filter(gestor::estaBloqueado)

    /** Si todos los avisos llegan a verse. */
    val seVen: Boolean
        get() = gestor.areNotificationsEnabled() && canalesBloqueados.isEmpty()

    /** Si se ve el aviso de un número desconocido, que no va por el canal de los sospechosos. */
    val seVeElDeDesconocidos: Boolean
        get() = gestor.areNotificationsEnabled() && !gestor.estaBloqueado(CANAL)

    /** Los ajustes del sistema donde se activa lo que impide ver los avisos. */
    fun ajustes(): Intent {
        // Con los dos canales bloqueados, los ajustes de la app enseñan ambos.
        val unicoBloqueado = canalesBloqueados.singleOrNull()?.takeIf { gestor.areNotificationsEnabled() }
        val intent =
            if (unicoBloqueado == null) {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            } else {
                Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_CHANNEL_ID, unicoBloqueado)
            }
        return intent.putExtra(Settings.EXTRA_APP_PACKAGE, contexto.packageName)
    }

    override fun mostrar(aviso: Aviso) {
        // Falso sin el permiso o con los avisos de la app desactivados.
        if (!gestor.areNotificationsEnabled()) return
        crearCanales()

        val sospecha = SOSPECHAS[aviso.tipo]
        val canal = if (sospecha == null) CANAL else CANAL_SOSPECHOSAS
        // Android descartaría el aviso, pero no el resumen que lo cuenta.
        if (gestor.estaBloqueado(canal)) return
        val (titulo, texto) = textos(aviso.tipo)
        val textoConNumero = contexto.getString(texto, aviso.numero, aviso.motivo.orEmpty())
        val datos = datosDeLlamada(aviso.instanteMs)
        val abrir = contexto.abrirApp(datos, idLlamada = null)
        val constructor =
            contexto.constructorDeAviso(canal, contexto.getString(titulo), textoConNumero)
                .setWhen(aviso.instanteMs)
                .setShowWhen(true)
                .setTimeoutAfter(Plazos.NOTIFICACION_SILENCIADA.inWholeMilliseconds)
                .setGroup(GRUPO_AVISOS)
                .setGroupAlertBehavior(Notification.GROUP_ALERT_CHILDREN)
                // El sistema también lo envía al caducar, y el resumen deja de contarlo.
                .setDeleteIntent(ReceptorAvisos.alRetirar(contexto, datos))
                .addExtras(Bundle().apply { putString(EXTRA_TIPO, aviso.tipo.name) })
                .addExtras(Bundle().apply { putString(EXTRA_NUMERO_AVISO, aviso.numero) })
                .setContentIntent(abrir)
                .addAction(contexto.accionDeAviso(R.string.aviso_ver_llamada, abrir))
        // El icono distingue el nivel, además del título. El pequeño va en la barra de estado, y Android 17 no lo
        // enseña en la cortina: allí se ve el grande.
        sospecha?.let {
            constructor.setSmallIcon(it.pequenio).setLargeIcon(Icon.createWithResource(contexto, it.grande))
        }
        gestor.notify(datos.toString(), ID_AVISO, constructor.build())
        resumen.actualizar(nuevo = datos.toString() to aviso.tipo)
    }

    override fun enlazar(
        aviso: Aviso,
        idLlamada: Long,
    ) {
        // Cambia el extra del PendingIntent que ya tiene el aviso, sin volver a avisar.
        contexto.abrirApp(datosDeLlamada(aviso.instanteMs), idLlamada)
    }

    /** Quita el aviso con el que se ha abierto [intent], si se ha abierto con uno. */
    fun retirar(intent: Intent) {
        intent.data?.toString()?.let(::retirar)
    }

    /** Quita el aviso de la llamada que llegó en [instanteMs], si sigue. */
    fun retirar(instanteMs: Long) = retirar(datosDeLlamada(instanteMs).toString())

    /** Quita los avisos de sospecha del número, formateado como en ellos: el usuario ha dicho que lo conoce. */
    fun retirarSospechasDe(numero: String) {
        val sospechas = SOSPECHAS.keys.map { it.name }
        val etiquetas =
            gestor.activeNotifications
                .filter {
                    val extras = it.notification.extras
                    extras.getString(EXTRA_NUMERO_AVISO) == numero && extras.getString(EXTRA_TIPO) in sospechas
                }.map { it.tag }
        if (etiquetas.isNotEmpty()) retirar(etiquetas)
    }

    private fun retirar(etiqueta: String) = retirar(listOf(etiqueta))

    private fun retirar(etiquetas: List<String>) {
        etiquetas.forEach { gestor.cancel(it, ID_AVISO) }
        resumen.actualizar(retirados = etiquetas)
    }

    // Los canales no suenan ni vibran: una llamada silenciada o colgada no puede molestar por el aviso, y
    // mientras suena una llamada ya se oye el timbre.
    private fun crearCanales() {
        val nombres =
            listOf(CANAL to R.string.canal_llamadas_comerciales, CANAL_SOSPECHOSAS to R.string.canal_sospechosas)
        for ((id, nombre) in nombres) {
            val canal = NotificationChannel(id, contexto.getString(nombre), NotificationManager.IMPORTANCE_HIGH)
            canal.setSound(null, null)
            canal.enableVibration(false)
            gestor.createNotificationChannel(canal)
        }
    }

    private fun textos(tipo: TipoAviso) = when (tipo) {
        TipoAviso.SILENCIADA -> R.string.aviso_silenciada_titulo to R.string.aviso_silenciada_texto

        TipoAviso.COLGADA -> R.string.aviso_colgada_titulo to R.string.aviso_colgada_texto

        TipoAviso.PUBLICIDAD -> R.string.aviso_publicidad_titulo to R.string.aviso_publicidad_texto

        TipoAviso.DESCONOCIDO -> R.string.aviso_desconocido_titulo to R.string.aviso_desconocido_texto

        TipoAviso.SOSPECHOSA -> R.string.aviso_sospechosa_titulo to R.string.aviso_sospechosa_texto

        TipoAviso.MUY_SOSPECHOSA -> R.string.aviso_muy_sospechosa_titulo to R.string.aviso_sospechosa_texto

        TipoAviso.SILENCIADA_POR_TI ->
            R.string.aviso_silenciada_por_ti_titulo to R.string.aviso_silenciada_por_ti_texto

        TipoAviso.SILENCIADA_MARCADA_PUBLICIDAD ->
            R.string.aviso_silenciada_por_ti_titulo to R.string.aviso_marcada_publicidad_texto

        TipoAviso.SILENCIADA_MARCADA_ESTAFA ->
            R.string.aviso_silenciada_por_ti_titulo to R.string.aviso_marcada_estafa_texto
    }

    companion object {
        internal const val CANAL = "llamadas_comerciales"
        internal const val CANAL_SOSPECHOSAS = "numeros_sospechosos"

        private val SOSPECHAS =
            mapOf(
                TipoAviso.SOSPECHOSA to Iconos(R.drawable.ic_sospechosa, R.drawable.aviso_sospechosa),
                TipoAviso.MUY_SOSPECHOSA to
                    Iconos(R.drawable.ic_muy_sospechosa, R.drawable.aviso_muy_sospechosa),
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
