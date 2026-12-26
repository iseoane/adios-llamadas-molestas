// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import io.github.iseoane.adiosllamadas.notificaciones.AvisoAbierto
import io.github.iseoane.adiosllamadas.ui.acerca.RutaAcerca
import io.github.iseoane.adiosllamadas.ui.ajustes.RutaAjustes
import io.github.iseoane.adiosllamadas.ui.ayuda.RutaAyuda
import io.github.iseoane.adiosllamadas.ui.bienvenida.PreferenciasBienvenida
import io.github.iseoane.adiosllamadas.ui.bienvenida.RutaBienvenida
import io.github.iseoane.adiosllamadas.ui.bienvenida.tieneRolDeFiltrado
import io.github.iseoane.adiosllamadas.ui.exportar.RutaExportar
import io.github.iseoane.adiosllamadas.ui.llamadas.RutaDetalle
import io.github.iseoane.adiosllamadas.ui.llamadas.RutaHistorial

private const val BIENVENIDA = "bienvenida"
private const val HISTORIAL = "historial"
private const val AJUSTES = "ajustes"
private const val ACERCA = "acerca"
private const val EXPORTAR = "exportar"
private const val AYUDA = "ayuda"

// La ayuda al terminar la bienvenida, con «Ahora no»; la de Ajustes es [AYUDA].
private const val AYUDA_INICIAL = "ayuda_inicial"
private const val ARGUMENTO_ID = "id"
private const val DETALLE = "llamada/{$ARGUMENTO_ID}"

private fun rutaDeDetalle(id: Long) = "llamada/$id"

/** [aviso] es el que acaba de abrir la app; [alAtenderAviso] se llama cuando ya se ha usado. */
@Composable
fun Navegacion(
    preferencias: PreferenciasBienvenida,
    aviso: AvisoAbierto?,
    alAtenderAviso: () -> Unit,
) {
    val navegador = rememberNavController()
    val contexto = LocalContext.current
    val inicio =
        rememberSaveable {
            if (preferencias.terminada && tieneRolDeFiltrado(contexto)) HISTORIAL else BIENVENIDA
        }

    NavHost(navegador, startDestination = inicio) {
        composable(BIENVENIDA) {
            RutaBienvenida(preferencias, alContinuar = { navegador.terminarBienvenida(preferencias) })
        }
        composable(HISTORIAL) {
            RutaHistorial(
                preferencias,
                alAbrir = { navegador.abrir(rutaDeDetalle(it)) },
                alAjustes = { navegador.abrir(AJUSTES) },
            )
        }
        composable(AJUSTES) {
            RutaAjustes(
                preferencias,
                alVolver = { navegador.popBackStack(HISTORIAL, inclusive = false) },
                alVerAcerca = { navegador.abrir(ACERCA) },
                alExportar = { navegador.abrir(EXPORTAR) },
                alVerAyuda = { navegador.abrir(AYUDA) },
            )
        }
        pantallasDeAyuda(navegador, preferencias)
        composable(EXPORTAR) {
            RutaExportar(alVolver = { navegador.popBackStack(AJUSTES, inclusive = false) })
        }
        composable(ACERCA) {
            RutaAcerca(alVolver = { navegador.popBackStack(AJUSTES, inclusive = false) })
        }
        composable(DETALLE, listOf(navArgument(ARGUMENTO_ID) { type = NavType.LongType })) { entrada ->
            val id = checkNotNull(entrada.arguments).getLong(ARGUMENTO_ID)
            // Hasta el historial y no un paso atrás: dos pulsaciones seguidas no vacían la pila.
            RutaDetalle(id, alVolver = { navegador.popBackStack(HISTORIAL, inclusive = false) })
        }
    }

    AyudaSinCerrar(navegador, preferencias, conAviso = aviso != null)

    // Va detrás del NavHost, que es quien crea las pantallas. Sin el rol manda la bienvenida.
    LaunchedEffect(aviso) {
        if (aviso == null) return@LaunchedEffect
        if (navegador.currentDestination?.route != BIENVENIDA && tieneRolDeFiltrado(contexto)) {
            navegador.popBackStack(HISTORIAL, inclusive = false)
            aviso.idLlamada?.let { navegador.navigate(rutaDeDetalle(it)) }
        }
        alAtenderAviso()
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

/** Si la app murió antes de cerrar la ayuda, vuelve a salir. Con un aviso manda la llamada: saldrá otro día. */
@Composable
private fun AyudaSinCerrar(
    navegador: NavHostController,
    preferencias: PreferenciasBienvenida,
    conAviso: Boolean,
) {
    LaunchedEffect(Unit) {
        if (!conAviso && navegador.currentDestination?.route == HISTORIAL) {
            navegador.abrirAyudaPendiente(preferencias)
        }
    }
}

private fun NavGraphBuilder.pantallasDeAyuda(
    navegador: NavHostController,
    preferencias: PreferenciasBienvenida,
) {
    composable(AYUDA) {
        RutaAyuda(enBienvenida = false, alSalir = { navegador.popBackStack(AJUSTES, inclusive = false) })
    }
    composable(AYUDA_INICIAL) {
        val cerrar: () -> Unit = {
            preferencias.cerrarAyuda()
            navegador.popBackStack(HISTORIAL, inclusive = false)
        }
        // «Atrás» también la cierra.
        BackHandler(onBack = cerrar)
        RutaAyuda(enBienvenida = true, alSalir = cerrar)
    }
}

// Dos pulsaciones seguidas no apilan la misma pantalla.
private fun NavHostController.abrir(destino: String) = navigate(destino) { launchSingleTop = true }

private fun NavHostController.abrirAyudaPendiente(preferencias: PreferenciasBienvenida) {
    if (preferencias.ayudaPendiente) abrir(AYUDA_INICIAL)
}

private fun NavHostController.terminarBienvenida(preferencias: PreferenciasBienvenida) {
    sustituirPor(HISTORIAL)
    abrirAyudaPendiente(preferencias)
}

/** Cambia toda la pila por [destino]: «Atrás» no vuelve a lo anterior. */
private fun NavHostController.sustituirPor(destino: String) {
    navigate(destino) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
