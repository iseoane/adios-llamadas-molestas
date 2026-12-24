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

    /** El último cambio que no se pudo guardar, hasta que otro se guarde. */
    var sinGuardar by mutableStateOf<Ajuste?>(null)
        private set

    fun elegirModo(modo: Modo400) = guardar(Ajuste.MODO_400) { guardarModo400(modo) }

    fun avisarDeDesconocidos(avisar: Boolean) {
        guardar(Ajuste.AVISAR_DESCONOCIDOS) { guardarAvisarDesconocidos(avisar) }
    }

    private fun guardar(
        ajuste: Ajuste,
        cambio: suspend RepositorioAjustes.() -> Unit,
    ) {
        viewModelScope.launch {
            sinGuardar =
                runCatching { withContext(Dispatchers.IO) { repositorio().cambio() } }
                    .fold(
                        onSuccess = { null },
                        onFailure = {
                            // Solo el tipo del error.
                            Log.w(ETIQUETA_REGISTRO, "Fallo al guardar un ajuste: ${it.javaClass.name}")
                            ajuste
                        },
                    )
        }
    }
}
