// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.envio

import io.github.iseoane.adiosllamadas.NormalizadorTelefono
import io.github.iseoane.adiosllamadas.TipoNumero
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long

/** La lista de números marcados, entera si es [completa] o solo con lo que ha cambiado. */
class ListaRemota(
    val version: Long,
    val completa: Boolean,
    val avisar: Set<String>,
    val silenciar: Set<String>,
    val quitar: Set<String>,
) {
    companion object {
        /** Muy por encima de lo que cabe en el servidor. */
        private const val MAXIMO_DE_NUMEROS = 200_000

        /** El servidor no admite después, en `desde`, una versión de más de 15 cifras. */
        private const val MAXIMA_VERSION = 999_999_999_999_999

        private val AVISABLES = setOf(TipoNumero.MOVIL, TipoNumero.GEOGRAFICO)
        private val SILENCIABLES = setOf(TipoNumero.MOVIL)

        /**
         * Lee lo que manda el servidor, que no es de fiar. Nulo si hay algo que no debería estar: vale más quedarse
         * con la lista anterior que aplicar una a medias.
         */
        fun deJson(texto: String): ListaRemota? = try {
            Json.parseToJsonElement(texto).jsonObject.aLista().takeIf { it.esValida }
        } catch (_: IllegalArgumentException) {
            null
        } catch (_: NoSuchElementException) {
            null
        }

        private fun JsonObject.aLista() = ListaRemota(
            version = sinComillas("version").long,
            completa = sinComillas("completa").boolean,
            avisar = numeros("avisar"),
            silenciar = numeros("silenciar"),
            quitar = numeros("quitar"),
        )

        private fun JsonObject.sinComillas(campo: String): JsonPrimitive {
            val valor = getValue(campo).jsonPrimitive
            require(!valor.isString) { "Tipo no válido" }
            return valor
        }

        private fun JsonObject.numeros(campo: String): Set<String> {
            val lista =
                getValue(campo).jsonArray.map {
                    it.jsonPrimitive.also { valor -> require(valor.isString) { "Tipo no válido" } }
                }
            val numeros = lista.map { it.content }.toSet()
            require(numeros.size == lista.size) { "Números repetidos" }
            return numeros
        }

        private val ListaRemota.esValida: Boolean
            get() {
                val cuantos = avisar.size + silenciar.size + quitar.size
                val sinRepetir = (avisar + silenciar + quitar).size == cuantos
                return version in 0..MAXIMA_VERSION &&
                    cuantos <= MAXIMO_DE_NUMEROS &&
                    sinRepetir &&
                    !(completa && quitar.isNotEmpty()) &&
                    (avisar + quitar).all { it.esDe(AVISABLES) } &&
                    silenciar.all { it.esDe(SILENCIABLES) }
            }

        private fun String.esDe(tipos: Set<TipoNumero>): Boolean {
            val numero = NormalizadorTelefono.normalizar(this)
            return numero.nacional == this && numero.tipo in tipos
        }
    }
}
