// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import kotlin.test.Test
import kotlin.test.assertEquals

class FormatoNumeroTest {
    @Test
    fun elNumeroEspanolVaEnGruposDeTresVengaComoVenga() {
        for (original in listOf("400123456", "+34400123456", "0034 400-123-456")) {
            assertEquals("400 123 456", formatear(original))
        }
    }

    @Test
    fun elInternacionalYElCortoSeEnsenanCompletos() {
        assertEquals("+33123456789", formatear("+33123456789"))
        assertEquals("1004", formatear("1004"))
    }

    @Test
    fun sinNumeroNoHayNadaQueEnsenar() {
        assertEquals(null, formatearNumero(null, null))
    }

    private fun formatear(original: String): String? {
        val numero = NormalizadorTelefono.normalizar(original)
        return formatearNumero(original, numero.nacional)
    }
}
