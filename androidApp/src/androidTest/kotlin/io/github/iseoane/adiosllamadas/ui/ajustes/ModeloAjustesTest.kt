// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import androidx.test.platform.app.InstrumentationRegistry
import io.github.iseoane.adiosllamadas.datos.CopiaModo400EnFichero
import io.github.iseoane.adiosllamadas.datos.Modo400
import io.github.iseoane.adiosllamadas.datos.RepositorioAjustes
import io.github.iseoane.adiosllamadas.datos.crearBaseDatos
import io.github.iseoane.adiosllamadas.datos.crearDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import java.util.concurrent.atomic.AtomicInteger

private const val RETRASO_MS = 500L
private const val ESPERA_MS = 1_500L

class ModeloAjustesTest {
    private val instrumentacion = InstrumentationRegistry.getInstrumentation()
    private val driver = crearDriver(instrumentacion.targetContext)
    private val copia = CopiaModo400EnFichero(File(instrumentacion.targetContext.filesDir, "modo_400"))
    private val repositorio = RepositorioAjustes({ crearBaseDatos(driver) }, Dispatchers.IO, copia) { throw it }

    @After
    fun cerrar() {
        runBlocking { repositorio.guardarModo400(Modo400.SILENCIAR) }
        driver.close()
    }

    @Test
    fun siElPrimerCambioSeRetrasaGanaElUltimo() {
        val pedidos = AtomicInteger()
        val modelo =
            ModeloAjustes {
                if (pedidos.getAndIncrement() == 0) Thread.sleep(RETRASO_MS)
                repositorio
            }

        instrumentacion.runOnMainSync {
            modelo.elegirModo(Modo400.RECHAZAR)
            modelo.elegirModo(Modo400.AVISAR)
        }
        Thread.sleep(ESPERA_MS)

        assertEquals(Modo400.AVISAR, runBlocking { repositorio.leerModo400() })
    }

    @Test
    fun guardarUnAjusteNoBorraElFalloDelOtro() {
        val pedidos = AtomicInteger()
        val modelo =
            ModeloAjustes {
                check(pedidos.getAndIncrement() != 0)
                repositorio
            }

        instrumentacion.runOnMainSync {
            modelo.avisarDeDesconocidos(true)
            modelo.elegirModo(Modo400.RECHAZAR)
        }
        Thread.sleep(ESPERA_MS)

        assertEquals(setOf(Ajuste.AVISAR_DESCONOCIDOS), modelo.sinGuardar)
    }
}
