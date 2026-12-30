// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.envio

/**
 * Lo que la persona decide sobre compartir. Cada cambio se guarda al momento y se manda al servidor cuanto
 * antes, en segundo plano y aunque entonces no haya red: [enviarPronto] pide esa pasada.
 */
class Compartir(
    val sincronizador: Sincronizador,
    private val enviarPronto: () -> Unit,
) {
    suspend fun activar(codigo: String?): ResultadoActivar {
        val resultado = sincronizador.activar(codigo)
        if (resultado == ResultadoActivar.ACTIVADO) enviarPronto()
        return resultado
    }

    suspend fun desactivar() {
        sincronizador.desactivar()
        enviarPronto()
    }

    suspend fun borrarLoCompartido() {
        sincronizador.borrarLoCompartido()
        enviarPronto()
    }

    suspend fun recibirLista(recibir: Boolean) {
        sincronizador.recibirLista(recibir)
        if (recibir) enviarPronto()
    }
}
