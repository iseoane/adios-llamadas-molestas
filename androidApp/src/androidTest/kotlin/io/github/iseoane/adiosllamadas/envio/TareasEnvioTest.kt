// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.envio

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.Configuration
import androidx.work.ListenableWorker
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.WorkManagerTestInitHelper
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import io.github.iseoane.adiosllamadas.datos.AjustesCompartir
import io.github.iseoane.adiosllamadas.datos.BaseDatos
import io.github.iseoane.adiosllamadas.datos.RepositorioEnvios
import io.github.iseoane.adiosllamadas.datos.RepositorioIdentificadores
import io.github.iseoane.adiosllamadas.datos.RepositorioLista
import io.github.iseoane.adiosllamadas.datos.crearBaseDatos
import io.github.iseoane.adiosllamadas.ui.esperarHasta
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Collections
import kotlin.time.Clock

@RunWith(AndroidJUnit4::class)
class TareasEnvioTest {
    private val contexto = InstrumentationRegistry.getInstrumentation().targetContext
    private val rutas: MutableList<String> = Collections.synchronizedList(mutableListOf())
    private var retenida: CompletableDeferred<Unit>? = null
    private var sinRespuesta = false

    private val conexion =
        Conexion { peticion ->
            val ruta = peticion.ruta.substringBefore('?')
            rutas += ruta
            if (ruta == "/v1/lista") retenida?.await()
            if (sinRespuesta) {
                null
            } else if (ruta != "/v1/lista") {
                RespuestaHttp(204)
            } else {
                val completa = '?' !in peticion.ruta
                val lista = """{"version":1,"completa":$completa,"avisar":[],"silenciar":[],"quitar":[]}"""
                RespuestaHttp(200, lista)
            }
        }

    private val sincronizador by lazy {
        val base = crearBaseDatos(AndroidSqliteDriver(BaseDatos.Schema, contexto, null))
        Sincronizador(
            conexion = conexion,
            ajustes = AjustesCompartir({ base }, Dispatchers.IO),
            identificadores = RepositorioIdentificadores({ base }, Dispatchers.IO),
            envios = RepositorioEnvios({ base }, Dispatchers.IO, { false }) { "0".repeat(32) },
            lista = RepositorioLista({ base }, Dispatchers.IO),
            reloj = Clock.System,
            nuevoSecreto = { "a".repeat(64) },
        )
    }

    private val programador = ProgramadorEnvios(contexto)

    @Before
    fun prepararWorkManager() {
        val fabrica =
            object : WorkerFactory() {
                override fun createWorker(
                    appContext: Context,
                    workerClassName: String,
                    workerParameters: WorkerParameters,
                ): ListenableWorker = TrabajoSincronizar(appContext, workerParameters) { sincronizador.sincronizar() }
            }
        val configuracion =
            Configuration
                .Builder()
                .setExecutor(SynchronousExecutor())
                .setWorkerFactory(fabrica)
                .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(contexto, configuracion)
    }

    private fun tareas(nombre: String) = WorkManager.getInstance(contexto).getWorkInfosForUniqueWork(nombre).get()

    private fun sinTerminar(nombre: String) = tareas(nombre).filterNot { it.state.isFinished }

    private fun hayRed(tarea: WorkInfo) {
        checkNotNull(WorkManagerTestInitHelper.getTestDriver(contexto)).setAllConstraintsMet(tarea.id)
    }

    @Test
    fun pedirElBorradoConUnaPasadaEnMarchaProvocaOtraDespues() {
        runBlocking { assertEquals(ResultadoActivar.ACTIVADO, sincronizador.activar("AAAAAAAA")) }
        val soltar = CompletableDeferred<Unit>()
        retenida = soltar
        programador.enviarPronto()
        val primera = tareas(ProgramadorEnvios.PRONTO).single()
        hayRed(primera)
        esperarHasta { "/v1/lista" in rutas }

        runBlocking { Compartir(sincronizador, programador::enviarPronto).borrarLoCompartido() }

        // La que está en marcha sigue, y la otra la espera.
        val pendientes = sinTerminar(ProgramadorEnvios.PRONTO)
        assertEquals(2, pendientes.size)
        assertTrue("/v1/borrar" !in rutas)

        soltar.complete(Unit)
        val segunda = pendientes.single { it.id != primera.id }
        hayRed(segunda)
        esperarHasta { sinTerminar(ProgramadorEnvios.PRONTO).isEmpty() }

        assertEquals(1, rutas.count { it == "/v1/borrar" })
    }

    @Test
    fun volverAProgramarNoReiniciaElPlazoYCancelarNoDejaNada() {
        programador.programar()
        val primera = tareas(ProgramadorEnvios.PERIODICA).single()

        programador.programar()

        assertEquals(primera.id, sinTerminar(ProgramadorEnvios.PERIODICA).single().id)
        programador.enviarPronto()

        programador.cancelar()

        assertEquals(emptyList<WorkInfo>(), sinTerminar(ProgramadorEnvios.PERIODICA))
        assertEquals(emptyList<WorkInfo>(), sinTerminar(ProgramadorEnvios.PRONTO))
    }

    @Test
    fun siQuedaAlgoPorHacerLaTareaSeRepite() {
        sinRespuesta = true
        programador.enviarPronto()

        hayRed(tareas(ProgramadorEnvios.PRONTO).single())

        // La cuenta de intentos sube al empezar: hay que esperar a que la tarea vuelva a la cola.
        esperarHasta {
            val tarea = tareas(ProgramadorEnvios.PRONTO).single()
            tarea.runAttemptCount > 0 && tarea.state == WorkInfo.State.ENQUEUED
        }
    }
}
