// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.iseoane.adiosllamadas.ui.PantallaInicio
import io.github.iseoane.adiosllamadas.ui.tema.TemaAdiosLlamadas

class ActividadPrincipal : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Solo hay tema claro: los iconos de las barras van oscuros aunque el sistema use el oscuro.
        val barrasClaras = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = barrasClaras, navigationBarStyle = barrasClaras)
        super.onCreate(savedInstanceState)
        setContent {
            TemaAdiosLlamadas {
                PantallaInicio()
            }
        }
    }
}
