// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import app.cash.sqldelight.coroutines.asFlow
import io.github.iseoane.adiosllamadas.Plazos
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.time.Instant

/** Los secretos con los que se comparten llamadas. Nunca van a un registro ni a un aviso de error. */
@Suppress("TooManyFunctions") // Una por cada cambio que puede sufrir un secreto.
class RepositorioIdentificadores(
    baseDatos: () -> BaseDatos,
    private val despachador: CoroutineDispatcher,
) {
    private val base by lazy(baseDatos)
    private val consultas get() = base.identificadorQueries

    suspend fun todos(): List<Identificador> = withContext(despachador) { consultas.todos().executeAsList() }

    /** Avisa al suscribirse y cada vez que cambian los secretos. */
    val cambios: Flow<Unit> get() = consultas.todos().asFlow().map {}

    suspend fun enVigor(): Identificador? = todos().firstOrNull { it.estado == EstadoIdentificador.EN_VIGOR }

    /**
     * El secreto a la espera de que el servidor lo confirme. Si no hay ninguno guarda uno de [crear]: guardarlo
     * antes de mandarlo permite repetir la petición si se pierde la respuesta.
     */
    suspend fun pendiente(
        ahora: Instant,
        crear: () -> String,
    ): Identificador = withContext(despachador) {
        base.transactionWithResult {
            buscarPendiente() ?: run {
                consultas.insertar(Secreto(crear()), ahora.toEpochMilliseconds())
                checkNotNull(buscarPendiente())
            }
        }
    }

    private fun buscarPendiente(): Identificador? {
        val guardados = consultas.todos().executeAsList()
        return guardados.firstOrNull { it.estado == EstadoIdentificador.PENDIENTE }
    }

    // Los cambios de estado miran el de ahora, no el que había al hacer la petición: mientras tanto la persona
    // ha podido pedir el borrado, que no se puede perder.
    private fun estadoDe(id: Long) = consultas.todos().executeAsList().firstOrNull { it.id == id }?.estado

    /** Si todavía se puede enviar algo con el secreto [id]. */
    suspend fun sirve(id: Long): Boolean = withContext(despachador) {
        estadoDe(id).let { it == EstadoIdentificador.EN_VIGOR || it == EstadoIdentificador.RETIRADO }
    }

    /**
     * El servidor ha confirmado [identificador]: el que estuviera en vigor queda retirado. Devuelve falso, sin
     * cambiar nada, si ya no estaba pendiente.
     */
    suspend fun ponerEnVigor(
        identificador: Identificador,
        ahora: Instant,
    ): Boolean = withContext(despachador) {
        base.transactionWithResult {
            val pendiente = estadoDe(identificador.id) == EstadoIdentificador.PENDIENTE
            if (pendiente) {
                consultas
                    .todos()
                    .executeAsList()
                    .filter { it.estado == EstadoIdentificador.EN_VIGOR }
                    .forEach { apartarHasta(it, EstadoIdentificador.RETIRADO, ahora) }
                consultas.ponerEnVigor(ahora.toEpochMilliseconds(), identificador.id)
            }
            pendiente
        }
    }

    /** El servidor no conoce [identificador]. Si ya estaba retirado, lo que se envió con él ha caducado. */
    suspend fun noVale(
        identificador: Identificador,
        ahora: Instant,
    ) = withContext(despachador) {
        base.transaction {
            when (estadoDe(identificador.id)) {
                EstadoIdentificador.EN_VIGOR -> apartarHasta(identificador, EstadoIdentificador.NO_VALE, ahora)
                EstadoIdentificador.RETIRADO -> borrar(identificador.id)
                else -> Unit
            }
        }
    }

    private fun apartarHasta(
        identificador: Identificador,
        estado: EstadoIdentificador,
        ahora: Instant,
    ) {
        consultas.apartar(estado, (ahora + Plazos.CONSERVA_EL_SERVIDOR).toEpochMilliseconds(), identificador.id)
    }

    /** Olvida [identificador] y lo que se envió con él. */
    suspend fun borrar(identificador: Identificador) = withContext(despachador) {
        base.transaction { borrar(identificador.id) }
    }

    /** Olvida lo que el servidor ya ha borrado por su cuenta. */
    suspend fun olvidarCaducados(ahora: Instant) = withContext(despachador) {
        base.transaction {
            consultas.caducados(ahora.toEpochMilliseconds()).executeAsList().forEach(::borrar)
            base.envioQueries.borrarAnterioresA((ahora - Plazos.CONSERVA_EL_SERVIDOR).toEpochMilliseconds())
        }
    }

    private fun borrar(id: Long) {
        base.envioQueries.borrarDeIdentificador(id)
        consultas.borrar(id)
    }
}
