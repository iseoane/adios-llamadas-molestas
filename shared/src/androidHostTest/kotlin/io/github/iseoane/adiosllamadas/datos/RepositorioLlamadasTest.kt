// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import io.github.iseoane.adiosllamadas.Actualizacion
import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.EstadoFinal
import io.github.iseoane.adiosllamadas.NivelAviso
import io.github.iseoane.adiosllamadas.Seguimiento
import io.github.iseoane.adiosllamadas.Senal
import io.github.iseoane.adiosllamadas.Transicion
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.seconds

class RepositorioLlamadasTest {
    private val driver = driverEnMemoria()
    private val baseDatos = crearBaseDatos(driver)
    private val repositorio = RepositorioLlamadas(baseDatos, Dispatchers.Unconfined)

    @Test
    fun guardarDevuelveElIdYSeLeeIgual() = runBlocking {
        val datos = datos("400123456", instanteMs = 1_000).copy(timbreMs = 27_000)

        val id = repositorio.guardar(datos)

        assertEquals(EventoLlamada(id, datos), repositorio.porId(id).first())
        assertNull(repositorio.porId(id + 1).first())
    }

    @Test
    fun lasSenalesSeGuardanAlEntrarYAlCompletar() = runBlocking {
        val senales = setOf(Senal.CERCANIA_400, Senal.MISMA_FRANJA)
        val entrada = datos("612345678").copy(senales = senales)
        val id = repositorio.guardar(entrada)
        assertEquals(senales, repositorio.porId(id).first()?.datos?.senales)

        repositorio.completar(id, entrada.copy(senales = setOf(Senal.HORARIO_LABORAL)))

        assertEquals(setOf(Senal.HORARIO_LABORAL), repositorio.porId(id).first()?.datos?.senales)
    }

    @Test
    fun losMotivosSeGuardanComoListaJsonSinPerdida() = runBlocking {
        val motivos =
            listOf(
                "Número con tildes: añadió «él»",
                "Dijo \"oferta\", con coma y \\ barra",
                "Dos\nlíneas",
                "",
            )

        val id = repositorio.guardar(datos("400123456").copy(motivos = motivos))
        val sinMotivos = repositorio.guardar(datos("612345678").copy(motivos = emptyList()))

        assertEquals(motivos, repositorio.porId(id).first()?.datos?.motivos)
        assertEquals(emptyList(), repositorio.porId(sinMotivos).first()?.datos?.motivos)
        val guardado = driver.filas("SELECT motivos FROM evento_llamada WHERE id = $sinMotivos") { it.getString(0) }
        assertEquals(listOf<String?>("[]"), guardado)
    }

    @Test
    fun laDevolucionSeCambiaYSeQuitaSinTocarElHistorial() = runBlocking {
        val original = datos("612345678", instanteMs = 1_000)
        val id = repositorio.guardar(original)
        val otra = repositorio.guardar(original)

        val sinTono = ResultadoSaliente.SIN_TONO

        // Repetida, cambiada y quitada.
        for (resultado in listOf(sinTono, sinTono, ResultadoSaliente.CONVERSACION, null)) {
            repositorio.anotarDevolucion(id, resultado)

            assertEquals(original.copy(resultadoSaliente = resultado), repositorio.porId(id).first()?.datos)
            assertEquals(original, repositorio.porId(otra).first()?.datos)
            assertEquals(listOf(otra, id), repositorio.recientes(10).first().map { it.id })
        }
    }

    @Test
    fun unMotivoIlegibleNoImpideLeerElHistorial() = runBlocking {
        repositorio.guardar(datos("400123456"))
        for (ilegible in listOf("no es JSON", "{\"a\":1}", "[\"sin cerrar\"", "")) {
            driver.execute(null, "UPDATE evento_llamada SET motivos = '$ilegible'", 0)

            val historial = repositorio.recientes(10).first()

            assertEquals(listOf(emptyList()), historial.map { it.datos.motivos }, ilegible)
        }
    }

    @Test
    fun actualizarCambiaSoloElTimbreElResultadoYLaDuracionDeEsaLlamada() = runBlocking {
        val original = datos("400123456")
        val id = repositorio.guardar(original)
        val otra = repositorio.guardar(original)

        completar(id, EstadoFinal(ResultadoLlamada.CONTESTADA, timbreMs = 12_000, duracionMs = 7_000))

        assertEquals(
            original.copy(timbreMs = 12_000, resultado = ResultadoLlamada.CONTESTADA, duracionMs = 7_000),
            repositorio.porId(id).first()?.datos,
        )
        assertEquals(original, repositorio.porId(otra).first()?.datos)
    }

    @Test
    fun completarCambiaSoloLoQueDiceElMotorDeEsaLlamada() = runBlocking {
        val original = datos("612345678")
        val id = repositorio.guardar(original)
        val otra = repositorio.guardar(original)
        val estado = EstadoFinal(ResultadoLlamada.CONTESTADA, timbreMs = 12_000, duracionMs = 7_000)
        val evaluada =
            original.copy(
                puntuacion = 45,
                categoria = Categoria.SOSPECHOSA,
                motivos = listOf("Un motivo"),
                nivel = NivelAviso.AMARILLO,
            )

        // El seguimiento puede ir por delante: lo que ya guardó sigue.
        completar(id, estado)
        repositorio.completar(id, evaluada)

        assertEquals(
            evaluada.copy(timbreMs = 12_000, resultado = ResultadoLlamada.CONTESTADA, duracionMs = 7_000),
            repositorio.porId(id).first()?.datos,
        )
        assertEquals(original, repositorio.porId(otra).first()?.datos)
    }

    @Test
    fun lasLecturasVuelvenAEmitirAlCambiarElHistorial() = runBlocking {
        val emisiones = Channel<List<ResultadoLlamada>>(Channel.UNLIMITED)
        val observador =
            launch(start = CoroutineStart.UNDISPATCHED) {
                repositorio.recientes(10).collect { historial -> emisiones.send(historial.map { it.datos.resultado }) }
            }

        suspend fun siguiente() = withTimeout(5.seconds) { emisiones.receive() }

        assertEquals(emptyList(), siguiente())
        val id = repositorio.guardar(datos("400123456"))
        assertEquals(listOf(ResultadoLlamada.SILENCIADA), siguiente())
        completar(id, EstadoFinal(ResultadoLlamada.PERDIDA, timbreMs = null))
        assertEquals(listOf(ResultadoLlamada.PERDIDA), siguiente())
        observador.cancel()
    }

    @Test
    fun laBaseRechazaUnaPuntuacionFueraDeRango() {
        for (puntuacion in listOf(-1, 101)) {
            assertFailsWith<Exception> {
                runBlocking { repositorio.guardar(datos("400123456").copy(puntuacion = puntuacion)) }
            }
        }
    }

    private suspend fun completar(
        id: Long,
        final: EstadoFinal,
    ) {
        val transicion = Transicion(Seguimiento(), Actualizacion(id, final))
        RepositorioSeguimiento(baseDatos, Dispatchers.Unconfined).guardar(transicion)
    }
}
