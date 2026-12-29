// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import app.cash.sqldelight.ColumnAdapter
import app.cash.sqldelight.EnumColumnAdapter
import app.cash.sqldelight.db.SqlDriver
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

/** Nombre del fichero de la base en el móvil. */
const val NOMBRE_BASE_DATOS = "adios-llamadas.db"

fun crearBaseDatos(driver: SqlDriver): BaseDatos = BaseDatos(
    driver = driver,
    evento_llamadaAdapter =
    Evento_llamada.Adapter(
        tipo_numeroAdapter = EnumColumnAdapter(),
        direccionAdapter = EnumColumnAdapter(),
        resultadoAdapter = EnumColumnAdapter(),
        modo_aplicadoAdapter = EnumColumnAdapter(),
        categoriaAdapter = EnumColumnAdapter(),
        motivosAdapter = AdaptadorMotivos,
        resultado_salienteAdapter = EnumColumnAdapter(),
        nivel_avisoAdapter = EnumColumnAdapter(),
    ),
    etiqueta_usuarioAdapter = Etiqueta_usuario.Adapter(respuestaAdapter = EnumColumnAdapter()),
    numero_silenciadoAdapter = Numero_silenciado.Adapter(origenAdapter = EnumColumnAdapter()),
)

/** Guarda los motivos como una lista JSON. */
private object AdaptadorMotivos : ColumnAdapter<List<String>, String> {
    private val serializador = ListSerializer(String.serializer())

    // Un valor dañado deja la llamada sin motivos, en lugar de impedir que se lea el historial.
    override fun decode(databaseValue: String): List<String> = try {
        Json.decodeFromString(serializador, databaseValue)
    } catch (_: SerializationException) {
        emptyList()
    }

    override fun encode(value: List<String>): String = Json.encodeToString(serializador, value)
}
