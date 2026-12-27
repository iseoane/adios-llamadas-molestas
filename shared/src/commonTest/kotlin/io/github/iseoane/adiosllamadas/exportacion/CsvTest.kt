// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.exportacion

import kotlin.test.Test
import kotlin.test.assertEquals

class CsvTest {
    private fun fila(
        numero: String,
        respuesta: String = "",
    ) = FilaExportada("día", "10:14", numero, "Móvil", "Sonó", "Ninguno", respuesta)

    private fun csv(vararg filas: FilaExportada) = buildString { escribirCsv(textosDePrueba.columnas, filas.toList()) }

    // La segunda línea, sin las celdas que no cambian.
    private fun celda(valor: String): String {
        val linea = csv(fila("612 345 678", valor)).split("\r\n")[1]
        return linea.substringAfter("\"Ninguno\";")
    }

    @Test
    fun llevaMarcaUtf8SeparadorPuntoYComaYSaltosDeWindows() {
        val esperado =
            "\uFEFF\"Fecha\";\"Hora\";\"Número\";\"Tipo\";\"Resultado\";\"Modo\";\"Respuesta\"\r\n" +
                "\"día\";\"10:14\";\"612 345 678\";\"Móvil\";\"Sonó\";\"Ninguno\";\"\"\r\n"

        assertEquals(esperado, csv(fila("612 345 678")))
    }

    @Test
    fun sinFilasSoloLlevaLaCabecera() {
        assertEquals(1, csv().trimEnd().split("\r\n").size)
    }

    @Test
    fun doblaLasComillasYConservaSeparadoresYSaltosDentroDeLaCelda() {
        assertEquals("\"dijo \"\"hola\"\"; y\r\nadiós\"", celdaCompleta("dijo \"hola\"; y\r\nadiós"))
    }

    private fun celdaCompleta(valor: String): String {
        val escrito = csv(fila("612 345 678", valor))
        return escrito.substringAfter("\"Ninguno\";").removeSuffix("\r\n")
    }

    @Test
    fun loQueParecerUnaFormulaLlevaApostrofo() {
        listOf("=1+1", "+34911111111", "-2", "@SUM(A1)", "\tx", "\rx").forEach {
            assertEquals("\"'$it\"", celdaCompleta(it), it)
        }
        assertEquals("\"a=1\"", celda("a=1"))
    }

    @Test
    fun unNumeroExtranjeroLlevaApostrofoYConservaSusCifras() {
        val linea = csv(fila("+33123456789")).split("\r\n")[1]

        assertEquals(true, "\"'+33123456789\"" in linea, linea)
    }

    @Test
    fun unNumeroSinGruposNoPierdeCerosNiCifras() {
        val numeros = listOf("0033123456789", "016", "1234567890123456", "1004")
        val lineas = csv(*numeros.map { fila(it) }.toTypedArray()).split("\r\n")

        val escritos = lineas.drop(1).dropLast(1).map { it.split(';')[2] }
        assertEquals(listOf("\"'0033123456789\"", "\"'016\"", "\"'1234567890123456\"", "\"1004\""), escritos)
    }
}
