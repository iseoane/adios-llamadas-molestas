// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.filtrado

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.TelephonyManager
import android.util.Log
import io.github.iseoane.adiosllamadas.AplicacionAdiosLlamadas
import io.github.iseoane.adiosllamadas.ETIQUETA_REGISTRO
import io.github.iseoane.adiosllamadas.EstadoTelefono
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.seconds

/**
 * Recibe los cambios de estado del teléfono, también con el proceso muerto. Sin `READ_PHONE_STATE`
 * el sistema no los entrega.
 */
class ReceptorEstadoLlamada : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val ahoraMs = System.currentTimeMillis()
        val estado = estado(intent) ?: return
        Log.i(ETIQUETA_REGISTRO, "Estado $estado")
        val aplicacion = context.applicationContext as AplicacionAdiosLlamadas
        val trabajo = aplicacion.dependencias.seguimientoLlamadas.cambio(estado, ahoraMs)
        val pendiente = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            // El sistema da unos 10 s; con la base atascada se suelta la difusión antes.
            withTimeoutOrNull(PLAZO) { trabajo.join() }
            pendiente.finish()
        }
    }

    // El receptor es exportado: un intent explícito puede traer otra acción o cualquier cosa.
    private fun estado(intent: Intent): EstadoTelefono? {
        if (intent.action != TelephonyManager.ACTION_PHONE_STATE_CHANGED) return null
        return when (runCatching { intent.getStringExtra(TelephonyManager.EXTRA_STATE) }.getOrNull()) {
            TelephonyManager.EXTRA_STATE_RINGING -> EstadoTelefono.SONANDO
            TelephonyManager.EXTRA_STATE_OFFHOOK -> EstadoTelefono.DESCOLGADO
            TelephonyManager.EXTRA_STATE_IDLE -> EstadoTelefono.EN_REPOSO
            else -> null
        }
    }

    private companion object {
        val PLAZO = 8.seconds
    }
}
