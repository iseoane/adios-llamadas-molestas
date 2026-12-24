// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Sigue la llamada pendiente para completar su resultado y su timbre. Lo que sabe se guarda con
 * [guardar] después de cada paso, porque el proceso puede morir entre dos estados.
 *
 * Los pasos se aplican de uno en uno y en el orden en que se piden, sin bloquear a quien los pide.
 * [alFallar] recibe los errores, que no salen de aquí.
 */
class SeguimientoLlamadas(
    private val ambito: CoroutineScope,
    private val despachador: CoroutineDispatcher,
    private val leer: suspend () -> Seguimiento,
    private val guardar: suspend (Seguimiento) -> Unit,
    private val actualizar: suspend (id: Long, timbreMs: Long?, resultado: ResultadoLlamada) -> Unit,
    private val alFallar: (Throwable) -> Unit,
) {
    private val turno = Mutex()

    /** Ha llegado una llamada; [evento] es nulo si no se registra. */
    fun llegada(evento: DatosEvento?): Job = aplicar { Transicion(it.alLlegar(evento)) }

    fun guardada(
        instanteMs: Long,
        id: Long,
    ): Job = aplicar { it.alGuardar(instanteMs, id) }

    fun cambio(
        estado: EstadoTelefono,
        ahoraMs: Long,
    ): Job = aplicar { it.alCambiar(estado, ahoraMs) }

    // UNDISPATCHED pide el turno antes de volver, y Mutex lo concede por orden de petición.
    private fun aplicar(paso: (Seguimiento) -> Transicion): Job = ambito.launch(start = CoroutineStart.UNDISPATCHED) {
        turno.withLock {
            withContext(despachador) {
                runCatching {
                    val (seguimiento, actualizacion) = paso(leer())
                    // Antes que el seguimiento: si el proceso muere en medio, repetirlo da lo mismo.
                    actualizacion?.let { actualizar(it.id, it.final.timbreMs, it.final.resultado) }
                    guardar(seguimiento)
                }.onFailure(alFallar)
            }
        }
    }
}
