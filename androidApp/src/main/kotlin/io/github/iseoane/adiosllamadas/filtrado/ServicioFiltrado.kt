// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.filtrado

import android.os.SystemClock
import android.telecom.Call
import android.telecom.CallScreeningService
import android.util.Log
import io.github.iseoane.adiosllamadas.AplicacionAdiosLlamadas
import io.github.iseoane.adiosllamadas.ETIQUETA_REGISTRO
import io.github.iseoane.adiosllamadas.RespuestaFiltrado

/** Recibe de Android cada llamada antes de que suene y le responde lo que decide `shared`. */
class ServicioFiltrado : CallScreeningService() {
    override fun onScreenCall(callDetails: Call.Details) {
        if (callDetails.callDirection == Call.Details.DIRECTION_OUTGOING) {
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }
        val inicio = SystemClock.elapsedRealtime()
        val filtro = (application as AplicacionAdiosLlamadas).dependencias.filtroLlamadas
        filtro.filtrar(callDetails.handle?.schemeSpecificPart, callDetails.creationTimeMillis) { respuesta ->
            respondToCall(callDetails, traducir(respuesta))
            Log.i(ETIQUETA_REGISTRO, "Respuesta $respuesta en ${SystemClock.elapsedRealtime() - inicio} ms")
        }
    }

    private fun traducir(respuesta: RespuestaFiltrado): CallResponse {
        val constructor = CallResponse.Builder()
        when (respuesta) {
            RespuestaFiltrado.PERMITIR -> Unit

            RespuestaFiltrado.SILENCIAR -> constructor.setSilenceCall(true)

            RespuestaFiltrado.COLGAR ->
                constructor
                    .setDisallowCall(true)
                    .setRejectCall(true)
                    .setSkipCallLog(false)
                    .setSkipNotification(false)
        }
        return constructor.build()
    }
}
