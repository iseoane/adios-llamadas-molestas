// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.github.iseoane.adiosllamadas.ui.bienvenida.PreferenciasBienvenida
import io.github.iseoane.adiosllamadas.ui.bienvenida.RutaBienvenida
import io.github.iseoane.adiosllamadas.ui.bienvenida.tieneRolDeFiltrado

private const val BIENVENIDA = "bienvenida"
private const val HISTORIAL = "historial"

@Composable
fun Navegacion(preferencias: PreferenciasBienvenida) {
    val navegador = rememberNavController()
    val contexto = LocalContext.current
    val inicio =
        rememberSaveable {
            if (preferencias.terminada && tieneRolDeFiltrado(contexto)) HISTORIAL else BIENVENIDA
        }

    NavHost(navegador, startDestination = inicio) {
        composable(BIENVENIDA) {
            RutaBienvenida(preferencias, alContinuar = { navegador.sustituirPor(HISTORIAL) })
        }
        composable(HISTORIAL) { PantallaHistorialProvisional() }
    }

    // Sin el rol la app no ve las llamadas: se vuelve a la bienvenida desde cualquier pantalla.
    LifecycleResumeEffect(navegador) {
        val actual = navegador.currentDestination?.route
        if (actual != null && actual != BIENVENIDA && !tieneRolDeFiltrado(contexto)) {
            navegador.sustituirPor(BIENVENIDA)
        }
        onPauseOrDispose {}
    }
}

/** Cambia toda la pila por [destino]: «Atrás» no vuelve a lo anterior. */
private fun NavHostController.sustituirPor(destino: String) {
    navigate(destino) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
