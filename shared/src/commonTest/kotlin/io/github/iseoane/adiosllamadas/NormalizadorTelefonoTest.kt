// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import kotlin.test.Test
import kotlin.test.assertEquals

class NormalizadorTelefonoTest {
    private val espanoles =
        mapOf(
            TipoNumero.COMERCIAL_400 to listOf("400123456", "400000000"),
            TipoNumero.MOVIL to listOf("612345678", "711234567", "721234567", "731234567", "741234567"),
            TipoNumero.GRATUITO to listOf("800123456", "900123456"),
            TipoNumero.TARIFA_ESPECIAL to listOf("803123456", "807123456", "901123456", "902123456", "905123456"),
            TipoNumero.GEOGRAFICO to listOf("812345678", "881234567", "912345678", "981234567"),
        )

    @Test
    fun clasificaCadaTipoConYSinPrefijoYConSeparadores() {
        espanoles.forEach { (tipo, numeros) ->
            numeros.forEach { numero ->
                val esperado = NumeroNormalizado(numero, "+34$numero", tipo)
                variantes(numero).forEach { comprobar(it, esperado) }
            }
        }
    }

    @Test
    fun lasEntradasNulasOVaciasSonOcultas() {
        listOf(null, "", "   ", "\u00A0", " - . ( ) ").forEach {
            comprobar(it, NumeroNormalizado(null, null, TipoNumero.OCULTO))
        }
    }

    @Test
    fun loQueNoEsUnNumeroReconocidoEsDesconocido() {
        val nacionales =
            listOf("512345678", "701234567", "751234567", "100000000", "341234567", "112", "1004") +
                // Vecinos del prefijo 400.
                listOf("401234567", "410123456", "499123456")
        val entradas =
            nacionales.flatMap(::variantes) +
                listOf(
                    // Otra longitud.
                    "40012345",
                    "4001234567",
                    "+3440012345",
                    "+344001234567",
                    "00344001234567",
                    "+34",
                    "0034",
                    "3440012345",
                    // Prefijos incompletos o repetidos.
                    "+",
                    "00",
                    "++34400123456",
                    "34+400123456",
                    // Letras, otros signos y dígitos no ASCII.
                    "abc",
                    "40012345a",
                    "+34 400 123 45X",
                    "+44abc",
                    "*400123456",
                    "400123456#",
                    "４００１２３４５６",
                    "٤٠٠١٢٣٤٥٦",
                    "+４４２０７９４６００１８",
                )
        entradas.forEach { comprobar(it, NumeroNormalizado(null, null, TipoNumero.DESCONOCIDO)) }
    }

    @Test
    fun losNumerosDeOtrosPaisesConservanElNumeroCompleto() {
        val casos =
            mapOf(
                "+442079460018" to "+442079460018",
                "00442079460018" to "+442079460018",
                "+44 (20) 7946-0018" to "+442079460018",
                "00 44.20.7946.0018" to "+442079460018",
                "+12025550123" to "+12025550123",
                // Un número extranjero que contiene un 400 no es un 400 español.
                "+33400123456" to "+33400123456",
            )
        casos.forEach { (entrada, e164) ->
            comprobar(entrada, NumeroNormalizado(null, e164, TipoNumero.INTERNACIONAL))
        }
    }

    private fun variantes(numero: String): List<String> {
        val grupos = numero.chunked(3)
        val conPrefijo = listOf("", "+34", "0034").map { it + numero }
        // El 34 sin «+» ni «00» solo es prefijo delante de un número de 9 dígitos.
        val sinMas = if (numero.length == 9) listOf("34$numero") else emptyList()
        val separados =
            listOf(" ", "\u00A0", "\u202F", "-", ".").map { grupos.joinToString(it) } +
                listOf(
                    "+34 ${grupos.joinToString(" ")}",
                    "(+34) ${grupos.joinToString("-")}",
                    "00 34 ${grupos.joinToString(".")}",
                    "(${grupos.first()}) ${grupos.drop(1).joinToString(" ")}",
                )
        return conPrefijo + sinMas + separados
    }

    private fun comprobar(
        entrada: String?,
        esperado: NumeroNormalizado,
    ) = assertEquals(esperado, NormalizadorTelefono.normalizar(entrada), "entrada: «$entrada»")
}
