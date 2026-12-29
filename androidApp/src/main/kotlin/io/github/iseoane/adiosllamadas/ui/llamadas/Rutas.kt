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
import io.github.iseoane.adiosllamadas.ui.bienvenida.PreferenciasBienvenida
import io.github.iseoane.adiosllamadas.ui.bienvenida.recordarEstadoPermisos

/** Une el historial con la base y el reloj del móvil. */
@Composable
fun RutaHistorial(
    preferencias: PreferenciasBienvenida,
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
    val permisos by recordarEstadoPermisos(preferencias)
    PantallaHistorial(historial, permisos, alAbrir, alLlegarAlFinal = modelo::cargarMas, alAjustes = alAjustes)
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
                FuentesDetalle(
                    llamadas = { aplicacion.dependencias.repositorioLlamadas },
                    silenciados = { aplicacion.dependencias.repositorioSilenciados },
                    respuestas = { aplicacion.dependencias.repositorioRespuestas },
                    ajustes = { aplicacion.dependencias.repositorioAjustes },
                ),
                calendario = calendarioDelMovil(aplicacion),
                id = id,
                alResponder = aplicacion.dependencias::retirarAvisos,
            )
        }
    val estado by modelo.estado.collectAsStateWithLifecycle()
    PantallaDetalle(
        estado = estado,
        fallos = FallosDetalle(modelo.sinGuardar, modelo.falloRespuesta, modelo.sinGuardarDevolucion),
        acciones =
        AccionesDetalle(
            volver = alVolver,
            cambiarSilencio = modelo::cambiarSilencio,
            responder = { modelo.responder(it) },
            noEraPublicidad = { modelo.noEraPublicidad() },
            anotarDevolucion = { modelo.anotarDevolucion(it) },
        ),
    )
    LaunchedEffect(estado) {
        if (estado == EstadoDetalle.NoExiste) alVolver()
    }
}
