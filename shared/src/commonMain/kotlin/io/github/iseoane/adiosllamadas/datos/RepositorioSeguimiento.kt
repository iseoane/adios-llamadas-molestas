// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import io.github.iseoane.adiosllamadas.EstadoFinal
import io.github.iseoane.adiosllamadas.LlamadaPendiente
import io.github.iseoane.adiosllamadas.Seguimiento
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * Guarda el seguimiento de la llamada pendiente como una fila más de la tabla de ajustes, sin ningún
 * número de teléfono. Lo que no se entiende vale como no tener nada pendiente.
 */
class RepositorioSeguimiento(
    baseDatos: BaseDatos,
    private val despachador: CoroutineDispatcher,
) {
    private val consultas = baseDatos.ajustesQueries

    suspend fun leer(): Seguimiento = withContext(despachador) {
        descodificar(consultas.leer(CLAVE).executeAsOneOrNull())
    }

    suspend fun guardar(seguimiento: Seguimiento) {
        withContext(despachador) { consultas.guardar(CLAVE, codificar(seguimiento)) }
    }

    // Campos en orden fijo, separados por «;»; el vacío es un nulo.
    private fun codificar(seguimiento: Seguimiento): String {
        val pendiente = seguimiento.pendiente
        val campos =
            listOf(
                seguimiento.descolgado,
                pendiente?.instanteMs,
                pendiente?.silenciada,
                pendiente?.id,
                pendiente?.timbreDesdeMs,
                pendiente?.final?.resultado?.name,
                pendiente?.final?.timbreMs,
            )
        return campos.joinToString(SEPARADOR) { it?.toString().orEmpty() }
    }

    private fun descodificar(valor: String?): Seguimiento {
        val campos = valor?.split(SEPARADOR)?.takeIf { it.size == CAMPOS } ?: return Seguimiento()
        // En el orden en que los escribe codificar.
        val restantes = campos.iterator()
        val descolgado = restantes.next().toBoolean()
        val instanteMs = restantes.next().toLongOrNull()
        val silenciada = restantes.next().toBoolean()
        val id = restantes.next().toLongOrNull()
        val timbreDesdeMs = restantes.next().toLongOrNull()
        val nombre = restantes.next()
        val resultado = ResultadoLlamada.entries.firstOrNull { it.name == nombre }
        val timbreMs = restantes.next().toLongOrNull()
        val final = resultado?.let { EstadoFinal(it, timbreMs) }
        val pendiente = instanteMs?.let { LlamadaPendiente(it, silenciada, id, timbreDesdeMs, final) }
        return Seguimiento(descolgado, pendiente)
    }

    private companion object {
        const val CLAVE = "seguimiento_llamada"
        const val SEPARADOR = ";"
        const val CAMPOS = 7
    }
}
