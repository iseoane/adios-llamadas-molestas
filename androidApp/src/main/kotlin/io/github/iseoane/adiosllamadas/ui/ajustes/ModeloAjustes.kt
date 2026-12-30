// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.iseoane.adiosllamadas.ETIQUETA_REGISTRO
import io.github.iseoane.adiosllamadas.datos.MarcaNumero
import io.github.iseoane.adiosllamadas.datos.Modo400
import io.github.iseoane.adiosllamadas.datos.RepositorioAjustes
import io.github.iseoane.adiosllamadas.datos.RepositorioSilenciados
import io.github.iseoane.adiosllamadas.envio.EstadoCompartir
import io.github.iseoane.adiosllamadas.ui.bienvenida.Paso
import io.github.iseoane.adiosllamadas.ui.llamadas.Lectura
import io.github.iseoane.adiosllamadas.ui.llamadas.enPantalla
import io.github.iseoane.adiosllamadas.ui.llamadas.leer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Lo que hay guardado. */
data class Ajustes(
    val modo400: Modo400,
    val avisarDesconocidos: Boolean,
)

/**
 * Los números silenciados que se enseñan. [lista] es nula mientras no se ha leído; [sinGuardar] son los
 * números que no se han podido dejar de silenciar.
 */
data class EstadoSilenciados(
    val lista: Lectura<Map<String, MarcaNumero>>?,
    val sinGuardar: Set<String> = emptySet(),
)

/** Cada cosa que se puede cambiar. */
enum class Ajuste { MODO_400, AVISAR_DESCONOCIDOS }

/** Lo que se puede hacer en la lista de apartados. */
class AccionesAjustes(
    val pedirPermiso: (Paso) -> Unit,
    val abrir: (Apartado) -> Unit,
    val volver: () -> Unit,
)

class ModeloAjustes(
    private val repositorio: () -> RepositorioAjustes,
    private val silenciados: () -> RepositorioSilenciados,
    compartido: () -> Flow<EstadoCompartir> = { emptyFlow() },
) : ViewModel() {
    /** Nulo mientras no se ha leído, y siempre si la app no lleva la dirección del servidor. */
    val compartido: StateFlow<Lectura<EstadoCompartir>?> = leer(compartido).enPantalla(viewModelScope)

    /** Nulo mientras no se ha leído. */
    val ajustes: StateFlow<Lectura<Ajustes>?> =
        leer { repositorio().let { combine(it.modo400, it.avisarDesconocidos, ::Ajustes) } }
            .enPantalla(viewModelScope)

    /** Los números silenciados, del más reciente al más antiguo. Nulo mientras no se han leído. */
    val numerosSilenciados: StateFlow<Lectura<Map<String, MarcaNumero>>?> =
        leer { silenciados().activos }
            .enPantalla(viewModelScope)

    /** Los números cuyo último intento de dejar de silenciarlos no se pudo guardar. */
    var sinDejarDeSilenciar by mutableStateOf(emptySet<String>())
        private set

    /** Los ajustes cuyo último cambio no se pudo guardar. */
    var sinGuardar by mutableStateOf(emptySet<Ajuste>())
        private set

    // Los cambios se guardan de uno en uno y en el orden en que se piden: gana el último.
    private val turno = Mutex()

    fun elegirModo(modo: Modo400) = guardar(Ajuste.MODO_400) { guardarModo400(modo) }

    fun avisarDeDesconocidos(avisar: Boolean) {
        guardar(Ajuste.AVISAR_DESCONOCIDOS) { guardarAvisarDesconocidos(avisar) }
    }

    fun dejarDeSilenciar(numeroNacional: String) {
        guardarPorTurno(
            cambio = { silenciados().dejarDeSilenciar(numeroNacional) },
            alTerminar = { guardado ->
                sinDejarDeSilenciar =
                    if (guardado) sinDejarDeSilenciar - numeroNacional else sinDejarDeSilenciar + numeroNacional
            },
        )
    }

    /** El fallo de [ajuste] ya se ha visto: no vuelve a salir al entrar otra vez. */
    fun olvidarFallo(ajuste: Ajuste) {
        sinGuardar -= ajuste
    }

    /** Como [olvidarFallo], con los números que no se pudieron dejar de silenciar. */
    fun olvidarFallosDeSilenciados() {
        sinDejarDeSilenciar = emptySet()
    }

    private fun guardar(
        ajuste: Ajuste,
        cambio: suspend RepositorioAjustes.() -> Unit,
    ) {
        guardarPorTurno(
            cambio = { repositorio().cambio() },
            alTerminar = { guardado -> if (guardado) sinGuardar -= ajuste else sinGuardar += ajuste },
        )
    }

    private fun guardarPorTurno(
        cambio: suspend () -> Unit,
        alTerminar: (Boolean) -> Unit,
    ) {
        viewModelScope.launch {
            turno.withLock {
                val resultado = runCatching { withContext(Dispatchers.IO) { cambio() } }
                // Solo el tipo del error.
                resultado.onFailure { Log.w(ETIQUETA_REGISTRO, "Fallo al guardar un ajuste: ${it.javaClass.name}") }
                alTerminar(resultado.isSuccess)
            }
        }
    }
}
