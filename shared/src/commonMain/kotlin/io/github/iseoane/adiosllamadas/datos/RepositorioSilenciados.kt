// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import io.github.iseoane.adiosllamadas.NormalizadorTelefono
import io.github.iseoane.adiosllamadas.TipoNumero
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Las marcas que el usuario puso en los números: los que silencia y los 400 que no son publicidad.
 *
 * Manda la base. De las marcas hay además una [copia], para saber si una llamada puede sonar sin esperar
 * a la base: por eso [baseDatos] no se llama hasta que hace falta. [alFallarCopia] recibe los errores de la
 * copia que no impiden leer ni guardar.
 */
class RepositorioSilenciados(
    baseDatos: () -> BaseDatos,
    private val despachador: CoroutineDispatcher,
    copia: CopiaSilenciados,
    alFallarCopia: (Throwable) -> Unit,
) {
    private val base by lazy(baseDatos)
    private val consultas get() = base.numeroSilenciadoQueries

    private val conCopia = ValorConCopia(copia, ::leerBase, alFallarCopia)

    /**
     * Los silenciados, del más reciente al más antiguo, cada uno con su marca. Vuelve a emitir cuando
     * cambia la lista o la respuesta que la justifica.
     */
    val activos: Flow<Map<String, MarcaNumero>>
        get() = consultas.activos().asFlow().mapToList(despachador).map { filas ->
            filas.associate { it.numero_nacional to marca(it.origen, it.respuesta) }
        }

    /** Lee un fichero pequeño en el hilo de quien llama. Nulo si no hay copia: vale [leer]. */
    fun leerCopia(): Map<String, MarcaNumero>? = conCopia.leerCopia()

    /** Todas las marcas. Solo mira la base si no hay copia. */
    suspend fun leer(): Map<String, MarcaNumero> = withContext(despachador) { conCopia.leer() }

    /**
     * Silencia [numeroNacional] porque el usuario lo pide, también si antes se había dejado de silenciar. Si
     * lo último que dijo de él, sin contar «No lo sé», es que era publicidad o estafa, conserva ese motivo.
     * Devuelve falso, sin guardar nada, si no es un número nacional o si es un 400, que sigue el modo elegido
     * para los 400.
     */
    suspend fun silenciar(
        numeroNacional: String,
        desdeMs: Long,
    ): Boolean {
        val numero = NormalizadorTelefono.normalizar(numeroNacional)
        if (numero.nacional != numeroNacional || numero.tipo == TipoNumero.COMERCIAL_400) return false
        cambiar { base ->
            val etiqueta =
                base.respuestaMasReciente(numeroNacional, numeroOriginal = null)?.takeIf { ultima ->
                    ultima.respuesta == Respuesta.PUBLICIDAD || ultima.respuesta == Respuesta.ESTAFA
                }
            val origen = if (etiqueta == null) OrigenSilencio.MANUAL else OrigenSilencio.MARCADO
            base.numeroSilenciadoQueries.silenciar(numeroNacional, origen, etiqueta?.id, desdeMs)
        }
        return true
    }

    suspend fun dejarDeSilenciar(numeroNacional: String) {
        cambiar { consultas.dejarDeSilenciar(numeroNacional) }
    }

    /** Corrige la copia si no dice lo mismo que la base. */
    suspend fun igualarCopia() = withContext(despachador) { conCopia.igualar() }

    /**
     * Hace [cambio] en una sola transacción y rehace la copia con lo que queda. [cambio] puede escribir en
     * cualquier tabla de la base.
     */
    internal suspend fun <T : Any> cambiar(cambio: (BaseDatos) -> T): T = withContext(despachador) {
        lateinit var resultado: T
        conCopia.guardar {
            base.transactionWithResult {
                resultado = cambio(base)
                leerBase()
            }
        }
        resultado
    }

    private fun leerBase(): Map<String, MarcaNumero> {
        val noSonPublicidad =
            base.etiquetaUsuarioQueries
                .numerosRespondidos(TipoNumero.COMERCIAL_400, Respuesta.CONOCIDO)
                .executeAsList()
        val silenciados = consultas.activos().executeAsList()
        return noSonPublicidad.associate { it to MarcaNumero.NO_ES_PUBLICIDAD } +
            silenciados.associate { it.numero_nacional to marca(it.origen, it.respuesta) }
    }

    // Un marcado cuya respuesta cambió a «No lo sé» sigue silenciado, ya sin decir que lo marcó.
    private fun marca(
        origen: OrigenSilencio,
        respuesta: Respuesta?,
    ) = when {
        origen == OrigenSilencio.MANUAL -> MarcaNumero.SILENCIADO_A_MANO
        respuesta == Respuesta.PUBLICIDAD -> MarcaNumero.PUBLICIDAD
        respuesta == Respuesta.ESTAFA -> MarcaNumero.ESTAFA
        else -> MarcaNumero.SILENCIADO_A_MANO
    }
}
