// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import app.cash.sqldelight.coroutines.asFlow
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.time.Instant

/** Lo que la persona ha decidido sobre compartir, y lo que hay que recordar entre conexiones. */
@Suppress("TooManyFunctions") // Una por ajuste, para leerlo o guardarlo.
class AjustesCompartir(
    baseDatos: () -> BaseDatos,
    private val despachador: CoroutineDispatcher,
) {
    private val base by lazy(baseDatos)
    private val consultas get() = base.ajustesQueries

    /** Cuándo se dio el permiso para compartir por última vez; nulo si no está dado. */
    suspend fun permisoDesde(): Instant? = withContext(despachador) {
        leerInstante(CLAVE_COLABORAR_DESDE).takeIf { leer(CLAVE_COLABORAR) == SI }
    }

    /** Avisa al suscribirse y cada vez que ha podido cambiar [permisoDesde]. */
    val cambios: Flow<Unit> get() = consultas.leer(CLAVE_COLABORAR).asFlow().map {}

    /** Solo cuentan las llamadas posteriores a [ahora]. */
    suspend fun permitir(ahora: Instant) = withContext(despachador) {
        consultas.transaction {
            guardarInstante(CLAVE_COLABORAR_DESDE, ahora)
            consultas.guardar(CLAVE_COLABORAR, SI)
        }
    }

    suspend fun retirarPermiso() {
        withContext(despachador) { consultas.guardar(CLAVE_COLABORAR, NO) }
    }

    /** Además, los secretos quedan a la espera de que el servidor borre lo suyo. Las dos cosas o ninguna. */
    suspend fun retirarPermisoYPedirBorrado() = withContext(despachador) {
        consultas.transaction {
            consultas.guardar(CLAVE_COLABORAR, NO)
            base.identificadorQueries.pedirBorrado()
        }
    }

    /** Antes de este momento el servidor pidió no repetir la [peticion]; nulo si no lo ha pedido. */
    suspend fun noAntesDe(peticion: String): Instant? = withContext(despachador) { leerInstante(claveEspera(peticion)) }

    suspend fun esperarHasta(
        peticion: String,
        cuando: Instant,
    ) {
        withContext(despachador) { guardarInstante(claveEspera(peticion), cuando) }
    }

    private fun claveEspera(peticion: String) = "no_antes_${peticion}_ms"

    private fun leer(clave: String) = consultas.leer(clave).executeAsOneOrNull()

    private fun leerInstante(clave: String) = leer(clave)?.toLongOrNull()?.let(Instant::fromEpochMilliseconds)

    private fun guardarInstante(
        clave: String,
        instante: Instant,
    ) {
        consultas.guardar(clave, instante.toEpochMilliseconds().toString())
    }

    private companion object {
        const val SI = "true"
        const val NO = "false"
        const val CLAVE_COLABORAR = "colaborar"
        const val CLAVE_COLABORAR_DESDE = "colaborar_desde_ms"
    }
}
