// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.envio

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Qué le pasa a la siguiente petición de una ruta. */
sealed interface Averia {
    /** La petición no llega. */
    data object Antes : Averia

    /** El servidor hace lo pedido y la respuesta se pierde. */
    data object Despues : Averia

    /** Contesta esto sin hacer nada. */
    class Contesta(
        val estado: Int,
        val cuerpo: String = "",
        val reintentarEn: Long? = null,
    ) : Averia
}

class Recibida(
    val ruta: String,
    val secreto: String?,
    val cuerpo: JsonObject?,
    val desde: Long? = null,
) {
    val llamadas get() = cuerpo?.get("llamadas")?.jsonArray?.map { it.jsonObject }.orEmpty()
    val bajas get() = cuerpo?.get("bajas")?.jsonArray?.map { it.jsonPrimitive.content }.orEmpty()
}

/** Hace de servidor: guarda lo que recibe y contesta como dice `contrato/README.md`. */
class ServidorSimulado : Conexion {
    class Guardada(
        val secreto: String,
        val llamada: JsonObject,
    )

    /** Cada secreto, y si está retirado. */
    val secretos = mutableMapOf<String, Boolean>()
    val llamadas = mutableMapOf<String, Guardada>()
    val codigos = mutableSetOf("AAAAAAAA", "BBBBBBBB")
    val recibidas = mutableListOf<Recibida>()
    val listas = ArrayDeque<String>()
    private val averias = mutableMapOf<String, ArrayDeque<Averia>>()

    /** Se ejecuta con la petición ya hecha y antes de contestar. */
    var alRecibir: suspend (String) -> Unit = {}

    /** Los motivos con los que se rechazan las llamadas de estos números. */
    val rechazos = mutableMapOf<String, String>()

    fun averiar(
        ruta: String,
        vararg cuales: Averia,
    ) {
        averias.getOrPut(ruta) { ArrayDeque() }.addAll(cuales)
    }

    fun peticiones(ruta: String) = recibidas.filter { it.ruta == ruta }

    override suspend fun pedir(peticion: PeticionHttp): RespuestaHttp? {
        val ruta = peticion.ruta.substringBefore('?')
        val cuerpo = peticion.cuerpo?.let { Json.parseToJsonElement(it).jsonObject }
        recibidas += Recibida(ruta, peticion.secreto, cuerpo, peticion.ruta.substringAfter("desde=", "").toLongOrNull())
        return when (val averia = averias[ruta]?.removeFirstOrNull()) {
            Averia.Antes -> null

            is Averia.Contesta -> RespuestaHttp(averia.estado, averia.cuerpo, averia.reintentarEn)

            Averia.Despues, null -> {
                val respuesta = atender(ruta, peticion.secreto, cuerpo)
                alRecibir(ruta)
                respuesta.takeIf { averia == null }
            }
        }
    }

    private fun atender(
        ruta: String,
        secreto: String?,
        cuerpo: JsonObject?,
    ): RespuestaHttp = when (ruta) {
        "/v1/alta" -> alta(checkNotNull(secreto), texto(cuerpo, "codigo"))
        "/v1/renovar" -> renovar(checkNotNull(secreto), texto(cuerpo, "nuevo"))
        "/v1/llamadas" -> recibir(checkNotNull(secreto), Recibida(ruta, secreto, cuerpo))
        "/v1/borrar" -> borrar(checkNotNull(secreto))
        else -> RespuestaHttp(200, listas.removeFirstOrNull() ?: sinCambios())
    }

    // La completa en la versión 1, o nada nuevo desde la que se pide.
    private fun sinCambios(): String {
        val desde = recibidas.last().desde
        return lista(version = desde ?: 1, completa = desde == null)
    }

    private fun texto(
        cuerpo: JsonObject?,
        campo: String,
    ) = checkNotNull(cuerpo).getValue(campo).jsonPrimitive.content

    private fun alta(
        secreto: String,
        codigo: String,
    ): RespuestaHttp {
        if (secreto !in secretos) {
            if (!codigos.remove(codigo)) return RespuestaHttp(401)
            secretos[secreto] = false
        }
        return RespuestaHttp(204)
    }

    private fun renovar(
        secreto: String,
        nuevo: String,
    ): RespuestaHttp {
        val retirado = secretos[secreto]
        if (retirado == null || (retirado && nuevo !in secretos)) return RespuestaHttp(401)
        secretos[secreto] = true
        secretos.getOrPut(nuevo) { false }
        return RespuestaHttp(204)
    }

    private fun recibir(
        secreto: String,
        lote: Recibida,
    ): RespuestaHttp {
        val retirado = secretos[secreto] ?: return RespuestaHttp(401)
        val rechazadas = mutableListOf<String>()
        lote.llamadas.forEachIndexed { posicion, llamada ->
            val id = llamada.getValue("id").jsonPrimitive.content
            val guardada = llamadas[id]
            val motivo =
                rechazos[llamada.getValue("numero").jsonPrimitive.content]
                    ?: "RETIRADO".takeIf { guardada == null && retirado }
                    ?: "ID".takeIf { guardada != null && guardada.secreto != secreto }
            if (motivo == null) {
                llamadas[id] = Guardada(secreto, llamada)
            } else {
                rechazadas += """{"posicion":$posicion,"motivo":"$motivo"}"""
            }
        }
        lote.bajas.forEach { if (llamadas[it]?.secreto == secreto) llamadas.remove(it) }
        return RespuestaHttp(200, """{"rechazadas":[${rechazadas.joinToString(",")}]}""")
    }

    private fun borrar(secreto: String): RespuestaHttp {
        llamadas.values.removeAll { it.secreto == secreto }
        secretos.remove(secreto)
        return RespuestaHttp(204)
    }
}

fun lista(
    version: Long,
    completa: Boolean = true,
    avisar: List<String> = emptyList(),
    silenciar: List<String> = emptyList(),
    quitar: List<String> = emptyList(),
): String {
    fun numeros(lista: List<String>) = lista.joinToString(",", "[", "]") { "\"$it\"" }
    return """{"version":$version,"completa":$completa,"avisar":${numeros(avisar)},""" +
        """"silenciar":${numeros(silenciar)},"quitar":${numeros(quitar)}}"""
}
