// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EsquemaTest {
    private val driver = driverEnMemoria()

    @Test
    fun columnasDeEventoLlamada() {
        assertEquals(
            listOf(
                "id INTEGER obligatoria clave",
                "numero_original TEXT",
                "numero_nacional TEXT",
                "tipo_numero TEXT obligatoria",
                "direccion TEXT obligatoria",
                "instante_ms INTEGER obligatoria",
                "timbre_ms INTEGER",
                "resultado TEXT obligatoria",
                "modo_aplicado TEXT obligatoria",
                "puntuacion INTEGER obligatoria",
                "categoria TEXT obligatoria",
                "motivos TEXT obligatoria",
                "duracion_ms INTEGER",
                "resultado_saliente TEXT",
                "notificacion_pregunta INTEGER obligatoria",
                "nivel_aviso TEXT obligatoria",
                "senales TEXT obligatoria",
            ),
            columnas("evento_llamada"),
        )
        val creacion = driver.filas("SELECT sql FROM sqlite_master WHERE name = 'evento_llamada'") { it.getString(0)!! }
        assertTrue("PRIMARY KEY AUTOINCREMENT" in creacion.single())
    }

    @Test
    fun columnasDeAjustes() {
        assertEquals(listOf("clave TEXT obligatoria clave", "valor TEXT obligatoria"), columnas("ajustes"))
    }

    @Test
    fun columnasDeEtiquetaUsuario() {
        assertEquals(
            listOf(
                "id INTEGER obligatoria clave",
                "evento_id INTEGER obligatoria",
                "numero_nacional TEXT",
                "respuesta TEXT obligatoria",
                "instante_llamada_ms INTEGER obligatoria",
                "instante_respuesta_ms INTEGER obligatoria",
                "solo_local INTEGER obligatoria",
                "enviada INTEGER obligatoria",
            ),
            columnas("etiqueta_usuario"),
        )
    }

    @Test
    fun columnasDeNumeroSilenciado() {
        assertEquals(
            listOf(
                "numero_nacional TEXT obligatoria clave",
                "origen TEXT obligatoria",
                "etiqueta_id INTEGER",
                "desde_ms INTEGER obligatoria",
                "activo INTEGER obligatoria",
            ),
            columnas("numero_silenciado"),
        )
    }

    @Test
    fun indicesDelHistorialYDeLasRespuestas() {
        assertEquals(setOf(listOf("instante_ms"), listOf("numero_nacional")), indices("evento_llamada"))
        assertEquals(setOf(listOf("evento_id"), listOf("numero_nacional")), indices("etiqueta_usuario"))
    }

    private fun indices(tabla: String) = driver
        .filas("PRAGMA index_list('$tabla')") { it.getString(1)!! }
        .map { indice -> driver.filas("PRAGMA index_info('$indice')") { it.getString(2)!! } }
        .toSet()

    private fun columnas(tabla: String) = driver.filas("PRAGMA table_info('$tabla')") { cursor ->
        listOfNotNull(
            cursor.getString(1),
            cursor.getString(2),
            "obligatoria".takeIf { cursor.getLong(3) == 1L },
            "clave".takeIf { cursor.getLong(5) != 0L },
        ).joinToString(" ")
    }
}
