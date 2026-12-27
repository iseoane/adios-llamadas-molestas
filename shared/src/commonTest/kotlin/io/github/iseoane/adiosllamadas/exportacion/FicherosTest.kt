// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.exportacion

import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals

private const val AHORA = 10_000_000L
private const val UNA_HORA = 3_600_000L

class FicherosTest {
    private fun fichero(
        nombre: String,
        hace: Long,
    ) = FicheroExportado(nombre, AHORA - hace)

    @Test
    fun seConservaSoloElUltimoRecienCompartido() {
        val ficheros = listOf(fichero("a.csv", 500_000), fichero("b.pdf", 1_000), fichero("c.csv", 2_000_000))

        assertEquals(listOf("a.csv", "c.csv"), sobrantes(ficheros, AHORA))
    }

    @Test
    fun pasadaUnaHoraSeBorraTambienElUltimo() {
        val justo = listOf(fichero("a.csv", UNA_HORA - 1))

        assertEquals(emptyList(), sobrantes(justo, AHORA))
        assertEquals(listOf("a.csv"), sobrantes(listOf(fichero("a.csv", UNA_HORA)), AHORA))
    }

    @Test
    fun unoAMediasSeBorraSiempreYNoOcupaElSitioDelCompartido() {
        val ficheros = listOf(fichero("a.csv", 1_000), fichero("b.pdf.parcial", 10))

        assertEquals(listOf("b.pdf.parcial"), sobrantes(ficheros, AHORA))
    }

    @Test
    fun elNombreNoLlevaDatosPersonalesYCambiaEnCadaExportacion() {
        val momento = LocalDateTime(2026, 12, 6, 9, 5, 3, 7_000_000)

        assertEquals("llamadas-2026-12-06-090503-7.csv", nombreDeFichero(FormatoExportacion.CSV, momento))
    }
}
