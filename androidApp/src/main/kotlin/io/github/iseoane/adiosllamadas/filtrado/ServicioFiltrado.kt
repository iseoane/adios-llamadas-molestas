// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.filtrado

import android.telecom.Call
import android.telecom.CallScreeningService
import android.util.Log
import io.github.iseoane.adiosllamadas.AplicacionAdiosLlamadas
import io.github.iseoane.adiosllamadas.ETIQUETA_REGISTRO
import io.github.iseoane.adiosllamadas.RespuestaFiltrado
import kotlin.time.TimeSource

/** Recibe de Android cada llamada antes de que suene y le responde lo que decide `shared`. */
class ServicioFiltrado : CallScreeningService() {
    override fun onScreenCall(callDetails: Call.Details) {
        // Lo primero: el plazo para responder incluye lo que tarde en crearse el resto.
        val llegada = TimeSource.Monotonic.markNow()
        val dependencias = (application as AplicacionAdiosLlamadas).dependencias
        if (callDetails.callDirection == Call.Details.DIRECTION_OUTGOING) {
            respondToCall(callDetails, CallResponse.Builder().build())
            // Sus estados no son de la llamada que estuviera pendiente.
            dependencias.seguimientoLlamadas.llegada(null)
            return
        }
        val filtro = dependencias.filtroLlamadas
        val numero = callDetails.handle?.schemeSpecificPart
        filtro.filtrar(numero, callDetails.creationTimeMillis, llegada) { respuesta ->
            respondToCall(callDetails, traducir(respuesta))
            Log.i(ETIQUETA_REGISTRO, "Respuesta $respuesta en ${llegada.elapsedNow().inWholeMilliseconds} ms")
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
