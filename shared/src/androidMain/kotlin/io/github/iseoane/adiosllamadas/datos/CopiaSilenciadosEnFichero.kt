// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import java.io.File

/** Guarda en [fichero] las marcas como un objeto JSON: `{"marcas":{"612345678":"PUBLICIDAD"}}`. */
class CopiaSilenciadosEnFichero(
    fichero: File,
) : CopiaEnFichero<Map<String, MarcaNumero>>(fichero, ::aJson, ::deJson),
    CopiaSilenciados

private const val MARCAS = "marcas"

private val serializador = MapSerializer(String.serializer(), MapSerializer(String.serializer(), String.serializer()))

private fun aJson(marcas: Map<String, MarcaNumero>): String {
    val nombres = marcas.mapValues { it.value.name }
    return Json.encodeToString(serializador, mapOf(MARCAS to nombres))
}

// Ni un texto que no es JSON, ni el formato anterior, ni una marca desconocida sirven: se mira la base.
private fun deJson(texto: String) = try {
    Json.decodeFromString(serializador, texto)[MARCAS]?.mapValues { MarcaNumero.valueOf(it.value) }
} catch (_: IllegalArgumentException) {
    null
}
