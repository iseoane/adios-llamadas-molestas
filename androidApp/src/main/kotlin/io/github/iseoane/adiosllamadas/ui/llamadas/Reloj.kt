// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import io.github.iseoane.adiosllamadas.historial.Calendario
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

/**
 * El día y la zona horaria del móvil. Vuelve a emitir al pasar la medianoche o al cambiar la hora o la
 * zona, mientras alguien lo mire.
 */
fun calendarioDelMovil(contexto: Context): Flow<Calendario> = callbackFlow {
    fun emitir() {
        val zona = TimeZone.currentSystemDefault()
        trySend(Calendario(Clock.System.now().toLocalDateTime(zona).date, zona))
    }
    val receptor =
        object : BroadcastReceiver() {
            override fun onReceive(
                context: Context,
                intent: Intent,
            ) = emitir()
        }
    // Las tres son difusiones que solo envía el sistema.
    val filtro =
        IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
    contexto.registerReceiver(receptor, filtro)
    emitir()
    awaitClose { contexto.unregisterReceiver(receptor) }
}.distinctUntilChanged()
