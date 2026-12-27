// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.test.platform.app.InstrumentationRegistry
import io.github.iseoane.adiosllamadas.NivelAviso
import io.github.iseoane.adiosllamadas.datos.CopiaModo400EnFichero
import io.github.iseoane.adiosllamadas.datos.CopiaSilenciados
import io.github.iseoane.adiosllamadas.datos.CopiaSilenciadosEnFichero
import io.github.iseoane.adiosllamadas.datos.MarcaNumero
import io.github.iseoane.adiosllamadas.datos.RepositorioAjustes
import io.github.iseoane.adiosllamadas.datos.RepositorioLlamadas
import io.github.iseoane.adiosllamadas.datos.RepositorioRespuestas
import io.github.iseoane.adiosllamadas.datos.RepositorioSilenciados
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoSaliente
import io.github.iseoane.adiosllamadas.datos.crearBaseDatos
import io.github.iseoane.adiosllamadas.datos.crearDriver
import io.github.iseoane.adiosllamadas.historial.Pregunta
import io.github.iseoane.adiosllamadas.ui.esperarHasta
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.time.TimeSource

private const val PLAZO_MS = 5_000L
private const val NUMERO = "612345678"
private const val RESPONDIDO = "600000001"
private const val NUMERO_400 = "400000000"
private const val DEVUELTO = "600000002"

class ModeloDetalleTest {
    private val instrumentacion = InstrumentationRegistry.getInstrumentation()
    private val driver = crearDriver(instrumentacion.targetContext)
    private val baseDatos = crearBaseDatos(driver)
    private val copia =
        CopiaSilenciadosEnFichero(File(instrumentacion.targetContext.filesDir, "numeros_silenciados"))
    private val silenciados = RepositorioSilenciados({ baseDatos }, Dispatchers.IO, copia) { throw it }
    private val llamadas = RepositorioLlamadas(baseDatos, Dispatchers.IO)
    private val ajustes =
        RepositorioAjustes(
            { baseDatos },
            Dispatchers.IO,
            CopiaModo400EnFichero(File(instrumentacion.targetContext.filesDir, "modo_400")),
        ) { throw it }

    // Corre desde [inicio], que cada prueba pone donde quiere.
    private var inicio = instante("2026-12-18T02:00:00")
    private var marca = TimeSource.Monotonic.markNow()
    private val reloj =
        object : Clock {
            override fun now() = inicio + marca.elapsedNow()
        }

    private fun ponerEnHora(momento: Instant) {
        inicio = momento
        marca = TimeSource.Monotonic.markNow()
    }
    private val primera = guardar("2026-12-18T01:05:00")
    private val segunda = guardar("2026-12-19T01:05:00")

    private fun contestadaConAviso() = runBlocking {
        val datos = desconocida(0, "2026-12-18T01:05:00", DEVUELTO, duracionMs = 60_000).datos
        llamadas.guardar(datos.copy(nivel = NivelAviso.AMARILLO))
    }

    private fun guardar(momento: String) = runBlocking { llamadas.guardar(desconocida(0, momento).datos) }

    private fun modelo(
        id: Long,
        alResponder: (String, Respuesta) -> Unit = { _, _ -> },
        repositorioDeLlamadas: () -> RepositorioLlamadas = { llamadas },
        repositorio: () -> RepositorioSilenciados = { silenciados },
    ): ModeloDetalle {
        val respuestas =
            RepositorioRespuestas(repositorio(), { baseDatos }, reloj, Dispatchers.IO)
        val fuentes = FuentesDetalle(repositorioDeLlamadas, repositorio, { respuestas }, { ajustes })
        return ModeloDetalle(fuentes, flowOf(CALENDARIO), id, reloj, alResponder).also { modelos += it }
    }

    private fun contestada(momento: String = "2026-12-18T01:05:00") = runBlocking {
        llamadas.guardar(desconocida(0, momento, RESPONDIDO, duracionMs = 60_000).datos)
    }

    private fun esperarCargado(
        modelo: ModeloDetalle,
        condicion: (EstadoDetalle.Cargado) -> Boolean,
    ) = runBlocking {
        withTimeout(PLAZO_MS) {
            modelo.estado.filterIsInstance<EstadoDetalle.Cargado>().first(condicion)
        }
    }

