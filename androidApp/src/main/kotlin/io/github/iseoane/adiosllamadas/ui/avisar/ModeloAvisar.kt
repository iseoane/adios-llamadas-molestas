// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.avisar

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import io.github.iseoane.adiosllamadas.envio.ResultadoActivar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

enum class PasoAvisar { PREGUNTA, DETALLE, CODIGO, GRACIAS }

enum class FalloAvisar { CODIGO_NO_VALE, MAS_TARDE }

/** Lo que la decisión pide a `Compartir`. */
class PeticionesAvisar(
    val activar: suspend (String?) -> ResultadoActivar,
    val desactivar: suspend () -> Unit,
    /** Cuántas veces se ha pedido borrar lo compartido. */
    val borrados: () -> Int,
)

/**
 * Lo que rodea a la decisión según desde dónde se llega. [textoFinal] es el botón de las gracias; [alTerminar]
 * se llama con la decisión tomada y [alAtras] al volver atrás sin tomarla. [arriba] es el progreso de la
 * bienvenida, y [atender], su pausa entre pulsaciones.
 */
class MarcoAvisar(
    @get:StringRes val textoFinal: Int,
    val alTerminar: () -> Unit,
    val alAtras: () -> Unit,
    val arriba: @Composable () -> Unit = {},
    val atender: (() -> Unit) -> Unit = { it() },
)

private val CODIGO_VALIDO = Regex("[A-Z0-9]{8}")

/**
 * La decisión de avisar a otros usuarios. [ambito] no se cancela al cerrar la pantalla y usa el hilo principal;
 * [alDecidir] se llama con un sí conseguido o con un «Ahora no». Con [soloCodigo], como desde Ajustes, empieza
 * en el código y no hay ni pregunta ni gracias.
 */
class ModeloAvisar(
    private val peticiones: PeticionesAvisar,
    private val ambito: CoroutineScope,
    private val alDecidir: () -> Unit,
    private val alFallar: (Throwable) -> Unit,
    private val soloCodigo: Boolean = false,
) : ViewModel() {
    var paso by mutableStateOf(if (soloCodigo) PasoAvisar.CODIGO else PasoAvisar.PREGUNTA)
        private set

    /** Lo escrito. No va a ningún registro. */
    var codigo by mutableStateOf("")

    /** Con [soloCodigo], ya se comparte y la pantalla se cierra. */
    var conseguido by mutableStateOf(false)
        private set

    var esperando by mutableStateOf(false)
        private set

    var fallo by mutableStateOf<FalloAvisar?>(null)
        private set

    /** Cuenta los fallos, para que uno repetido se vuelva a anunciar. */
    var fallos by mutableIntStateOf(0)
        private set

    // Lo que conteste una petición que se ha dejado ya no cuenta.
    private var vez = 0

    fun verDetalle() {
        if (!esperando) paso = PasoAvisar.DETALLE
    }

    fun avisar() = pedir(null)

    fun seguir() {
        val limpio = codigo.filterNot { it.isWhitespace() }.uppercase()
        if (CODIGO_VALIDO.matches(limpio)) pedir(limpio) else fallar(FalloAvisar.CODIGO_NO_VALE)
    }

    /** Apaga siempre: esta pantalla puede no saber que ya había un sí guardado, si Android cerró la app. */
    fun ahoraNo() {
        apagar()
        alDecidir()
    }

    /** Vuelve dentro de la decisión. Devuelve falso si no hay a dónde y hay que salir de ella, sin decidir. */
    fun atras(): Boolean {
        if (esperando) apagar()
        fallo = null
        val dentro = !soloCodigo && (paso == PasoAvisar.DETALLE || paso == PasoAvisar.CODIGO)
        if (dentro) paso = PasoAvisar.PREGUNTA
        return dentro
    }

    // La pantalla se cierra, también por abrir un aviso: una petición no dura más que ella.
    override fun onCleared() {
        if (esperando) apagar()
    }

    // Compartir queda apagado aunque el servidor conteste después que sí.
    private fun apagar() {
        vez++
        esperando = false
        ambito.launch { runCatching { peticiones.desactivar() }.onFailure(alFallar) }
    }

    private fun pedir(escrito: String?) {
        if (esperando || conseguido) return
        esperando = true
        fallo = null
        val mia = ++vez
        val borrados = peticiones.borrados()
        ambito.launch {
            val resultado =
                runCatching { peticiones.activar(escrito) }
                    .onFailure(alFallar)
                    .getOrDefault(ResultadoActivar.REPETIR_MAS_TARDE)
            if (mia != vez) return@launch
            esperando = false
            // Con el borrado pedido entretanto, ni se pide otro código ni se dan las gracias.
            atender(if (peticiones.borrados() == borrados) resultado else ResultadoActivar.REPETIR_MAS_TARDE)
        }
    }

    private fun atender(resultado: ResultadoActivar) {
        when (resultado) {
            ResultadoActivar.ACTIVADO -> {
                alDecidir()
                if (soloCodigo) conseguido = true else paso = PasoAvisar.GRACIAS
            }

            ResultadoActivar.HACE_FALTA_CODIGO -> paso = PasoAvisar.CODIGO

            ResultadoActivar.CODIGO_NO_VALE -> fallar(FalloAvisar.CODIGO_NO_VALE)

            ResultadoActivar.REPETIR_MAS_TARDE -> fallar(FalloAvisar.MAS_TARDE)
        }
    }

    private fun fallar(cual: FalloAvisar) {
        fallo = cual
        fallos++
    }
}
