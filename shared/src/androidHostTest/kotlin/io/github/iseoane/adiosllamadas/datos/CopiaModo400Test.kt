// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import java.io.File
import java.util.concurrent.CountDownLatch
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertNull

@Suppress("TooManyFunctions") // Una función por caso.
class CopiaModo400Test {
    private val carpeta = createTempDirectory().toFile()
    private val fichero = File(carpeta, "modo_400")
    private val copia = CopiaModo400EnFichero(fichero)
    private val driver = driverEnMemoria()
    private val base = crearBaseDatos(driver)
    private val fallosCopia = mutableListOf<Throwable>()

    @AfterTest
    fun borrar() {
        carpeta.deleteRecursively()
    }

    @Test
    fun conCopiaNoSeAbreLaBase() = runBlocking {
        copia.guardar(Modo400.RECHAZAR)

        assertEquals(Modo400.RECHAZAR, conBaseRota().leerModo400())
    }

    @Test
    fun sinCopiaValeLaBaseYSeRellena() = runBlocking {
        guardarEnBase(Modo400.AVISAR)

        assertEquals(Modo400.AVISAR, repositorio().leerModo400())
        assertEquals(Modo400.AVISAR, copia.leer())
    }

    @Test
    fun unaCopiaQueNoSeEntiendeNoVale() = runBlocking {
        guardarEnBase(Modo400.RECHAZAR)

        for (texto in listOf("", "SILEN", "COLGAR")) {
            fichero.writeText(texto)
            assertEquals(Modo400.RECHAZAR, repositorio().leerModo400())
        }
    }

    @Test
    fun unaCopiaQueNoSePuedeLeerNoVale() = runBlocking {
        guardarEnBase(Modo400.RECHAZAR)
        fichero.mkdir()

        assertEquals(Modo400.RECHAZAR, repositorio().leerModo400())
        assertEquals(true, fallosCopia.isNotEmpty())
    }

    @Test
    fun sinCopiaNiBaseNoSeInventaElModo() {
        assertFails { runBlocking { conBaseRota().leerModo400() } }
        assertNull(copia.leer())
    }

    @Test
    fun guardarCambiaLaBaseYLaCopia() = runBlocking {
        val repositorio = repositorio()

        for (modo in Modo400.entries) {
            repositorio.guardarModo400(modo)
            assertEquals(modo to modo, enBase() to copia.leer())
        }
    }

    @Test
    fun mientrasSeGuardaEnLaBaseNoHayCopia() = runBlocking {
        copia.guardar(Modo400.RECHAZAR)
        var copiaAlGuardar = copia.leer()
        val repositorio =
            repositorio(base = {
                copiaAlGuardar = copia.leer()
                base
            })

        repositorio.guardarModo400(Modo400.AVISAR)

        assertNull(copiaAlGuardar)
    }

    @Test
    fun siFallaLaBaseSigueLaCopiaAnterior() {
        copia.guardar(Modo400.RECHAZAR)

        assertFails { runBlocking { conBaseRota().guardarModo400(Modo400.AVISAR) } }
        assertEquals(Modo400.RECHAZAR, copia.leer())
    }

    @Test
    fun siNoSePuedeBorrarLaCopiaNoSeGuardaNada() {
        copia.guardar(Modo400.SILENCIAR)
        val sinBorrar =
            object : CopiaModo400 by copia {
                override fun borrar() = error("disco")
            }

        assertFails { runBlocking { repositorio(sinBorrar).guardarModo400(Modo400.AVISAR) } }
        assertEquals(Modo400.SILENCIAR to Modo400.SILENCIAR, enBase() to copia.leer())
    }

    @Test
    fun siNoSePuedeEscribirLaCopiaSeGuardaYSeLeeLaBase() = runBlocking {
        copia.guardar(Modo400.SILENCIAR)
        val sinEscribir =
            object : CopiaModo400 by copia {
                override fun guardar(valor: Modo400) = error("disco")
            }
        val repositorio = repositorio(sinEscribir)

        repositorio.guardarModo400(Modo400.AVISAR)

        assertNull(copia.leer())
        assertEquals(Modo400.AVISAR, repositorio.leerModo400())
    }

    @Test
    fun rellenarLaCopiaNoPisaUnCambioPosterior() = runBlocking {
        val leyendo = CompletableDeferred<Unit>()
        val seguir = CountDownLatch(1)
        // La primera escritura es la del relleno, con el modo anterior: se retiene hasta pedir el cambio.
        val lenta =
            object : CopiaModo400 by copia {
                override fun guardar(valor: Modo400) {
                    if (leyendo.complete(Unit)) seguir.await()
                    copia.guardar(valor)
                }
            }
        val repositorio = repositorio(lenta)

        val relleno = async(Dispatchers.IO) { repositorio.leerModo400() }
        leyendo.await()
        val cambio = async(Dispatchers.IO) { repositorio.guardarModo400(Modo400.AVISAR) }
        // Tiempo de sobra para que el cambio se adelante, si nada se lo impide.
        Thread.sleep(VENTAJA_MS)
        seguir.countDown()
        relleno.await()
        cambio.await()

        assertEquals(Modo400.AVISAR to Modo400.AVISAR, enBase() to copia.leer())
    }

    @Test
    fun igualarCorrigeLaCopiaYNoLaTocaSiLaBaseFalla() = runBlocking {
        guardarEnBase(Modo400.AVISAR)
        copia.guardar(Modo400.SILENCIAR)

        assertFails { conBaseRota().igualarCopia() }
        assertEquals(Modo400.SILENCIAR, copia.leer())

        repositorio().igualarCopia()
        assertEquals(Modo400.AVISAR, copia.leer())
    }

    private fun repositorio(
        copia: CopiaModo400 = this.copia,
        base: () -> BaseDatos = { this.base },
    ) = RepositorioAjustes(base, Dispatchers.IO, copia, fallosCopia::add)

    private fun conBaseRota() = repositorio(base = { error("base") })

    private fun guardarEnBase(modo: Modo400) = base.ajustesQueries.guardar("modo_400", modo.name)

    private fun enBase() = base.ajustesQueries.leer("modo_400").executeAsOneOrNull()
        ?.let(Modo400::valueOf) ?: Modo400.SILENCIAR

    private companion object {
        const val VENTAJA_MS = 200L
    }
}
