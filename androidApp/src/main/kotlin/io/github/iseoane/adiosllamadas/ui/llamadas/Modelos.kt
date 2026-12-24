// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.iseoane.adiosllamadas.ETIQUETA_REGISTRO
import io.github.iseoane.adiosllamadas.datos.RepositorioLlamadas
import io.github.iseoane.adiosllamadas.historial.Calendario
import io.github.iseoane.adiosllamadas.historial.Detalle
import io.github.iseoane.adiosllamadas.historial.Historial
import io.github.iseoane.adiosllamadas.historial.detalle
import io.github.iseoane.adiosllamadas.historial.historial
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

private const val LLAMADAS_POR_TANDA = 50
private const val CLAVE_LIMITE = "limite"

// Lo que tarda de sobra en recrearse la actividad al girar el móvil, sin volver a leer.
private const val ESPERA_SIN_PANTALLA_MS = 5_000L

/** Conserva lo cargado mientras el historial siga en la pila, para volver a la misma posición. */
@OptIn(ExperimentalCoroutinesApi::class)
class ModeloHistorial(
    repositorio: () -> RepositorioLlamadas,
    calendario: Flow<Calendario>,
    private val guardado: SavedStateHandle,
) : ViewModel() {
    private val limite = guardado.getStateFlow(CLAVE_LIMITE, LLAMADAS_POR_TANDA)

    /** Nulo mientras no se ha leído. */
    val historial: StateFlow<Historial?> =
        combine(calendario, limite, ::Pair)
            .flatMapLatest { (dia, cuantas) -> leer { repositorio().historial(dia, cuantas) } }
            .enPantalla(viewModelScope)

    fun cargarMas() {
        val cargadas = historial.value?.cargadas ?: return
        guardado[CLAVE_LIMITE] = cargadas + LLAMADAS_POR_TANDA
    }
}

/** Lo que se sabe de la llamada que se está viendo. */
sealed interface EstadoDetalle {
    data object NoExiste : EstadoDetalle

    data class Cargado(
        val calendario: Calendario,
        val detalle: Detalle,
    ) : EstadoDetalle
}

class ModeloDetalle(
    repositorio: () -> RepositorioLlamadas,
    calendario: Flow<Calendario>,
    id: Long,
) : ViewModel() {
    /** Nulo mientras no se ha leído. */
    val estado: StateFlow<EstadoDetalle?> =
        combine(calendario, leer { repositorio().detalle(id) }) { dia, detalle ->
            if (detalle == null) EstadoDetalle.NoExiste else EstadoDetalle.Cargado(dia, detalle)
        }.enPantalla(viewModelScope)
}

// La base se abre al pedir el repositorio, así que se pide fuera del hilo principal. Si no se puede
// leer, la pantalla se queda cargando en vez de cerrarse la app o dar el historial por vacío.
private fun <T> leer(consulta: () -> Flow<T>): Flow<T> = flow { emitAll(consulta()) }
    .flowOn(Dispatchers.IO)
    // Solo el tipo del error: su mensaje puede llevar un número.
    .catch { Log.w(ETIQUETA_REGISTRO, "Fallo al leer el historial: ${it.javaClass.name}") }

private fun <T> Flow<T>.enPantalla(ambito: CoroutineScope): StateFlow<T?> {
    val mientrasSeMira = SharingStarted.WhileSubscribed(ESPERA_SIN_PANTALLA_MS)
    return stateIn(ambito, mientrasSeMira, null)
}
