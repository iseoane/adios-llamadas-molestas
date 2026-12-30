// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.iseoane.adiosllamadas.notificaciones.AvisoAbierto
import io.github.iseoane.adiosllamadas.notificaciones.Notificaciones
import io.github.iseoane.adiosllamadas.ui.Navegacion
import io.github.iseoane.adiosllamadas.ui.tema.TemaAdiosLlamadas

class ActividadPrincipal : ComponentActivity() {
    // El aviso que la navegación aún no ha atendido.
    private var aviso by mutableStateOf<AvisoAbierto?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        // Los iconos de las barras contrastan con el fondo del tema, sin el velo que pondría el estilo automático.
        val modoNoche = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        val barras =
            if (modoNoche == Configuration.UI_MODE_NIGHT_YES) {
                SystemBarStyle.dark(Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            }
        enableEdgeToEdge(statusBarStyle = barras, navigationBarStyle = barras)
        // Al recrearse la actividad, o al recuperarla de las recientes, llega un intent ya atendido.
        val deRecientes = intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0
        if (savedInstanceState == null && !deRecientes) atenderAviso(intent)
        // La navegación y los modelos leen los extras del intent, que aquí puede mandar cualquier app.
        intent = Intent(this, ActividadPrincipal::class.java)
        super.onCreate(savedInstanceState)
        val dependencias = (application as AplicacionAdiosLlamadas).dependencias
        dependencias.prepararCopias()
        dependencias.limpiarExportaciones()
        dependencias.prepararEnvios()
        setContent {
            TemaAdiosLlamadas {
                Navegacion(dependencias.preferenciasBienvenida, aviso, alAtenderAviso = { aviso = null })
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
        aviso = Notificaciones.avisoAbierto(intent)
        aviso?.idLlamada?.let { Log.i(ETIQUETA_REGISTRO, "Abierta desde el aviso de la llamada $it") }
    }
}
