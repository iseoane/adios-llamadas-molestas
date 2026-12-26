// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.exportar

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.iseoane.adiosllamadas.ETIQUETA_REGISTRO
import io.github.iseoane.adiosllamadas.exportacion.Exportacion
import io.github.iseoane.adiosllamadas.exportacion.FormatoExportacion
import io.github.iseoane.adiosllamadas.exportacion.PeriodoExportacion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private const val CLAVE_PERIODO = "periodo"
private const val CLAVE_FORMATO = "formato"

/** Cómo va la exportación que se ha pedido. */
sealed interface Fase {
    data object Elegir : Fase

    data object Preparando : Fase

    data object SinLlamadas : Fase

    data object Fallida : Fase

    /** El fichero está hecho y falta abrir el selector del sistema. */
    data class PorCompartir(
        val fichero: Exportacion.Creada,
    ) : Fase
}

/** Lo que se puede hacer desde la pantalla de exportar. */
class AccionesExportar(
    val elegirPeriodo: (PeriodoExportacion) -> Unit,
    val elegirFormato: (FormatoExportacion) -> Unit,
    val compartir: () -> Unit,
    val volver: () -> Unit,
)

class ModeloExportar(
    private val exportar: suspend (PeriodoExportacion, FormatoExportacion) -> Exportacion,
    private val guardado: SavedStateHandle,
) : ViewModel() {
    val periodo: StateFlow<PeriodoExportacion> =
        guardado.getStateFlow(CLAVE_PERIODO, PeriodoExportacion.TREINTA_DIAS)

    val formato: StateFlow<FormatoExportacion> = guardado.getStateFlow(CLAVE_FORMATO, FormatoExportacion.PDF)

    var fase by mutableStateOf<Fase>(Fase.Elegir)
        private set

    fun elegirPeriodo(periodo: PeriodoExportacion) = elegir(CLAVE_PERIODO, periodo)

    fun elegirFormato(formato: FormatoExportacion) = elegir(CLAVE_FORMATO, formato)

    // Mientras se prepara un fichero, la elección no cambia: la pantalla diría otra cosa que él.
    private fun elegir(
        clave: String,
        valor: Any,
    ) {
        if (fase == Fase.Preparando) return
        guardado[clave] = valor
        fase = Fase.Elegir
    }

    fun compartir() {
        if (fase == Fase.Preparando) return
        fase = Fase.Preparando
        val periodo = periodo.value
        val formato = formato.value
        viewModelScope.launch {
            fase =
                try {
                    when (val resultado = exportar(periodo, formato)) {
                        Exportacion.SinLlamadas -> Fase.SinLlamadas
                        is Exportacion.Creada -> Fase.PorCompartir(resultado)
                    }
                } catch (cancelada: CancellationException) {
                    throw cancelada
                } catch (
                    @Suppress("TooGenericExceptionCaught") fallo: Throwable,
                ) {
                    // Con miles de llamadas también puede faltar memoria. Solo el tipo del error.
                    Log.w(ETIQUETA_REGISTRO, "Fallo al exportar: ${fallo.javaClass.name}")
                    Fase.Fallida
                }
        }
    }

    /** El selector ya está abierto, o no se ha podido abrir. */
    fun compartido(abierto: Boolean) {
        fase = if (abierto) Fase.Elegir else Fase.Fallida
    }
}
