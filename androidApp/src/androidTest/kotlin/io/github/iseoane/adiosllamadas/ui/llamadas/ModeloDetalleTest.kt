// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.compose.runtime.snapshotFlow
import androidx.test.platform.app.InstrumentationRegistry
import io.github.iseoane.adiosllamadas.datos.CopiaSilenciados
import io.github.iseoane.adiosllamadas.datos.CopiaSilenciadosEnFichero
import io.github.iseoane.adiosllamadas.datos.OrigenSilencio
import io.github.iseoane.adiosllamadas.datos.RepositorioLlamadas
import io.github.iseoane.adiosllamadas.datos.RepositorioSilenciados
import io.github.iseoane.adiosllamadas.datos.crearBaseDatos
import io.github.iseoane.adiosllamadas.datos.crearDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

private const val PLAZO_MS = 5_000L
private const val NUMERO = "612345678"

class ModeloDetalleTest {
    private val instrumentacion = InstrumentationRegistry.getInstrumentation()
    private val driver = crearDriver(instrumentacion.targetContext)
    private val baseDatos = crearBaseDatos(driver)
    private val copia =
        CopiaSilenciadosEnFichero(File(instrumentacion.targetContext.filesDir, "numeros_silenciados"))
    private val silenciados = RepositorioSilenciados({ baseDatos }, Dispatchers.IO, copia) { throw it }
    private val llamadas = RepositorioLlamadas(baseDatos, Dispatchers.IO)
    private val primera = guardar("2026-12-18T01:05:00")
    private val segunda = guardar("2026-12-19T01:05:00")

    private fun guardar(momento: String) = runBlocking { llamadas.guardar(desconocida(0, momento).datos) }

    private fun modelo(
        id: Long,
        repositorio: () -> RepositorioSilenciados = { silenciados },
    ) = ModeloDetalle({ llamadas }, repositorio, flowOf(CALENDARIO), id)

    private fun esperar(
        modelo: ModeloDetalle,
        silenciado: Boolean,
    ) = runBlocking {
        withTimeout(PLAZO_MS) {
            modelo.estado.filterIsInstance<EstadoDetalle.Cargado>().first { it.silenciado == silenciado }
        }
    }

    @After
    fun cerrar() {
        runBlocking { silenciados.dejarDeSilenciar(NUMERO) }
        driver.close()
    }

    @Test
    fun elSilencioSeGuardaYSeVeEnLasDemasLlamadasDelNumero() {
        val modelo = modelo(primera)
        esperar(modelo, silenciado = false)

        instrumentacion.runOnMainSync { modelo.cambiarSilencio(NUMERO, true) }
        esperar(modelo, silenciado = true)
        esperar(modelo(segunda), silenciado = true)

        instrumentacion.runOnMainSync { modelo.cambiarSilencio(NUMERO, false) }
        esperar(modelo, silenciado = false)
        esperar(modelo(segunda), silenciado = false)
        assertEquals(emptyMap<String, Any>(), runBlocking { silenciados.leer() })
    }

    @Test
    fun siNoSePuedeGuardarSigueLoGuardadoYLoDice() {
        // Lee bien, pero su copia no se puede borrar, así que no guarda nada.
        val sinEscritura =
            RepositorioSilenciados({ baseDatos }, Dispatchers.IO, CopiaQueNoSeBorra) {}
        val modelo = modelo(primera) { sinEscritura }
        esperar(modelo, silenciado = false)

        instrumentacion.runOnMainSync { modelo.cambiarSilencio(NUMERO, true) }
        runBlocking { withTimeout(PLAZO_MS) { snapshotFlow { modelo.sinGuardar }.first { it } } }

        esperar(modelo, silenciado = false)
    }
}

internal object CopiaQueNoSeBorra : CopiaSilenciados {
    override fun leer(): Map<String, OrigenSilencio>? = null

    override fun guardar(valor: Map<String, OrigenSilencio>) = Unit

    override fun borrar() = error("no se puede borrar")
}
