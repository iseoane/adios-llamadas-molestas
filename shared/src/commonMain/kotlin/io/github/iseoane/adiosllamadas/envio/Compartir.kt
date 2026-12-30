// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.envio

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlin.concurrent.Volatile

/** Lo último pedido con el interruptor que no ha salido bien. */
enum class FalloCompartir { MAS_TARDE, SIN_GUARDAR }

/**
 * Lo que se enseña sobre compartir. [pidiendo]: se ha pedido encender y aún no se sabe. [faltaCodigo]: para
 * encender hay que abrir la pantalla del código.
 */
data class EstadoCompartir(
    val compartiendo: Boolean = false,
    val pidiendo: Boolean = false,
    val codigoNoVale: Boolean = false,
    val faltaCodigo: Boolean = false,
    val fallo: FalloCompartir? = null,
)

// [vez] cuenta lo que ha pedido la persona: lo que conteste una petición anterior a la última no cuenta.
private data class Peticion(
    val vez: Int = 0,
    val pidiendo: Boolean = false,
    val mirando: Boolean = false,
    val faltaCodigo: Boolean = false,
    val fallo: FalloCompartir? = null,
)

/**
 * Lo que la persona decide sobre compartir. Cada cambio se guarda al momento y se manda al servidor cuanto
 * antes, en segundo plano y aunque entonces no haya red: [enviarPronto] pide esa pasada. Hay uno solo y dura
 * lo que el proceso: la pantalla no guarda nada de esto.
 */
class Compartir(
    val sincronizador: Sincronizador,
    private val enviarPronto: () -> Unit,
) {
    private val peticion = MutableStateFlow(Peticion())

    /** Cuántas veces se ha pedido borrar. Quien espera a [activar] sabe así que su respuesta ya no cuenta. */
    @Volatile
    var borrados = 0
        private set

    /** Lee la base: se recoge fuera del hilo principal. */
    val estado: Flow<EstadoCompartir>
        get() =
            combine(peticion, sincronizador.cambiosAlCompartir) { pedido, _ -> pedido }
                // La base se lee después de saber lo pedido: así nunca va por detrás.
                .map { pedido ->
                    val comparte = sincronizador.comparte()
                    EstadoCompartir(
                        compartiendo = comparte.compartiendo,
                        pidiendo = pedido.pidiendo,
                        codigoNoVale = comparte.codigoNoVale,
                        faltaCodigo = pedido.faltaCodigo,
                        fallo = pedido.fallo,
                    )
                }.distinctUntilChanged()

    /** El interruptor: pide compartir sin código. Si hace falta uno, lo dice [EstadoCompartir.faltaCodigo]. */
    suspend fun encender() {
        val mia = peticion.updateAndGet { Peticion(it.vez + 1, pidiendo = true, mirando = true) }.vez
        val resultado = runCatching { activar(null) }
        anotar(mia) {
            val fallo =
                when {
                    resultado.isFailure -> FalloCompartir.SIN_GUARDAR
                    resultado.getOrNull() == ResultadoActivar.REPETIR_MAS_TARDE -> FalloCompartir.MAS_TARDE
                    else -> null
                }
            val falta = resultado.getOrNull() == ResultadoActivar.HACE_FALTA_CODIGO
            it.copy(pidiendo = false, faltaCodigo = falta && it.mirando, fallo = fallo)
        }
        resultado.exceptionOrNull()?.let { throw it }
    }

    suspend fun activar(codigo: String?): ResultadoActivar {
        val resultado = sincronizador.activar(codigo)
        if (resultado == ResultadoActivar.ACTIVADO) enviarPronto()
        return resultado
    }

    /** Apaga. Gana a lo que se haya pedido encender antes, se pidiera desde donde se pidiera. */
    suspend fun desactivar() {
        val mia = olvidarLoPedido()
        runCatching { sincronizador.desactivar() }
            .onFailure { anotar(mia) { it.copy(fallo = FalloCompartir.SIN_GUARDAR) } }
            .getOrThrow()
        enviarPronto()
    }

    suspend fun borrarLoCompartido() {
        borrados++
        olvidarLoPedido()
        sincronizador.borrarLoCompartido()
        enviarPronto()
    }

    /** La pantalla del código ya se ha abierto. */
    fun codigoPedido() = peticion.update { it.copy(faltaCodigo = false) }

    /** Se deja el apartado: el fallo ya se ha visto y la pantalla del código no se abre sola al volver. */
    fun dejarDeMirar() = peticion.update { it.copy(mirando = false, faltaCodigo = false, fallo = null) }

    fun mirar() = peticion.update { it.copy(mirando = true) }

    private fun olvidarLoPedido(): Int = peticion.updateAndGet { Peticion(it.vez + 1, mirando = it.mirando) }.vez

    private fun anotar(
        vez: Int,
        cambio: (Peticion) -> Peticion,
    ) = peticion.update { if (it.vez == vez) cambio(it) else it }
}
