// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.iseoane.adiosllamadas.ETIQUETA_REGISTRO
import io.github.iseoane.adiosllamadas.datos.Modo400
import io.github.iseoane.adiosllamadas.datos.RepositorioAjustes
import io.github.iseoane.adiosllamadas.ui.bienvenida.Paso
import io.github.iseoane.adiosllamadas.ui.llamadas.Lectura
import io.github.iseoane.adiosllamadas.ui.llamadas.enPantalla
import io.github.iseoane.adiosllamadas.ui.llamadas.leer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Lo que hay guardado. */
data class Ajustes(
    val modo400: Modo400,
    val avisarDesconocidos: Boolean,
)

/** Cada cosa que se puede cambiar. */
enum class Ajuste { MODO_400, AVISAR_DESCONOCIDOS }

/** Lo que se puede hacer desde la pantalla de ajustes. */
class AccionesAjustes(
    val elegirModo: (Modo400) -> Unit,
    val avisarDeDesconocidos: (Boolean) -> Unit,
    val pedirPermiso: (Paso) -> Unit,
    val volver: () -> Unit,
    val verAcerca: () -> Unit,
)

class ModeloAjustes(
    private val repositorio: () -> RepositorioAjustes,
) : ViewModel() {
    /** Nulo mientras no se ha leído. */
    val ajustes: StateFlow<Lectura<Ajustes>?> =
        leer { repositorio().let { combine(it.modo400, it.avisarDesconocidos, ::Ajustes) } }
            .enPantalla(viewModelScope)

    /** Los ajustes cuyo último cambio no se pudo guardar. */
    var sinGuardar by mutableStateOf(emptySet<Ajuste>())
        private set

    // Los cambios se guardan de uno en uno y en el orden en que se piden: gana el último.
    private val turno = Mutex()

    fun elegirModo(modo: Modo400) = guardar(Ajuste.MODO_400) { guardarModo400(modo) }

    fun avisarDeDesconocidos(avisar: Boolean) {
        guardar(Ajuste.AVISAR_DESCONOCIDOS) { guardarAvisarDesconocidos(avisar) }
    }

    private fun guardar(
        ajuste: Ajuste,
        cambio: suspend RepositorioAjustes.() -> Unit,
    ) {
        viewModelScope.launch {
            turno.withLock {
                runCatching { withContext(Dispatchers.IO) { repositorio().cambio() } }
                    .onSuccess { sinGuardar -= ajuste }
                    .onFailure {
                        // Solo el tipo del error.
                        Log.w(ETIQUETA_REGISTRO, "Fallo al guardar un ajuste: ${it.javaClass.name}")
                        sinGuardar += ajuste
                    }
            }
        }
    }
}
