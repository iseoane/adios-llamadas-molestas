// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.iseoane.adiosllamadas.AplicacionAdiosLlamadas
import io.github.iseoane.adiosllamadas.ui.bienvenida.PreferenciasBienvenida
import io.github.iseoane.adiosllamadas.ui.bienvenida.recordarPeticionPermisos
import io.github.iseoane.adiosllamadas.ui.componentes.conPausa
import io.github.iseoane.adiosllamadas.ui.llamadas.Lectura
import kotlinx.coroutines.flow.emptyFlow

/**
 * El modelo que comparten la lista y los apartados. Vive con la lista, [deLaLista]: un cambio a medio
 * guardar no se corta al salir de su apartado.
 */
@Composable
fun modeloDeAjustes(deLaLista: ViewModelStoreOwner): ModeloAjustes {
    val aplicacion = LocalContext.current.applicationContext as AplicacionAdiosLlamadas
    return viewModel(deLaLista) {
        val compartir = aplicacion.dependencias.compartir
        ModeloAjustes(
            repositorio = { aplicacion.dependencias.repositorioAjustes },
            silenciados = { aplicacion.dependencias.repositorioSilenciados },
            compartido = { compartir?.estado ?: emptyFlow() },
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
    val compartido by modelo.compartido.collectAsStateWithLifecycle()
    val permisos = recordarPeticionPermisos(preferencias)
    val aplicacion = LocalContext.current.applicationContext as AplicacionAdiosLlamadas
    PantallaAjustes(
        ajustes,
        silenciados,
        permisos.estado,
        AccionesAjustes(permisos.pedir, alAbrir, alVolver),
        aplicacion.dependencias.compartir?.let { AvisarAOtros(compartido) },
    )
}

/** Une el interruptor con lo que se comparte. [alPedirCodigo] abre la pantalla del código. */
@Suppress("LongParameterList") // Una por cada salida de la pantalla.
@Composable
fun RutaAvisarAOtros(
    modelo: ModeloAjustes,
    preferencias: PreferenciasBienvenida,
    alPedirCodigo: () -> Unit,
    alVerQueSeComparte: () -> Unit,
    alBorrar: () -> Unit,
    alVolver: () -> Unit,
) {
    val dependencias = (LocalContext.current.applicationContext as AplicacionAdiosLlamadas).dependencias
    val compartir = checkNotNull(dependencias.compartir)
    val compartido by modelo.compartido.collectAsStateWithLifecycle()
    LaunchedEffect(compartir) { compartir.mirar() }
    AlSalir { compartir.dejarDeMirar() }
    val falta = (compartido as? Lectura.Hecha)?.valor?.faltaCodigo == true
    // Solo con la pantalla a la vista: si no, se abre al volver a ella.
    LifecycleResumeEffect(falta) {
        if (falta) {
            compartir.codigoPedido()
            alPedirCodigo()
        }
        onPauseOrDispose {}
    }
    PantallaAvisarAOtros(
        compartido,
        yaAbierta { quiere ->
            preferencias.decidirAvisar()
            dependencias.cambiarCompartir(quiere)
        },
        alVerQueSeComparte,
        alBorrar,
        alVolver,
    )
}

@Composable
fun RutaBorrarCompartido(alVolver: () -> Unit) {
    val dependencias = (LocalContext.current.applicationContext as AplicacionAdiosLlamadas).dependencias
    ConfirmacionDeBorrado({ dependencias.borrarLoCompartido() }, alVolver)
}

/**
 * «Sí, borrar» solo cuenta un segundo después de abrir la pantalla y sin irse de ella: ocupa el sitio de la
 * línea que la abre, y la segunda de dos pulsaciones seguidas cae en él. Que esté abierta no basta: sin
 * animaciones lo está al momento.
 */
@Composable
internal fun ConfirmacionDeBorrado(
    borrar: () -> Unit,
    alVolver: () -> Unit,
) {
    val pausa = conPausa(Unit, alLlegar = true)
    PantallaBorrarCompartido(
        alBorrar =
        dropUnlessResumed {
            pausa {
                borrar()
                alVolver()
            }
        },
        alNoBorrar = alVolver,
    )
}

@Composable
fun RutaPublicidad(
    modelo: ModeloAjustes,
    alVolver: () -> Unit,
) {
    val ajustes by modelo.ajustes.collectAsStateWithLifecycle()
    AlSalir { modelo.olvidarFallo(Ajuste.MODO_400) }
    PantallaPublicidad(ajustes, Ajuste.MODO_400 in modelo.sinGuardar, yaAbierta(modelo::elegirModo), alVolver)
}

@Composable
fun RutaDesconocidos(
    modelo: ModeloAjustes,
    preferencias: PreferenciasBienvenida,
    alVolver: () -> Unit,
) {
    val ajustes by modelo.ajustes.collectAsStateWithLifecycle()
    AlSalir { modelo.olvidarFallo(Ajuste.AVISAR_DESCONOCIDOS) }
    PantallaDesconocidos(
        ajustes,
        recordarPeticionPermisos(preferencias).estado,
        Ajuste.AVISAR_DESCONOCIDOS in modelo.sinGuardar,
        yaAbierta(modelo::avisarDeDesconocidos),
        alVolver,
    )
}

@Composable
fun RutaSilenciados(
    modelo: ModeloAjustes,
    alVolver: () -> Unit,
) {
    val silenciados by modelo.numerosSilenciados.collectAsStateWithLifecycle()
    AlSalir { modelo.olvidarFallosDeSilenciados() }
    PantallaSilenciados(
        EstadoSilenciados(silenciados, modelo.sinDejarDeSilenciar),
        yaAbierta(modelo::dejarDeSilenciar),
        alVolver,
    )
}

/** Hace [accion] cuando se deja la pantalla, no al girar el móvil. */
@Composable
internal fun AlSalir(accion: () -> Unit) {
    val actividad = LocalActivity.current
    val ultima by rememberUpdatedState(accion)
    DisposableEffect(actividad) {
        onDispose { if (actividad?.isChangingConfigurations != true) ultima() }
    }
}

/**
 * [cambio], salvo mientras la pantalla se está abriendo: la segunda de dos pulsaciones seguidas sobre la fila
 * que la abre cae en ella.
 */
@Composable
private fun <T> yaAbierta(cambio: (T) -> Unit): (T) -> Unit {
    val duenio = LocalLifecycleOwner.current
    return { if (duenio.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) cambio(it) }
}