    private fun EstadoDetalle.Cargado.quienEra() = pregunta as Pregunta.QuienEra

    private fun esperar(
        modelo: ModeloDetalle,
        silenciado: Boolean,
    ) = runBlocking {
        withTimeout(PLAZO_MS) {
            modelo.estado.filterIsInstance<EstadoDetalle.Cargado>().first { it.silenciado == silenciado }
        }
    }

    // Se cancelan antes de cerrar la base, que siguen leyendo un rato después de dejar de mirarlos.
    private val modelos = mutableListOf<ViewModel>()

    @After
    fun cerrar() {
        modelos.forEach { it.viewModelScope.cancel() }
        // La marca de un número no se deshace desde la app, y la base la comparten todas las pruebas.
        listOf(NUMERO_400, DEVUELTO).forEach {
            driver.execute(null, "DELETE FROM etiqueta_usuario WHERE numero_nacional = '$it'", 0)
        }
        runBlocking {
            silenciados.dejarDeSilenciar(NUMERO)
            silenciados.dejarDeSilenciar(RESPONDIDO)
        }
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
        esperarHasta { modelo.sinGuardar }

        esperar(modelo, silenciado = false)
    }

    @Test
    fun laRespuestaSeGuardaSilenciaYSigueAlVolverAAbrir() {
        val id = contestada()
        val respondidos = MutableStateFlow(emptyList<Pair<String, Respuesta>>())
        val modelo = modelo(id, { numero, respuesta -> respondidos.value += numero to respuesta })
        esperarCargado(modelo) { it.quienEra().respuesta == null }

        instrumentacion.runOnMainSync { modelo.responder(Respuesta.PUBLICIDAD) }

        val marcado = { estado: EstadoDetalle.Cargado ->
            estado.quienEra().respuesta == Respuesta.PUBLICIDAD && estado.silenciado
        }
        esperarCargado(modelo, marcado)
        esperarCargado(modelo(id), marcado)
        val respondido = listOf("600 000 001" to Respuesta.PUBLICIDAD)
        runBlocking { withTimeout(PLAZO_MS) { respondidos.first { it == respondido } } }

        instrumentacion.runOnMainSync { modelo.responder(Respuesta.CONOCIDO) }
        esperarCargado(modelo) { it.quienEra().respuesta == Respuesta.CONOCIDO && !it.silenciado }
    }

    @Test
    fun laDevolucionSigueAlVolverAAbrirYDejaDeOfrecerseAlMarcarElNumero() {
        val id = contestadaConAviso()
        val modelo = modelo(id)
        esperarCargado(modelo) { it.admiteDevolucion }

        instrumentacion.runOnMainSync { modelo.anotarDevolucion(ResultadoSaliente.SIN_TONO) }

        val anotada = { estado: EstadoDetalle.Cargado ->
            estado.detalle.llamada.datos.resultadoSaliente == ResultadoSaliente.SIN_TONO
        }
        esperarCargado(modelo, anotada)
        esperarCargado(modelo(id), anotada)

        instrumentacion.runOnMainSync { modelo.anotarDevolucion(null) }
        esperarCargado(modelo) { it.detalle.llamada.datos.resultadoSaliente == null }

        instrumentacion.runOnMainSync { modelo.responder(Respuesta.CONOCIDO) }
        esperarCargado(modelo) { !it.admiteDevolucion }
        esperarCargado(modelo(id)) { !it.admiteDevolucion }
    }

    @Test
    fun siLaDevolucionNoSePuedeGuardarLoDice() {
        var sinBase = false
        val modelo = modelo(contestadaConAviso(), repositorioDeLlamadas = {
            check(!sinBase)
            llamadas
        })
        esperarCargado(modelo) { it.admiteDevolucion }

        sinBase = true
        instrumentacion.runOnMainSync { modelo.anotarDevolucion(ResultadoSaliente.SIN_TONO) }

        esperarHasta { modelo.sinGuardarDevolucion }
    }

