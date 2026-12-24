// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.iseoane.adiosllamadas.notificaciones.Notificaciones
import io.github.iseoane.adiosllamadas.ui.Navegacion
import io.github.iseoane.adiosllamadas.ui.tema.TemaAdiosLlamadas

class ActividadPrincipal : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Solo hay tema claro: los iconos de las barras van oscuros aunque el sistema use el oscuro.
        val barrasClaras = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = barrasClaras, navigationBarStyle = barrasClaras)
        super.onCreate(savedInstanceState)
        // Al recrearse la actividad llega el mismo intent, que ya está atendido.
        if (savedInstanceState == null) atenderAviso(intent)
        val preferencias = (application as AplicacionAdiosLlamadas).dependencias.preferenciasBienvenida
        setContent {
            TemaAdiosLlamadas {
                Navegacion(preferencias)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        atenderAviso(intent)
    }

    private fun atenderAviso(intent: Intent) {
        // Tocar la acción de un aviso no lo retira, así que se retira aquí.
        Notificaciones(this).retirar(intent)
        Notificaciones.idLlamada(intent)?.let { Log.i(ETIQUETA_REGISTRO, "Abierta desde el aviso de la llamada $it") }
    }
}
