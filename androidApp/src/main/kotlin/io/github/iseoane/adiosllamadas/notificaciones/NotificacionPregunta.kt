// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.notificaciones

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.service.notification.StatusBarNotification
import io.github.iseoane.adiosllamadas.AvisoPregunta
import io.github.iseoane.adiosllamadas.Plazos
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoRespuesta

private const val CANAL_PREGUNTAS = "preguntas_llamadas"
private const val EXTRA_NUMERO = "numero"

/** La notificación «¿Quién te ha llamado?», que se responde sin abrir la app. */
class NotificacionPregunta(
    private val contexto: Context,
) {
    private val gestor = contexto.getSystemService(NotificationManager::class.java)

    /** Pregunta quién llamó, con las dos respuestas que no necesitan explicación. */
    fun preguntar(pregunta: AvisoPregunta) {
        if (!gestor.areNotificationsEnabled()) return
        crearCanalPreguntas()

        val datos = datosDePregunta(pregunta.idLlamada)
        val abrir = contexto.abrirApp(datos, pregunta.idLlamada)
        val minutos = pregunta.conversacion.minutos?.toInt()
        val segundos = pregunta.conversacion.segundos.toInt()
        val hablado =
            if (minutos == null) {
                contexto.resources.getQuantityString(R.plurals.pregunta_segundos, segundos, segundos)
            } else {
                contexto.getString(R.string.pregunta_minutos, minutos)
            }
        val texto = contexto.getString(R.string.pregunta_texto, pregunta.numero, hablado)
        val notificacion =
            contexto.constructorDeAviso(CANAL_PREGUNTAS, contexto.getString(R.string.pregunta_titulo), texto)
                .setTimeoutAfter(Plazos.NOTIFICACION_PREGUNTA.inWholeMilliseconds)
                .setContentIntent(abrir)
                .addExtras(Bundle().apply { putString(EXTRA_NUMERO, pregunta.numero) })
        botones(pregunta.idLlamada, abrir).forEach(notificacion::addAction)
        // Android 17 junta dos preguntas y esconde sus botones; con una por número basta.
        retirarDe(pregunta.numero)
        gestor.notify(datos.toString(), ID_AVISO, notificacion.build())
    }

    private fun botones(
        idLlamada: Long,
        abrir: PendingIntent,
    ): List<Notification.Action> {
        val respuestas = {
            listOf(
                responderCon(R.string.respuesta_publicidad, idLlamada, Respuesta.PUBLICIDAD),
                responderCon(R.string.pregunta_conocido, idLlamada, Respuesta.CONOCIDO),
            )
        }
        val pantalla = contexto.resources.configuration
        return when (botonesPregunta(pantalla.fontScale, pantalla.smallestScreenWidthDp)) {
            BotonesPregunta.TODOS -> respuestas() + contexto.accionDeAviso(R.string.pregunta_otro, abrir)
            BotonesPregunta.RESPUESTAS -> respuestas()
            BotonesPregunta.RESPONDER -> listOf(contexto.accionDeAviso(R.string.pregunta_responder, abrir))
        }
    }

    /**
     * Sustituye la pregunta sobre la llamada [idLlamada] por lo que ha pasado al responderla. [resultado]
     * es nulo si no se ha podido guardar.
     */
    fun respondida(
        idLlamada: Long,
        resultado: ResultadoRespuesta?,
    ) {
        if (!gestor.areNotificationsEnabled()) return
        crearCanalPreguntas()

        val datos = datosDePregunta(idLlamada)
        val notificacion =
            if (resultado is ResultadoRespuesta.Guardada) {
                val gracias =
                    if (resultado.silenciado) R.string.pregunta_gracias_silenciado else R.string.gracias
                contexto.constructorDeAviso(CANAL_PREGUNTAS, contexto.getString(gracias), texto = null)
                    .setTimeoutAfter(Plazos.NOTIFICACION_GRACIAS.inWholeMilliseconds)
            } else {
                val fallo =
                    if (resultado == null) R.string.fallo_al_guardar else R.string.respuesta_fuera_de_plazo
                val titulo = contexto.getString(R.string.pregunta_titulo)
                contexto.constructorDeAviso(CANAL_PREGUNTAS, titulo, contexto.getString(fallo))
                    .setTimeoutAfter(Plazos.NOTIFICACION_PREGUNTA.inWholeMilliseconds)
            }
        notificacion.setContentIntent(contexto.abrirApp(datos, idLlamada))
        val etiqueta = datos.toString()
        val numero = pendientes().find { it.tag == etiqueta }?.numero
        gestor.notify(etiqueta, ID_AVISO, notificacion.build())
        if (resultado is ResultadoRespuesta.Guardada) numero?.let { retirarDe(it, salvo = etiqueta) }
    }

    /**
     * Quita las preguntas sobre [numero], formateado como en la pregunta, porque ya se ha respondido o hay una más
     * reciente. Queda la de la etiqueta [salvo].
     */
    fun retirarDe(
        numero: String,
        salvo: String? = null,
    ) = pendientes().filter { it.numero == numero && it.tag != salvo }.forEach { gestor.cancel(it.tag, ID_AVISO) }

    private fun pendientes() = gestor.activeNotifications.filter { it.numero != null }

    // Solo lo llevan las preguntas sin responder.
    private val StatusBarNotification.numero: String?
        get() = notification.extras.getString(EXTRA_NUMERO)

    private fun responderCon(
        texto: Int,
        idLlamada: Long,
        respuesta: Respuesta,
    ) = contexto.accionDeAviso(
        texto,
        ReceptorAvisos.alResponder(contexto, datosDePregunta(idLlamada), idLlamada, respuesta),
    )

    private fun datosDePregunta(idLlamada: Long) = Uri.parse("$ESQUEMA://pregunta/$idLlamada")

    // Sin sonido ni vibración: se pregunta justo al colgar, con el móvil en la mano.
    private fun crearCanalPreguntas() {
        val nombre = contexto.getString(R.string.canal_preguntas)
        val canal = NotificationChannel(CANAL_PREGUNTAS, nombre, NotificationManager.IMPORTANCE_DEFAULT)
        canal.setSound(null, null)
        canal.enableVibration(false)
        gestor.createNotificationChannel(canal)
    }
}
