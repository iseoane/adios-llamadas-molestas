// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.envio

import android.net.ConnectivityManager
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.WorkManager
import io.github.iseoane.adiosllamadas.AplicacionAdiosLlamadas
import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.TipoNumero
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.Direccion
import io.github.iseoane.adiosllamadas.datos.ModoAplicado
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import io.github.iseoane.adiosllamadas.datos.ResultadoRespuesta
import io.github.iseoane.adiosllamadas.datos.crearBaseDatos
import io.github.iseoane.adiosllamadas.datos.crearDriver
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val CODIGO = "K7QM2XPA"
private const val MOVIL = "612345678"
private const val MOVIL_SIN_SERVIDOR = "600000001"
private const val MARCADO_POR_OTROS = "912345678"

/**
 * El recorrido de compartir contra el servidor del ordenador, con las dependencias de la app. Cada prueba es
 * una fase, y entre una y otra `herramientas/probar-compartir.sh` mira lo que guarda el servidor, lo para o
 * simula otros móviles. Sin ese guion se saltan.
 */
@RunWith(AndroidJUnit4::class)
class RecorridoCompartirTest {
    private val instrumentacion = InstrumentationRegistry.getInstrumentation()
    private val contexto = instrumentacion.targetContext
    private val dependencias get() = (contexto.applicationContext as AplicacionAdiosLlamadas).dependencias
    private val compartir get() = checkNotNull(dependencias.compartir) { "La app no lleva la dirección" }

    @Before
    fun soloDesdeElGuion() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("recorrido") == "si")
    }

    @Test
    fun compartir() = fase {
        assertEquals(ResultadoActivar.HACE_FALTA_CODIGO, compartir.activar(null))
        assertEquals(ResultadoActivar.ACTIVADO, compartir.activar(CODIGO))
        // Solo cuentan las llamadas posteriores al permiso.
        delay(50)
        responder(llamada(MOVIL), Respuesta.PUBLICIDAD)
        assertTrue(compartir.sincronizador.sincronizar())
    }

    @Test
    fun corregir() = fase {
        responder(idDe(MOVIL), Respuesta.ESTAFA)
        assertTrue(compartir.sincronizador.sincronizar())
    }

    @Test
    fun retirar() = fase {
        responder(idDe(MOVIL), Respuesta.CONOCIDO)
        assertTrue(compartir.sincronizador.sincronizar())
    }

    @Test
    fun bajarLista() = fase {
        assertTrue(compartir.sincronizador.sincronizar())

        val numeros = crearBaseDatos(crearDriver(contexto)).numeroRemotoQueries.todos().executeAsList()
        assertEquals(listOf(MARCADO_POR_OTROS), numeros.map { it.numero_nacional })
        assertFalse(numeros.single().silenciar)
    }

    @Test
    fun sinServidor() = fase {
        responder(llamada(MOVIL_SIN_SERVIDOR), Respuesta.PUBLICIDAD)
        assertFalse(compartir.sincronizador.sincronizar())
    }

    @Test
    fun seguirConServidor() = fase {
        assertTrue(compartir.sincronizador.sincronizar())
    }

    @Test
    fun borrarSinRed() = fase {
        red(false)
        try {
            withTimeout(10.seconds) {
                compartir.desactivar()
                compartir.borrarLoCompartido()
            }
            delay(5.seconds)
            assertFalse("Compartir tiene que quedar apagado", compartir.sincronizador.comparte().codigoNoVale)
            assertTrue("El borrado tiene que quedar pendiente", compartir.sincronizador.comparte().porBorrar)
            assertTrue(hayEnvioPendiente())
        } finally {
            red(true)
        }
        // Lo manda WorkManager: aquí no se abre la app ni se llama a sincronizar().
        esperar("el borrado") { !compartir.sincronizador.comparte().porBorrar }
    }

    private fun fase(probar: suspend () -> Unit) = runBlocking { withTimeout(5.minutes) { probar() } }

    private suspend fun llamada(numero: String) = dependencias.repositorioLlamadas.guardar(
        DatosEvento(
            numeroOriginal = numero,
            numeroNacional = numero,
            tipoNumero = TipoNumero.MOVIL,
            direccion = Direccion.ENTRANTE,
            instanteMs = System.currentTimeMillis(),
            timbreMs = 4_000,
            resultado = ResultadoLlamada.CONTESTADA,
            modoAplicado = ModoAplicado.NINGUNO,
            puntuacion = 0,
            categoria = Categoria.NINGUNA,
            motivos = emptyList(),
            duracionMs = 20_000,
        ),
    )

    private suspend fun idDe(numero: String) = dependencias.repositorioLlamadas
        .recientes(10)
        .first()
        .single { it.datos.numeroNacional == numero }
        .id

    private suspend fun responder(
        id: Long,
        respuesta: Respuesta,
    ) {
        val resultado = dependencias.repositorioRespuestas.responder(id, respuesta)
        assertTrue(resultado is ResultadoRespuesta.Guardada)
    }

    private fun hayEnvioPendiente() = WorkManager
        .getInstance(contexto)
        .getWorkInfosForUniqueWork(ProgramadorEnvios.PRONTO)
        .get()
        .any { !it.state.isFinished }

    // Corta o devuelve la red del emulador, y espera a que Android se entere.
    private suspend fun red(encendida: Boolean) {
        val orden = if (encendida) "enable" else "disable"
        for (medio in listOf("wifi", "data")) {
            val salida = instrumentacion.uiAutomation.executeShellCommand("svc $medio $orden")
            ParcelFileDescriptor.AutoCloseInputStream(salida).use { it.readBytes() }
        }
        val conexiones = contexto.getSystemService(ConnectivityManager::class.java)
        esperar("el cambio de red") { (conexiones.activeNetwork != null) == encendida }
    }

    private suspend fun esperar(
        que: String,
        condicion: suspend () -> Boolean,
    ) {
        val cumplida = withTimeoutOrNull(2.minutes) {
            while (!condicion()) delay(200)
            true
        }
        assertTrue("No ha llegado $que", cumplida == true)
    }
}
