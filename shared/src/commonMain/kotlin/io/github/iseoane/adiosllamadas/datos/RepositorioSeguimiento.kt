// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import io.github.iseoane.adiosllamadas.EstadoFinal
import io.github.iseoane.adiosllamadas.EstadoTelefono
import io.github.iseoane.adiosllamadas.LlamadaPendiente
import io.github.iseoane.adiosllamadas.Seguimiento
import io.github.iseoane.adiosllamadas.Transicion
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * Guarda el seguimiento de la llamada pendiente como una fila más de la tabla de ajustes, sin ningún
 * número de teléfono. Lo que no se entiende vale como no tener nada pendiente.
 */
class RepositorioSeguimiento(
    private val baseDatos: BaseDatos,
    private val despachador: CoroutineDispatcher,
) {
    private val consultas = baseDatos.ajustesQueries

    suspend fun leer(): Seguimiento = withContext(despachador) {
        descodificar(consultas.leer(CLAVE).executeAsOneOrNull())
    }

    /** Completa el evento, si toca, y guarda el seguimiento: las dos cosas o ninguna. */
    suspend fun guardar(transicion: Transicion) {
        withContext(despachador) {
            baseDatos.transaction {
                transicion.actualizacion?.let { (id, final) ->
                    val consulta = baseDatos.eventoLlamadaQueries
                    consulta.actualizarEstado(final.timbreMs, final.resultado, final.duracionMs, id)
                }
                consultas.guardar(CLAVE, codificar(transicion.seguimiento))
            }
        }
    }

    // Campos en orden fijo, separados por «;»; el vacío es un nulo.
    private fun codificar(seguimiento: Seguimiento): String {
        val pendiente = seguimiento.pendiente
        val campos =
            listOf(
                seguimiento.telefono.name,
                pendiente?.instanteMs,
                pendiente?.silenciada,
                pendiente?.id,
                pendiente?.timbreDesdeMs,
                pendiente?.final?.resultado?.name,
                pendiente?.final?.timbreMs,
                pendiente?.conversacionDesdeMs,
                pendiente?.final?.duracionMs,
            )
        return campos.joinToString(SEPARADOR) { it?.toString().orEmpty() }
    }

    private fun descodificar(valor: String?): Seguimiento {
        val guardados = valor?.split(SEPARADOR).orEmpty()
        // La fase 1 no guardaba los dos últimos: valen como nulos.
        val campos =
            when (guardados.size) {
                CAMPOS -> guardados
                CAMPOS_FASE_1 -> guardados + List(CAMPOS - CAMPOS_FASE_1) { "" }
                else -> return Seguimiento()
            }
        // En el orden en que los escribe codificar.
        val restantes = campos.iterator()
        val nombreEstado = restantes.next()
        val telefono = EstadoTelefono.entries.firstOrNull { it.name == nombreEstado } ?: EstadoTelefono.EN_REPOSO
        val instanteMs = restantes.next().toLongOrNull()
        val silenciada = restantes.next().toBoolean()
        val id = restantes.next().toLongOrNull()
        val timbreDesdeMs = restantes.next().toLongOrNull()
        val nombreResultado = restantes.next()
        val resultado = ResultadoLlamada.entries.firstOrNull { it.name == nombreResultado }
        val timbreMs = restantes.next().toLongOrNull()
        val conversacionDesdeMs = restantes.next().toLongOrNull()
        val duracionMs = restantes.next().toLongOrNull()
        val final = resultado?.let { EstadoFinal(it, timbreMs, duracionMs) }
        val pendiente =
            instanteMs?.let { LlamadaPendiente(it, silenciada, id, timbreDesdeMs, final, conversacionDesdeMs) }
        return Seguimiento(telefono, pendiente)
    }

    private companion object {
        const val CLAVE = "seguimiento_llamada"
        const val SEPARADOR = ";"
        const val CAMPOS = 9
        const val CAMPOS_FASE_1 = 7
    }
}
