// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.notificaciones

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import io.github.iseoane.adiosllamadas.AplicacionAdiosLlamadas
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.esperar

/**
 * Atiende lo que se hace en un aviso sin abrir la app, también con el proceso muerto. No está exportado:
 * solo le llegan los [PendingIntent] que crea la app.
 */
class ReceptorAvisos : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        when (intent.action) {
            ACCION_RETIRADO -> intent.data?.let { ResumenAvisos(context).actualizar(retirados = listOf(it.toString())) }

            ACCION_RESPONDER -> {
                val idLlamada = intent.getLongExtra(EXTRA_ID_LLAMADA, 0)
                val respuesta = Respuesta.valueOf(checkNotNull(intent.getStringExtra(EXTRA_RESPUESTA)))
                val dependencias = (context.applicationContext as AplicacionAdiosLlamadas).dependencias
                esperar(dependencias.responderDesdeAviso(idLlamada, respuesta))
            }
        }
    }

    companion object {
        private const val ACCION_RESPONDER = "io.github.iseoane.adiosllamadas.RESPONDER"
        private const val ACCION_RETIRADO = "io.github.iseoane.adiosllamadas.AVISO_RETIRADO"
        private const val EXTRA_RESPUESTA = "respuesta"

        /** [datos] distingue la pregunta; con la respuesta, cada uno de sus botones. */
        fun alResponder(
            contexto: Context,
            datos: Uri,
            idLlamada: Long,
            respuesta: Respuesta,
        ): PendingIntent {
            val intent =
                intent(contexto, ACCION_RESPONDER, Uri.withAppendedPath(datos, respuesta.name))
                    .putExtra(EXTRA_ID_LLAMADA, idLlamada)
                    .putExtra(EXTRA_RESPUESTA, respuesta.name)
                    // Sin esto, la difusión puede esperar en cola detrás de otras.
                    .addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            return pendiente(contexto, intent)
        }

        fun alRetirar(
            contexto: Context,
            datos: Uri,
        ): PendingIntent = pendiente(contexto, intent(contexto, ACCION_RETIRADO, datos))

        private fun intent(
            contexto: Context,
            accion: String,
            datos: Uri,
        ) = Intent(contexto, ReceptorAvisos::class.java).setAction(accion).setData(datos)

        private fun pendiente(
            contexto: Context,
            intent: Intent,
        ): PendingIntent {
            val banderas = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            return PendingIntent.getBroadcast(contexto, 0, intent, banderas)
        }
    }
}
