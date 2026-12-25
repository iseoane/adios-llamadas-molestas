// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.iseoane.adiosllamadas.AplicacionAdiosLlamadas

/** Une el historial con la base y el reloj del móvil. */
@Composable
fun RutaHistorial(
    alAbrir: (Long) -> Unit,
    alAjustes: () -> Unit,
) {
    val aplicacion = LocalContext.current.applicationContext as AplicacionAdiosLlamadas
    val modelo =
        viewModel {
            ModeloHistorial(
                repositorio = { aplicacion.dependencias.repositorioLlamadas },
                calendario = calendarioDelMovil(aplicacion),
                guardado = createSavedStateHandle(),
            )
        }
    val historial by modelo.historial.collectAsStateWithLifecycle()
    PantallaHistorial(historial, alAbrir, alLlegarAlFinal = modelo::cargarMas, alAjustes = alAjustes)
}

/** Une el detalle de la llamada [id] con la base. [alVolver] se llama también si la llamada no existe. */
@Composable
fun RutaDetalle(
    id: Long,
    alVolver: () -> Unit,
) {
    val aplicacion = LocalContext.current.applicationContext as AplicacionAdiosLlamadas
    val modelo =
        viewModel {
            ModeloDetalle(
                repositorio = { aplicacion.dependencias.repositorioLlamadas },
                silenciados = { aplicacion.dependencias.repositorioSilenciados },
                calendario = calendarioDelMovil(aplicacion),
                id = id,
            )
        }
    val estado by modelo.estado.collectAsStateWithLifecycle()
    PantallaDetalle(estado, modelo.sinGuardar, alVolver, modelo::cambiarSilencio)
    LaunchedEffect(estado) {
        if (estado == EstadoDetalle.NoExiste) alVolver()
    }
}
