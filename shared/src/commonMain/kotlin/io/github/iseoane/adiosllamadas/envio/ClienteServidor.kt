// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.envio

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds

/** Una petición al servidor. No es una `data class` para que el [secreto] no salga en ningún texto. */
class PeticionHttp(
    val metodo: String,
    val ruta: String,
    val secreto: String? = null,
    val cuerpo: String? = null,
)

/** [reintentarEn] son los segundos de la cabecera `Retry-After`, nulo si no llega. */
class RespuestaHttp(
    val estado: Int,
    val cuerpo: String = "",
    val reintentarEn: Long? = null,
)

/**
 * Lo único que pone cada plataforma: mandar una petición. Devuelve nulo, sin lanzar nada, si no llega respuesta
 * entera o si es desmesurada. No sigue redirecciones: llevarían el secreto a otro sitio.
 */
fun interface Conexion {
    suspend fun pedir(peticion: PeticionHttp): RespuestaHttp?
}

/** Cómo ha ido una petición. */
sealed interface Resultado<out T> {
    data class Hecho<T>(
        val valor: T,
    ) : Resultado<T>

    /** El servidor no la admite: repetirla no sirve. */
    data object NoAdmitida : Resultado<Nothing>

    /** El secreto, o el código de invitación, no valen. */
    data object NoVale : Resultado<Nothing>

    data class Ocupado(
        val reintentarEn: Duration,
    ) : Resultado<Nothing>

    /** No se sabe si la petición llegó. */
    data object SinRespuesta : Resultado<Nothing>
}

/** Una llamada que el servidor no guarda, por su puesto en el lote. */
data class Rechazada(
    val posicion: Int,
    val motivo: String,
) {
    /** La llamada era nueva y el secreto ya no sirve para enviar: puede salir con el siguiente. */
    val porSecretoRetirado get() = motivo == "RETIRADO"
}

/** Un servidor equivocado no puede dejar la app callada para siempre. */
internal val ESPERA_MAXIMA = 1.days

/** Las cinco peticiones de `contrato/README.md`. */
class ClienteServidor(
    private val conexion: Conexion,
) {
    suspend fun darDeAlta(
        secreto: String,
        codigo: String,
    ): Resultado<Unit> {
        val cuerpo = buildJsonObject { put("codigo", codigo) }
        return pedir(PeticionHttp(POST, "/v1/alta", secreto, cuerpo.toString()), SIN_CUERPO) { }
    }

    suspend fun renovar(
        secreto: String,
        nuevo: String,
    ): Resultado<Unit> {
        val cuerpo = buildJsonObject { put("nuevo", nuevo) }
        return pedir(PeticionHttp(POST, "/v1/renovar", secreto, cuerpo.toString()), SIN_CUERPO) { }
    }

    /** Devuelve las llamadas que el servidor rechaza para siempre. */
    suspend fun enviar(
        secreto: String,
        lote: JsonObject,
    ): Resultado<List<Rechazada>> {
        val peticion = PeticionHttp(POST, "/v1/llamadas", secreto, lote.toString())
        return pedir(peticion, CON_CUERPO) { cuerpo ->
            Json.parseToJsonElement(cuerpo).jsonObject.getValue("rechazadas").jsonArray.map {
                val rechazada = it.jsonObject
                Rechazada(
                    posicion = rechazada.getValue("posicion").jsonPrimitive.int,
                    motivo = rechazada.getValue("motivo").jsonPrimitive.content,
                )
            }
        }
    }

    suspend fun borrar(secreto: String): Resultado<Unit> {
        val peticion = PeticionHttp(POST, "/v1/borrar", secreto)
        return pedir(peticion, SIN_CUERPO) { }
    }

    /** Los cambios desde la versión [desde], o la lista completa si es nula. */
    suspend fun lista(desde: Long?): Resultado<ListaRemota> {
        val ruta = "/v1/lista" + if (desde == null) "" else "?desde=$desde"
        return pedir(PeticionHttp("GET", ruta), CON_CUERPO) { cuerpo ->
            val lista = requireNotNull(ListaRemota.deJson(cuerpo)) { "Lista no válida" }
            // Unos cambios solo valen sobre la versión que se ha pedido.
            require(lista.completa || (desde != null && lista.version >= desde)) { "Lista no válida" }
            lista
        }
    }

    private suspend fun <T> pedir(
        peticion: PeticionHttp,
        correcto: Int,
        leer: (String) -> T,
    ): Resultado<T> {
        val respuesta = conexion.pedir(peticion) ?: return Resultado.SinRespuesta
        return when (respuesta.estado) {
            // Otro código de éxito no es del servidor: no se da por hecho.
            correcto ->
                try {
                    Resultado.Hecho(leer(respuesta.cuerpo))
                } catch (_: IllegalArgumentException) {
                    Resultado.SinRespuesta
                } catch (_: NoSuchElementException) {
                    Resultado.SinRespuesta
                }

            NO_VALE -> Resultado.NoVale

            DEMASIADAS, in DEL_SERVIDOR -> Resultado.Ocupado(respuesta.espera)

            in NO_ADMITIDAS -> Resultado.NoAdmitida

            // Lo demás no lo dice el servidor, sino algo por el camino, como el portal de una wifi: nada se
            // descarta por ello.
            else -> Resultado.SinRespuesta
        }
    }

    private val RespuestaHttp.espera
        get() = (reintentarEn?.seconds ?: ESPERA_SIN_CABECERA).coerceIn(Duration.ZERO, ESPERA_MAXIMA)

    private companion object {
        const val POST = "POST"
        const val CON_CUERPO = 200
        const val SIN_CUERPO = 204
        const val NO_VALE = 401
        val NO_ADMITIDAS = setOf(400, 404, 413)
        const val DEMASIADAS = 429
        val DEL_SERVIDOR = 500..599
        val ESPERA_SIN_CABECERA = 1.hours
    }
}
