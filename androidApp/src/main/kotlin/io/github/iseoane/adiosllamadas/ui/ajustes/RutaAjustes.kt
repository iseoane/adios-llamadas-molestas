// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.iseoane.adiosllamadas.AplicacionAdiosLlamadas
import io.github.iseoane.adiosllamadas.ui.bienvenida.PreferenciasBienvenida
import io.github.iseoane.adiosllamadas.ui.bienvenida.recordarPeticionPermisos

/**
 * El modelo que comparten la lista y los apartados. Vive con la lista, [deLaLista]: un cambio a medio
 * guardar no se corta al salir de su apartado.
 */
@Composable
fun modeloDeAjustes(deLaLista: ViewModelStoreOwner): ModeloAjustes {
    val aplicacion = LocalContext.current.applicationContext as AplicacionAdiosLlamadas
    return viewModel(deLaLista) {
        ModeloAjustes(
            repositorio = { aplicacion.dependencias.repositorioAjustes },
            silenciados = { aplicacion.dependencias.repositorioSilenciados },
        )
    }
}

/** Une la lista de apartados con la base, el rol y los permisos. */
@Composable
fun RutaAjustes(
    modelo: ModeloAjustes,
    preferencias: PreferenciasBienvenida,
    alAbrir: (Apartado) -> Unit,
    alVolver: () -> Unit,
) {
    val ajustes by modelo.ajustes.collectAsStateWithLifecycle()
    val silenciados by modelo.numerosSilenciados.collectAsStateWithLifecycle()
    val permisos = recordarPeticionPermisos(preferencias)
    PantallaAjustes(ajustes, silenciados, permisos.estado, AccionesAjustes(permisos.pedir, alAbrir, alVolver))
}

@Composable
fun RutaPublicidad(
    modelo: ModeloAjustes,
    alVolver: () -> Unit,
) {
    val ajustes by modelo.ajustes.collectAsStateWithLifecycle()
    PantallaPublicidad(ajustes, Ajuste.MODO_400 in modelo.sinGuardar, modelo::elegirModo, alVolver)
}

@Composable
fun RutaDesconocidos(
    modelo: ModeloAjustes,
    preferencias: PreferenciasBienvenida,
    alVolver: () -> Unit,
) {
    val ajustes by modelo.ajustes.collectAsStateWithLifecycle()
    PantallaDesconocidos(
        ajustes,
        recordarPeticionPermisos(preferencias).estado,
        Ajuste.AVISAR_DESCONOCIDOS in modelo.sinGuardar,
        modelo::avisarDeDesconocidos,
        alVolver,
    )
}

@Composable
fun RutaSilenciados(
    modelo: ModeloAjustes,
    alVolver: () -> Unit,
) {
    val silenciados by modelo.numerosSilenciados.collectAsStateWithLifecycle()
    PantallaSilenciados(
        EstadoSilenciados(silenciados, modelo.sinDejarDeSilenciar),
        modelo::dejarDeSilenciar,
        alVolver,
    )
}