    @Test
    fun conElPlazoVencidoNoSeGuardaYLoDice() {
        val id = contestada()
        val respondidos = mutableListOf<String>()
        val modelo = modelo(id, { numero, _ -> respondidos += numero })
        esperarCargado(modelo) { it.quienEra().opciones.isNotEmpty() }

        ponerEnHora(instante("2026-12-19T01:06:00"))
        instrumentacion.runOnMainSync { modelo.responder(Respuesta.ESTAFA) }

        esperarHasta { modelo.falloRespuesta == FalloRespuesta.FUERA_DE_PLAZO }
        val estado = esperarCargado(modelo) { it.quienEra().opciones.isEmpty() }
        assertEquals(null, estado.quienEra().respuesta)
        assertEquals(false, estado.silenciado)
        assertEquals(emptyList<String>(), respondidos)
    }

    @Test
    fun alVencerElPlazoConLaPantallaAbiertaDejaDePreguntar() {
        val id = contestada()
        ponerEnHora(instante("2026-12-19T01:04:59"))
        val modelo = modelo(id)

        runBlocking {
            withTimeout(PLAZO_MS) {
                val preguntas =
                    modelo.estado
                        .filterIsInstance<EstadoDetalle.Cargado>()
                        .map { it.quienEra().opciones.isNotEmpty() }
                        .distinctUntilChanged()
                        .take(2)
                        .toList()
                assertEquals(listOf(true, false), preguntas)
            }
        }
    }

    @Test
    fun siLaRespuestaNoSePuedeGuardarLoDice() {
        val sinEscritura =
            RepositorioSilenciados({ baseDatos }, Dispatchers.IO, CopiaQueNoSeBorra) {}
        val modelo = modelo(contestada()) { sinEscritura }
        esperarCargado(modelo) { it.quienEra().respuesta == null }

        instrumentacion.runOnMainSync { modelo.responder(Respuesta.NO_LO_SE) }

        esperarHasta { modelo.falloRespuesta == FalloRespuesta.NO_SE_PUDO_GUARDAR }
        esperarCargado(modelo) { it.quienEra().respuesta == null }
    }

    @Test
    fun alReintentarElFalloAnteriorDejaDeVerseSinEsperarAQueSeGuarde() {
        val seguir = CountDownLatch(1)
        var intentos = 0
        val copia =
            object : CopiaSilenciados by CopiaQueNoSeBorra {
                override fun borrar() {
                    // El segundo intento se queda a medias hasta que lo dice la prueba.
                    if (++intentos > 1) seguir.await(PLAZO_MS, TimeUnit.MILLISECONDS)
                    CopiaQueNoSeBorra.borrar()
                }
            }
        val modelo = modelo(contestada()) { RepositorioSilenciados({ baseDatos }, Dispatchers.IO, copia) {} }
        esperarCargado(modelo) { it.quienEra().respuesta == null }
        instrumentacion.runOnMainSync { modelo.responder(Respuesta.NO_LO_SE) }
        esperarHasta { modelo.falloRespuesta == FalloRespuesta.NO_SE_PUDO_GUARDAR }

        instrumentacion.runOnMainSync { modelo.responder(Respuesta.NO_LO_SE) }

        assertEquals(null, modelo.falloRespuesta)
        seguir.countDown()
        esperarHasta { modelo.falloRespuesta == FalloRespuesta.NO_SE_PUDO_GUARDAR }
    }

    @Test
    fun avisarDeQueUn400NoEraPublicidadValeParaTodasSusLlamadas() {
        fun guardar400() = runBlocking {
            val datos = publicidad(0, "2026-12-18T01:05:00").datos
            llamadas.guardar(datos.copy(numeroOriginal = NUMERO_400, numeroNacional = NUMERO_400))
        }
        val una = guardar400()
        val otra = guardar400()
        val modelo = modelo(una)
        esperarCargado(modelo) { it.pregunta is Pregunta.Publicidad }

        instrumentacion.runOnMainSync { modelo.noEraPublicidad() }

        esperarCargado(modelo) { it.pregunta == Pregunta.Publicidad(avisado = true) }
        esperarCargado(modelo(otra)) { it.pregunta == Pregunta.Publicidad(avisado = true) }
    }
}

internal object CopiaQueNoSeBorra : CopiaSilenciados {
    override fun leer(): Map<String, MarcaNumero>? = null

    override fun guardar(valor: Map<String, MarcaNumero>) = Unit

    override fun borrar() = error("no se puede borrar")
}
