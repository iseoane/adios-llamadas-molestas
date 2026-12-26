// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.DatosEvento
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Sigue la llamada pendiente para completar su resultado, su timbre y su duración. Lo que sabe se guarda con
 * [guardar] después de cada paso, porque el proceso puede morir entre dos estados. [guardar] debe
 * escribir el paso entero o nada. Después de guardar una duración, [alMedirDuracion] recibe el identificador
 * de su llamada.
 *
 * Los pasos se aplican de uno en uno y en el orden en que se piden, sin bloquear a quien los pide.
 * [alFallar] recibe los errores, que no salen de aquí.
 */
class SeguimientoLlamadas(
    private val ambito: CoroutineScope,
    private val despachador: CoroutineDispatcher,
    private val leer: suspend () -> Seguimiento,
    private val guardar: suspend (Transicion) -> Unit,
    private val alFallar: (Throwable) -> Unit,
    private val alMedirDuracion: suspend (Long) -> Unit = {},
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
                    val transicion = paso(leer())
                    guardar(transicion)
                    transicion.actualizacion?.takeIf { it.final.duracionMs != null }?.let { alMedirDuracion(it.id) }
                }.onFailure(alFallar)
            }
        }
    }
}
