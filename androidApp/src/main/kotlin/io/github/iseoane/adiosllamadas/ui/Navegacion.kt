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
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.notificaciones.AvisoAbierto
import io.github.iseoane.adiosllamadas.ui.avisar.MarcoAvisar
import io.github.iseoane.adiosllamadas.ui.avisar.RutaAvisar
import io.github.iseoane.adiosllamadas.ui.ayuda.RutaAyuda
import io.github.iseoane.adiosllamadas.ui.bienvenida.PreferenciasBienvenida
import io.github.iseoane.adiosllamadas.ui.bienvenida.RutaBienvenida
import io.github.iseoane.adiosllamadas.ui.bienvenida.tieneRolDeFiltrado
import io.github.iseoane.adiosllamadas.ui.llamadas.RutaDetalle
import io.github.iseoane.adiosllamadas.ui.llamadas.RutaHistorial

private const val BIENVENIDA = "bienvenida"
private const val HISTORIAL = "historial"
private const val AVISAR = "avisar"

// La ayuda al terminar la bienvenida, con «Ahora no»; la de Ajustes es otra pantalla.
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
                alVerAvisar = { navegador.abrir(AVISAR) },
            )
        }
        composable(AVISAR) {
            val volver: () -> Unit = { navegador.popBackStack(HISTORIAL, inclusive = false) }
            RutaAvisar(preferencias, MarcoAvisar(R.string.volver, alTerminar = volver, alAtras = volver))
        }
        pantallasDeAjustes(
            navegador,
            preferencias,
            alSalir = { navegador.popBackStack(HISTORIAL, inclusive = false) },
        )
        ayudaInicial(navegador, preferencias)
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

private fun NavGraphBuilder.ayudaInicial(
    navegador: NavHostController,
    preferencias: PreferenciasBienvenida,
) {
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
internal fun NavHostController.abrir(destino: String) = navigate(destino) { launchSingleTop = true }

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
