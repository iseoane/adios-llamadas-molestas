// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.envio

import io.github.iseoane.adiosllamadas.Senal
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

/** Cuánto se habló. Es lo único que se envía de la duración. */
enum class ConversacionCompartida {
    /** Menos de lo que cuenta como contestada, o sin medir. */
    NINGUNA,
    CORTA,
    LARGA,
}

/** Cada cosa que «Qué se comparte» cuenta a la persona, con los [campos] de [LlamadaCompartida.aJson] que explica. */
enum class DatoCompartido(
    val campos: Set<String>,
) {
    NUMERO_Y_HORA(setOf("numero", "hora", "orden")),
    COMO_FUE(setOf("resultado", "conversacion", "timbre_s")),
    SOSPECHA(setOf("respuesta", "puntuacion", "senales")),
}

/**
 * Todo lo que sale del móvil sobre una llamada. La forma exacta está en `contrato/README.md`.
 *
 * [hora] es el principio de la hora, en UTC (`2026-12-20T10`), y [orden] el puesto de la llamada dentro de
 * ella. Son nulos los datos que no hay o que no se cuentan.
 */
data class LlamadaCompartida(
    val id: String,
    val numero: String,
    val hora: String,
    val orden: Int,
    val resultado: ResultadoLlamada,
    val conversacion: ConversacionCompartida,
    val timbreSegundos: Int?,
    val respuesta: Respuesta?,
    val puntuacion: Int?,
    val senales: Set<Senal>,
) {
    /** Lo que falta se omite: el servidor no admite `null`. */
    fun aJson(): JsonObject = buildJsonObject {
        put("id", id)
        put("numero", numero)
        put("hora", hora)
        put("orden", orden)
        put("resultado", resultado.name)
        put("conversacion", conversacion.name)
        timbreSegundos?.let { put("timbre_s", it) }
        respuesta?.let { put("respuesta", it.name) }
        puntuacion?.let { put("puntuacion", it) }
        putJsonArray("senales") { senales.sorted().forEach { add(it.name) } }
    }

    companion object {
        /** Las respuestas que se envían. Las demás no salen nunca del móvil. */
        val RESPUESTAS = setOf(Respuesta.PUBLICIDAD, Respuesta.ESTAFA)

        /** Las señales que se envían: todas menos las que cuentan que la persona habló o devolvió la llamada. */
        val SENALES = Senal.entries.toSet() - Senal.DEVOLUCION_SIN_EXITO - Senal.CONVERSACION_REAL

        /** Lee lo que escribió [aJson]. */
        fun deJson(texto: String): LlamadaCompartida {
            val json = Json.parseToJsonElement(texto).jsonObject

            fun texto(campo: String) = json.getValue(campo).jsonPrimitive.content

            return LlamadaCompartida(
                id = texto("id"),
                numero = texto("numero"),
                hora = texto("hora"),
                orden = json.getValue("orden").jsonPrimitive.int,
                resultado = ResultadoLlamada.valueOf(texto("resultado")),
                conversacion = ConversacionCompartida.valueOf(texto("conversacion")),
                timbreSegundos = json["timbre_s"]?.jsonPrimitive?.int,
                respuesta = json["respuesta"]?.jsonPrimitive?.content?.let(Respuesta::valueOf),
                puntuacion = json["puntuacion"]?.jsonPrimitive?.int,
                senales = json.getValue("senales").jsonArray.map { Senal.valueOf(it.jsonPrimitive.content) }.toSet(),
            )
        }
    }
}

/** El cuerpo de un envío con [llamadas] nuevas o corregidas y los identificadores de las que hay que borrar. */
fun cuerpoDelLote(
    llamadas: List<LlamadaCompartida>,
    bajas: List<String>,
): JsonObject = buildJsonObject {
    putJsonArray("llamadas") { llamadas.forEach { add(it.aJson()) } }
    putJsonArray("bajas") { bajas.forEach { add(it) } }
}
