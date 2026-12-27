// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import io.github.iseoane.adiosllamadas.ui.acerca.RutaAcerca
import io.github.iseoane.adiosllamadas.ui.ajustes.Apartado
import io.github.iseoane.adiosllamadas.ui.ajustes.ModeloAjustes
import io.github.iseoane.adiosllamadas.ui.ajustes.PantallaMas
import io.github.iseoane.adiosllamadas.ui.ajustes.PantallaNoTeAvisa
import io.github.iseoane.adiosllamadas.ui.ajustes.RutaAjustes
import io.github.iseoane.adiosllamadas.ui.ajustes.RutaDesconocidos
import io.github.iseoane.adiosllamadas.ui.ajustes.RutaPublicidad
import io.github.iseoane.adiosllamadas.ui.ajustes.RutaSilenciados
import io.github.iseoane.adiosllamadas.ui.ajustes.modeloDeAjustes
import io.github.iseoane.adiosllamadas.ui.ayuda.RutaAyuda
import io.github.iseoane.adiosllamadas.ui.bienvenida.PreferenciasBienvenida
import io.github.iseoane.adiosllamadas.ui.exportar.RutaExportar

internal const val AJUSTES = "ajustes"
private const val ACERCA = "acerca"
private const val EXPORTAR = "exportar"
private const val AYUDA = "ayuda"

private val Apartado.ruta get() = "$AJUSTES/${name.lowercase()}"

/**
 * Ajustes, sus apartados y lo que se abre desde ellos. Cada pantalla vuelve a la que la abrió; [alSalir]
 * es lo que hace «Volver» en la lista.
 */
internal fun NavGraphBuilder.pantallasDeAjustes(
    navegador: NavHostController,
    preferencias: PreferenciasBienvenida,
    alSalir: () -> Unit,
) {
    composable(AJUSTES) { entrada ->
        val duenio = LocalLifecycleOwner.current
        RutaAjustes(
            modeloDeAjustes(entrada),
            preferencias,
            alAbrir = {
                // Dos pulsaciones seguidas solo abren una pantalla.
                if (duenio.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) navegador.abrir(it.ruta)
            },
            alVolver = dropUnlessResumed(block = alSalir),
        )
    }
    apartado(navegador, Apartado.PUBLICIDAD) { modelo, volver -> RutaPublicidad(modelo(), volver) }
    apartado(navegador, Apartado.DESCONOCIDOS) { modelo, volver -> RutaDesconocidos(modelo(), preferencias, volver) }
    apartado(navegador, Apartado.SILENCIADOS) { modelo, volver -> RutaSilenciados(modelo(), volver) }
    apartado(navegador, Apartado.NO_TE_AVISA) { _, volver ->
        PantallaNoTeAvisa(alVerAyuda = dropUnlessResumed { navegador.abrir(AYUDA) }, volver)
    }
    apartado(navegador, Apartado.MAS) { _, volver ->
        PantallaMas(
            alExportar = dropUnlessResumed { navegador.abrir(EXPORTAR) },
            alVerAcerca = dropUnlessResumed { navegador.abrir(ACERCA) },
            volver,
        )
    }
    abiertaDesde(navegador, AYUDA, Apartado.NO_TE_AVISA) { RutaAyuda(enBienvenida = false, alSalir = it) }
    abiertaDesde(navegador, EXPORTAR, Apartado.MAS) { RutaExportar(alVolver = it) }
    abiertaDesde(navegador, ACERCA, Apartado.MAS) { RutaAcerca(alVolver = it) }
}

private fun NavGraphBuilder.apartado(
    navegador: NavHostController,
    apartado: Apartado,
    contenido: @Composable (modelo: @Composable () -> ModeloAjustes, alVolver: () -> Unit) -> Unit,
) {
    composable(apartado.ruta) { entrada: NavBackStackEntry ->
        // Hasta la lista y no un paso atrás: dos pulsaciones seguidas no se saltan pantallas.
        val volver = dropUnlessResumed { navegador.popBackStack(AJUSTES, inclusive = false) }
        contenido({ modeloDeAjustes(remember(entrada) { navegador.getBackStackEntry(AJUSTES) }) }, volver)
    }
}

private fun NavGraphBuilder.abiertaDesde(
    navegador: NavHostController,
    ruta: String,
    origen: Apartado,
    contenido: @Composable (alVolver: () -> Unit) -> Unit,
) {
    composable(ruta) {
        contenido(dropUnlessResumed { navegador.popBackStack(origen.ruta, inclusive = false) })
    }
}
