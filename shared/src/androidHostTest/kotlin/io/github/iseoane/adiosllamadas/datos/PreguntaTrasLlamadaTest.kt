// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import io.github.iseoane.adiosllamadas.AvisoPregunta
import io.github.iseoane.adiosllamadas.EstadoTelefono
import io.github.iseoane.adiosllamadas.Plazos
import io.github.iseoane.adiosllamadas.SeguimientoLlamadas
import io.github.iseoane.adiosllamadas.historial.Conversacion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

@Suppress("TooManyFunctions") // Una función por caso.
class PreguntaTrasLlamadaTest {
    private val carpeta = createTempDirectory().toFile()
    private val copia = CopiaSilenciadosEnFichero(File(carpeta, "numeros_silenciados"))
    private val base = crearBaseDatos(driverEnMemoria())
    private val llamadas = RepositorioLlamadas(base, Dispatchers.Unconfined)
    private val silenciados = RepositorioSilenciados({ base }, Dispatchers.IO, copia) { throw it }
    private var hora = Instant.fromEpochMilliseconds(1_000_000) + 1.minutes
    private val respuestas =
        RepositorioRespuestas(
            silenciados,
            { base },
            object : Clock {
                override fun now() = hora
            },
            Dispatchers.IO,
        )

    @AfterTest
    fun borrar() {
        carpeta.deleteRecursively()
    }

    @Test
    fun seHaceUnaSolaVezYQuedaAnotadaAntesDeDevolverla() = runBlocking {
        val id = guardar(duracionMs = Plazos.CONTESTADA_MINIMO.inWholeMilliseconds)

        val pregunta = respuestas.marcarPregunta(id)

        assertEquals(AvisoPregunta(id, "612 345 678", Conversacion.Hablada(5), instanteMs = 1_000_000), pregunta)
        assertEquals(true, llamadas.porId(id).first()?.datos?.notificacionPregunta)
        assertNull(respuestas.marcarPregunta(id))
    }

    @Test
    fun noSePreguntaSinUnaConversacionLargaConUnDesconocido() = runBlocking {
        val corta = guardar(duracionMs = (Plazos.CONTESTADA_MINIMO - 1.milliseconds).inWholeMilliseconds)
        val perdida = guardar(duracionMs = null)
        val comercial = guardar("400123456")
        val sinDigitos = guardar("#")
        val saliente = llamadas.guardar(datos(NUMERO).copy(direccion = Direccion.SALIENTE, duracionMs = 60_000))

        for (id in listOf(corta, perdida, comercial, sinDigitos, saliente, saliente + 1)) {
            assertNull(respuestas.marcarPregunta(id), "$id")
        }
    }

    @Test
    fun noSePreguntaPorUnNumeroConUnaRespuestaQueCuenta() = runBlocking {
        for (respuesta in Respuesta.entries - Respuesta.NO_LO_SE) {
            val numero = "61234567${respuesta.ordinal}"
            respuestas.responder(guardar(numero), respuesta)

            assertNull(respuestas.marcarPregunta(guardar(numero)), "$respuesta")
        }
    }

    @Test
    fun trasNoLoSeSeVuelveAPreguntarPorElNumero() = runBlocking {
        respuestas.responder(guardar(), Respuesta.NO_LO_SE)
        val otra = guardar()

        assertEquals(otra, respuestas.marcarPregunta(otra)?.idLlamada)
    }

    @Test
    fun unToqueRepetidoNoCambiaLoGuardado() = runBlocking {
        val id = guardar()
        val primera = respuestas.responder(id, Respuesta.PUBLICIDAD, desdeAviso = true)
        val guardada = base.etiquetaUsuarioQueries.porEvento(id).executeAsOne()
        hora += 1.minutes

        val segunda = respuestas.responder(id, Respuesta.PUBLICIDAD, desdeAviso = true)

        assertEquals(ResultadoRespuesta.Guardada(silenciado = true), primera)
        assertEquals(primera, segunda)
        assertEquals(guardada, base.etiquetaUsuarioQueries.porEvento(id).executeAsOne())
    }

    @Test
    fun otraRespuestaDesdeElAvisoSustituyeALaGuardada() = runBlocking {
        val id = guardar()
        respuestas.responder(id, Respuesta.CONOCIDO)

        val resultado = respuestas.responder(id, Respuesta.PUBLICIDAD, desdeAviso = true)

        assertEquals(ResultadoRespuesta.Guardada(silenciado = true), resultado)
        assertEquals(Respuesta.PUBLICIDAD, respuestas.respuestaDe(id).first())
    }

    @Test
    fun laPreguntaSaleAlMedirLaDuracionAunqueElProcesoHayaMuerto() = runBlocking {
        val preguntadas = mutableListOf<Long>()
        val evento = datos(NUMERO, instanteMs = 1_000)
        val repositorio = RepositorioSeguimiento(base, Dispatchers.IO)

        fun proceso() = SeguimientoLlamadas(
            ambito = CoroutineScope(SupervisorJob() + Dispatchers.Default),
            despachador = Dispatchers.IO,
            leer = { repositorio.leer() },
            guardar = { repositorio.guardar(it) },
            alFallar = { throw it },
            alMedirDuracion = { id -> respuestas.marcarPregunta(id)?.let { preguntadas += it.idLlamada } },
        )
        proceso().llegada(evento).join()
        proceso().cambio(EstadoTelefono.SONANDO, 1_100).join()
        val id = llamadas.guardar(evento)
        proceso().guardada(evento.instanteMs, id).join()
        proceso().cambio(EstadoTelefono.DESCOLGADO, 2_000).join()
        assertEquals(emptyList(), preguntadas)

        proceso().cambio(EstadoTelefono.EN_REPOSO, 62_000).join()
        proceso().cambio(EstadoTelefono.EN_REPOSO, 63_000).join()

        assertEquals(listOf(id), preguntadas)
    }

    private suspend fun guardar(
        numero: String = NUMERO,
        duracionMs: Long? = 60_000,
    ) = llamadas.guardar(datos(numero, instanteMs = 1_000_000).copy(duracionMs = duracionMs))

    private companion object {
        const val NUMERO = "612345678"
    }
}
