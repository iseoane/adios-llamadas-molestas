// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class RepositorioAjustesTest {
    private val driver = driverEnMemoria()
    private val repositorio =
        RepositorioAjustes({ crearBaseDatos(driver) }, Dispatchers.Unconfined, SinCopia, alFallarCopia = { throw it })

    @Test
    fun sinNadaGuardadoValenLosValoresPorDefecto() = runBlocking {
        comprobar(Modo400.SILENCIAR, avisar = false)
        assertEquals(false, repositorio.leerColaborar())
    }

    @Test
    fun loGuardadoSeLeeYSeSustituye() = runBlocking {
        for (modo in Modo400.entries) {
            repositorio.guardarModo400(modo)
            assertEquals(modo, repositorio.leerModo400())
        }
        repositorio.guardarAvisarDesconocidos(true)
        comprobar(Modo400.AVISAR, avisar = true)

        repositorio.guardarAvisarDesconocidos(false)
        comprobar(Modo400.AVISAR, avisar = false)
    }

    @Test
    fun unValorGuardadoDesconocidoEquivaleAlValorPorDefecto() = runBlocking {
        driver.execute(null, "INSERT INTO ajustes VALUES ('modo_400', 'COLGAR'), ('avisar_desconocidos', 'si')", 0)

        comprobar(Modo400.SILENCIAR, avisar = false)
    }

    private suspend fun comprobar(
        modo: Modo400,
        avisar: Boolean,
    ) {
        assertEquals(modo, repositorio.leerModo400())
        assertEquals(modo, repositorio.modo400.first())
        assertEquals(avisar, repositorio.leerAvisarDesconocidos())
        assertEquals(avisar, repositorio.avisarDesconocidos.first())
    }
}

/** Para probar solo la base. La copia tiene sus pruebas en [CopiaModo400Test]. */
private object SinCopia : CopiaModo400 {
    override fun leer(): Modo400? = null

    override fun guardar(valor: Modo400) = Unit

    override fun borrar() = Unit
}
