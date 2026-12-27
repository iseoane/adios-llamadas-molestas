// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import kotlin.test.Test
import kotlin.test.assertEquals

class MarcaMovilTest {
    @Test
    fun reconoceCadaMarcaSinDistinguirMayusculas() {
        val casos =
            mapOf(
                "samsung" to MarcaMovil.SAMSUNG,
                "Xiaomi" to MarcaMovil.XIAOMI,
                "Redmi" to MarcaMovil.XIAOMI,
                "POCO" to MarcaMovil.XIAOMI,
                "OPPO" to MarcaMovil.OPPO,
                "realme" to MarcaMovil.OPPO,
                "OnePlus" to MarcaMovil.OPPO,
                "motorola" to MarcaMovil.MOTOROLA,
                "HONOR" to MarcaMovil.HONOR,
            )
        casos.forEach { (nombre, marca) ->
            listOf(nombre, nombre.lowercase(), nombre.uppercase()).forEach {
                assertEquals(marca, MarcaMovil.de(fabricante = it, marca = it), it)
            }
        }
    }

    @Test
    fun laMarcaMandaSobreElFabricante() {
        assertEquals(MarcaMovil.HONOR, MarcaMovil.de(fabricante = "HUAWEI", marca = "HONOR"))
        assertEquals(MarcaMovil.XIAOMI, MarcaMovil.de(fabricante = "Xiaomi", marca = "POCO"))
    }

    @Test
    fun conUnaMarcaQueNoConoceMiraElFabricante() {
        assertEquals(MarcaMovil.SAMSUNG, MarcaMovil.de(fabricante = "samsung", marca = "otra"))
    }

    @Test
    fun unMovilDesconocidoLlevaLosPasosGenerales() {
        assertEquals(MarcaMovil.OTRA, MarcaMovil.de(fabricante = "Google", marca = "google"))
        assertEquals(MarcaMovil.OTRA, MarcaMovil.de(fabricante = "", marca = ""))
    }
}
