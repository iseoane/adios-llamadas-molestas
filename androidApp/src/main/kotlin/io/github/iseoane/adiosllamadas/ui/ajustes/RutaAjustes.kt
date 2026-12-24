// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.iseoane.adiosllamadas.AplicacionAdiosLlamadas
import io.github.iseoane.adiosllamadas.ui.bienvenida.PreferenciasBienvenida
import io.github.iseoane.adiosllamadas.ui.bienvenida.recordarPeticionPermisos

/** Une los ajustes con la base, el rol y los permisos. */
@Composable
fun RutaAjustes(
    preferencias: PreferenciasBienvenida,
    alVolver: () -> Unit,
    alVerAcerca: () -> Unit,
) {
    val aplicacion = LocalContext.current.applicationContext as AplicacionAdiosLlamadas
    val modelo = viewModel { ModeloAjustes { aplicacion.dependencias.repositorioAjustes } }
    val ajustes by modelo.ajustes.collectAsStateWithLifecycle()
    val permisos = recordarPeticionPermisos(preferencias)
    PantallaAjustes(
        ajustes = ajustes,
        sinGuardar = modelo.sinGuardar,
        permisos = permisos.estado,
        acciones =
        AccionesAjustes(
            elegirModo = modelo::elegirModo,
            avisarDeDesconocidos = modelo::avisarDeDesconocidos,
            pedirPermiso = permisos.pedir,
            volver = alVolver,
            verAcerca = alVerAcerca,
        ),
    )
}
