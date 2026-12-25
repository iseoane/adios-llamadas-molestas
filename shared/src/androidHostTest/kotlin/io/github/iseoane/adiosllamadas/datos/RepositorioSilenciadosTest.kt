// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertNull

@Suppress("TooManyFunctions") // Una función por caso.
class RepositorioSilenciadosTest {
    private val carpeta = createTempDirectory().toFile()
    private val fichero = File(carpeta, "numeros_silenciados")
    private val copia = CopiaSilenciadosEnFichero(fichero)
    private val driver = driverEnMemoria()
    private val base = crearBaseDatos(driver)
    private val fallosCopia = mutableListOf<Throwable>()

    @AfterTest
    fun borrar() {
        carpeta.deleteRecursively()
    }

    @Test
    fun silenciarGuardaElOrigenEnLaBaseYEnLaCopia() = runBlocking {
        val repositorio = repositorio()

        repositorio.silenciar("612345678", OrigenSilencio.MANUAL, desdeMs = 1)
        repositorio.silenciar("600000000", OrigenSilencio.MARCADO, desdeMs = 2)

        val esperados = mapOf("600000000" to OrigenSilencio.MARCADO, "612345678" to OrigenSilencio.MANUAL)
        assertEquals(esperados, repositorio.activos.first())
        assertEquals(esperados, copia.leer())
        assertEquals(esperados, conBaseRota().leer())
    }

    @Test
    fun alDejarDeSilenciarSaleDeLaListaHastaQueSePidaDeNuevo() = runBlocking {
        val repositorio = repositorio()
        repositorio.silenciar("612345678", OrigenSilencio.MANUAL, desdeMs = 1)

        repositorio.dejarDeSilenciar("612345678")
        repositorio.igualarCopia()

        assertEquals(emptyMap(), repositorio.leer())
        assertEquals(emptyMap(), copia.leer())
        assertEquals(listOf(0L), driver.filas("SELECT activo FROM numero_silenciado") { it.getLong(0) })

        repositorio.silenciar("612345678", OrigenSilencio.MANUAL, desdeMs = 2)
        assertEquals(setOf("612345678"), copia.leer()?.keys)
    }

    @Test
    fun noSilenciaUn400NiUnNumeroQueNoEsNacional() = runBlocking {
        val repositorio = repositorio()

        for (numero in listOf("400123456", "+33123456789", "+34612345678", "123", "")) {
            assertEquals(false, repositorio.silenciar(numero, OrigenSilencio.MANUAL, desdeMs = 1), numero)
        }

        assertEquals(emptyMap(), repositorio.leer())
    }

    @Test
    fun mientrasSeCambiaLaBaseNoHayCopia() = runBlocking {
        copia.guardar(emptyMap())
        var copiaAlCambiar = copia.leer()
        val repositorio =
            repositorio(base = {
                copiaAlCambiar = copia.leer()
                base
            })

        repositorio.silenciar("612345678", OrigenSilencio.MANUAL, desdeMs = 1)

        assertNull(copiaAlCambiar)
    }

    @Test
    fun siFallaLaBaseSigueLaCopiaAnterior() {
        val anterior = mapOf("612345678" to OrigenSilencio.MANUAL)
        copia.guardar(anterior)

        assertFails { runBlocking { conBaseRota().dejarDeSilenciar("612345678") } }
        assertEquals(anterior, copia.leer())
    }

    @Test
    fun siNoSePuedeBorrarLaCopiaNoSeCambiaNada() = runBlocking {
        repositorio().silenciar("612345678", OrigenSilencio.MANUAL, desdeMs = 1)
        val sinBorrar =
            object : CopiaSilenciados by copia {
                override fun borrar() = error("disco")
            }

        assertFails { repositorio(sinBorrar).dejarDeSilenciar("612345678") }

        assertEquals(setOf("612345678"), enBase())
        assertEquals(setOf("612345678"), copia.leer()?.keys)
    }

    @Test
    fun unCorteAntesDeEscribirLaCopiaNoDejaUnaAntigua() = runBlocking {
        repositorio().silenciar("612345678", OrigenSilencio.MANUAL, desdeMs = 1)
        val sinEscribir =
            object : CopiaSilenciados by copia {
                override fun guardar(valor: Map<String, OrigenSilencio>) = error("disco")
            }

        repositorio(sinEscribir).dejarDeSilenciar("612345678")

        assertNull(copia.leer())
        assertEquals(emptyMap(), repositorio().leer())
    }

    @Test
    fun unaCopiaQueNoSeEntiendeNoVale() = runBlocking {
        repositorio().silenciar("612345678", OrigenSilencio.MANUAL, desdeMs = 1)

        for (texto in listOf("", "{", "{\"612345678\":\"OTRO\"}", "MANUAL")) {
            fichero.writeText(texto)
            assertNull(repositorio().leerCopia(), texto)
            assertEquals(setOf("612345678"), repositorio().leer().keys, texto)
        }
    }

    @Test
    fun igualarCorrigeUnaCopiaQueContradiceALaBase() = runBlocking {
        copia.guardar(mapOf("612345678" to OrigenSilencio.MANUAL))

        repositorio().igualarCopia()

        assertEquals(emptyMap(), copia.leer())
    }

    private fun repositorio(
        copia: CopiaSilenciados = this.copia,
        base: () -> BaseDatos = { this.base },
    ) = RepositorioSilenciados(base, Dispatchers.IO, copia, fallosCopia::add)

    private fun conBaseRota() = repositorio(base = { error("base") })

    private fun enBase() = base.numeroSilenciadoQueries.activos().executeAsList()
        .map { it.numero_nacional }.toSet()
}
