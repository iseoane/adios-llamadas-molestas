// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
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
    alVerAvisar: () -> Unit,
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

    // A quien terminó la bienvenida sin que se le preguntara.
    fun tocaOfrecer(): Boolean {
        val sinDecidir = preferencias.terminada && !preferencias.avisarDecidido
        return sinDecidir && aplicacion.dependencias.compartir != null
    }
    var ofrecer by remember { mutableStateOf(tocaOfrecer()) }
    LifecycleResumeEffect(preferencias) {
        ofrecer = tocaOfrecer()
        onPauseOrDispose {}
    }
    val oferta =
        OfertaDeAvisar(
            alVer = alVerAvisar,
            alDejarlo = {
                preferencias.decidirAvisar()
                // Por si Android cerró la app con el sí guardado y sin anotar la decisión.
                aplicacion.dependencias.cambiarCompartir(false)
                ofrecer = false
            },
        )
    val acciones = AccionesHistorial(alAbrir, llegarAlFinal = modelo::cargarMas, ajustes = alAjustes)
    PantallaHistorial(historial, permisos, acciones, oferta.takeIf { ofrecer })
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
