// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.test.platform.app.InstrumentationRegistry
import io.github.iseoane.adiosllamadas.datos.CopiaModo400EnFichero
import io.github.iseoane.adiosllamadas.datos.CopiaSilenciadosEnFichero
import io.github.iseoane.adiosllamadas.datos.MarcaNumero
import io.github.iseoane.adiosllamadas.datos.Modo400
import io.github.iseoane.adiosllamadas.datos.RepositorioAjustes
import io.github.iseoane.adiosllamadas.datos.RepositorioSilenciados
import io.github.iseoane.adiosllamadas.datos.crearBaseDatos
import io.github.iseoane.adiosllamadas.datos.crearDriver
import io.github.iseoane.adiosllamadas.ui.esperarHasta
import io.github.iseoane.adiosllamadas.ui.llamadas.CopiaQueNoSeBorra
import io.github.iseoane.adiosllamadas.ui.llamadas.Lectura
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import java.util.concurrent.atomic.AtomicInteger

private const val RETRASO_MS = 500L
private const val ESPERA_MS = 1_500L
private const val NUMERO = "612345678"
private const val OTRO_NUMERO = "600000000"

class ModeloAjustesTest {
    private val instrumentacion = InstrumentationRegistry.getInstrumentation()
    private val driver = crearDriver(instrumentacion.targetContext)
    private val copia = CopiaModo400EnFichero(File(instrumentacion.targetContext.filesDir, "modo_400"))
    private val baseDatos = crearBaseDatos(driver)
    private val repositorio = RepositorioAjustes({ baseDatos }, Dispatchers.IO, copia) { throw it }
    private val copiaSilenciados =
        CopiaSilenciadosEnFichero(File(instrumentacion.targetContext.filesDir, "numeros_silenciados"))
    private val silenciados = RepositorioSilenciados({ baseDatos }, Dispatchers.IO, copiaSilenciados) { throw it }

    // Se cancelan antes de cerrar la base, que siguen leyendo un rato después de dejar de mirarlos.
    private val modelos = mutableListOf<ViewModel>()

    @After
    fun cerrar() {
        modelos.forEach { it.viewModelScope.cancel() }
        runBlocking {
            repositorio.guardarModo400(Modo400.SILENCIAR)
            silenciados.dejarDeSilenciar(NUMERO)
            silenciados.dejarDeSilenciar(OTRO_NUMERO)
        }
        driver.close()
    }

    @Test
    fun siElPrimerCambioSeRetrasaGanaElUltimo() {
        val pedidos = AtomicInteger()
        val modelo =
            modelo {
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
            modelo {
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

    @Test
    fun olvidarUnFalloNoBorraElDelOtroNiImpideAnotarOtro() {
        val modelo = modelo { error("no se puede guardar") }
        instrumentacion.runOnMainSync {
            modelo.avisarDeDesconocidos(true)
            modelo.elegirModo(Modo400.RECHAZAR)
        }
        esperarHasta { modelo.sinGuardar.size == 2 }

        instrumentacion.runOnMainSync { modelo.olvidarFallo(Ajuste.MODO_400) }
        assertEquals(setOf(Ajuste.AVISAR_DESCONOCIDOS), modelo.sinGuardar)

        instrumentacion.runOnMainSync { modelo.elegirModo(Modo400.RECHAZAR) }
        esperarHasta { Ajuste.MODO_400 in modelo.sinGuardar }
    }

    @Test
    fun dejarDeSilenciarSacaDeLaListaSoloEseNumero() {
        silenciarLosDos()
        val modelo = modelo()
        esperarLista(modelo) { NUMERO in it && OTRO_NUMERO in it }

        instrumentacion.runOnMainSync { modelo.dejarDeSilenciar(NUMERO) }
        esperarLista(modelo) { NUMERO !in it && OTRO_NUMERO in it }

        // Es lo que lee el filtro en la siguiente llamada. La copia se rehace después de cambiar la base, que es
        // lo que mira la lista, y mientras tanto no hay copia.
        esperarHasta { copiaSilenciados.leer() != null }
        assertEquals(setOf(OTRO_NUMERO), copiaSilenciados.leer()?.keys)
    }

    @Test
    fun siNoSePuedeDejarDeSilenciarElNumeroSigueEnLaListaYSeAnota() {
        silenciarLosDos()
        val sinEscritura = RepositorioSilenciados({ baseDatos }, Dispatchers.IO, CopiaQueNoSeBorra) {}
        val modelo = modelo(silenciados = sinEscritura)

        instrumentacion.runOnMainSync { modelo.dejarDeSilenciar(NUMERO) }
        esperarHasta { NUMERO in modelo.sinDejarDeSilenciar }

        esperarLista(modelo) { NUMERO in it }

        instrumentacion.runOnMainSync { modelo.olvidarFallosDeSilenciados() }
        assertEquals(emptySet<String>(), modelo.sinDejarDeSilenciar)
    }

    private fun modelo(
        silenciados: RepositorioSilenciados = this.silenciados,
        ajustes: () -> RepositorioAjustes = { repositorio },
    ) = ModeloAjustes(ajustes, { silenciados }).also { modelos += it }

    private fun silenciarLosDos() = runBlocking {
        silenciados.silenciar(NUMERO, 1)
        silenciados.silenciar(OTRO_NUMERO, 2)
    }

    private fun esperarLista(
        modelo: ModeloAjustes,
        condicion: (Set<String>) -> Boolean,
    ) = runBlocking {
        withTimeout(ESPERA_MS) {
            modelo.numerosSilenciados.filterIsInstance<Lectura.Hecha<Map<String, MarcaNumero>>>()
                .first { condicion(it.valor.keys) }
        }
    }
}
