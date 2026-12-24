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
    fun indicesPorInstanteYPorNumeroNacional() {
        val indices =
            driver.filas("PRAGMA index_list('evento_llamada')") { it.getString(1)!! }.map { indice ->
                driver.filas("PRAGMA index_info('$indice')") { it.getString(2)!! }
            }

        assertEquals(setOf(listOf("instante_ms"), listOf("numero_nacional")), indices.toSet())
    }

    private fun columnas(tabla: String) = driver.filas("PRAGMA table_info('$tabla')") { cursor ->
        listOfNotNull(
            cursor.getString(1),
            cursor.getString(2),
            "obligatoria".takeIf { cursor.getLong(3) == 1L },
            "clave".takeIf { cursor.getLong(5) != 0L },
        ).joinToString(" ")
    }
}
