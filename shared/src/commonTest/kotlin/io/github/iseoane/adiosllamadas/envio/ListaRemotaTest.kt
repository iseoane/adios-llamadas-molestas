// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.envio

import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ListaRemotaTest {
    private val valida =
        """{"version":12,"completa":false,"avisar":["912345678"],"silenciar":["612345678"],"quitar":["600000001"]}"""

    @Test
    fun laDelContratoSeLee() {
        assertNotNull(ListaRemota.deJson(valida))
    }

    @Test
    fun laVersionMasAltaEsLaQueElServidorAdmiteDespues() {
        assertNotNull(ListaRemota.deJson(valida.replace(":12,", ":999999999999999,")))
        assertNull(ListaRemota.deJson(valida.replace(":12,", ":1000000000000000,")))
    }

    @Test
    fun conAlgoQueNoDeberiaEstarSeDescartaEntera() {
        val cambios =
            mapOf(
                "sin versión" to valida.replace("\"version\":12,", ""),
                "sin lista" to valida.replace(",\"quitar\":[\"600000001\"]", ""),
                "versión de texto" to valida.replace(":12,", ":\"12\","),
                "versión negativa" to valida.replace(":12,", ":-1,"),
                "completa de texto" to valida.replace(":false,", ":\"false\","),
                "completa con bajas" to valida.replace(":false,", ":true,"),
                "número sin comillas" to valida.replace("\"912345678\"", "912345678"),
                "con prefijo" to valida.replace("912345678", "+34912345678"),
                "no es un número" to valida.replace("912345678", "hola"),
                "repetido" to valida.replace("\"912345678\"", "\"912345678\",\"912345678\""),
                "en dos listas" to valida.replace("600000001", "612345678"),
                "fijo para silenciar" to valida.replace("[\"612345678\"]", "[\"910000001\"]"),
                "un 400" to valida.replace("912345678", "400123456"),
                "un 900" to valida.replace("912345678", "900123456"),
                "no es un objeto" to "[]",
                "cortada" to valida.dropLast(1),
            )
        for ((caso, texto) in cambios) assertNull(ListaRemota.deJson(texto), caso)
    }
}
