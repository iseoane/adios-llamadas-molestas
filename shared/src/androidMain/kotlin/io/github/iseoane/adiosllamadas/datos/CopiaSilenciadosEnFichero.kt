// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import java.io.File

/** Guarda en [fichero] los números silenciados como un objeto JSON, del número a su origen. */
class CopiaSilenciadosEnFichero(
    fichero: File,
) : CopiaEnFichero<Map<String, OrigenSilencio>>(fichero, ::aJson, ::deJson),
    CopiaSilenciados

private val serializador = MapSerializer(String.serializer(), String.serializer())

private fun aJson(silenciados: Map<String, OrigenSilencio>): String {
    val nombres = silenciados.mapValues { it.value.name }
    return Json.encodeToString(serializador, nombres)
}

// Ni un texto que no es JSON ni un origen desconocido sirven: se mira la base.
private fun deJson(texto: String) = try {
    Json.decodeFromString(serializador, texto).mapValues { OrigenSilencio.valueOf(it.value) }
} catch (_: IllegalArgumentException) {
    null
}
