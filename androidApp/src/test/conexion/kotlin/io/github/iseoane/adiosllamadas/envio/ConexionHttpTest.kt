// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.envio

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.OutputStream
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

private val SECRETO = "ab".repeat(32)
private const val TOPE = 10_000

class ConexionHttpTest {
    private val cortos = LimitesConexion(conectar = 2.seconds, leer = 500.milliseconds, total = 2.seconds, bytes = TOPE)
    private val fallos = mutableListOf<Throwable>()

    private fun conServidor(
        contestar: (PeticionRecibida, OutputStream) -> Unit,
        limites: LimitesConexion = cortos,
        probar: suspend (Conexion, ServidorDePrueba) -> Unit,
    ) = ServidorDePrueba(contestar).use { servidor ->
        val conexion = ConexionHttp(servidor.direccion, fallos::add, limites)
        runBlocking { withTimeout(20.seconds) { probar(conexion, servidor) } }
    }

    private fun pedir(
        contestar: (PeticionRecibida, OutputStream) -> Unit,
        peticion: PeticionHttp = PeticionHttp("GET", "/v1/lista"),
        comprobar: (RespuestaHttp?) -> Unit,
    ) = conServidor(contestar) { conexion, _ -> comprobar(conexion.pedir(peticion)) }

    private fun envio() = PeticionHttp("POST", "/v1/llamadas", SECRETO, """{"llamadas":[],"bajas":[]}""")

    @Test
    fun mandaElSecretoYElCuerpoYLeeLaRespuesta() = conServidor(
        { _, salida -> salida.responder(200, """{"rechazadas":[]}""".encodeToByteArray()) },
    ) { conexion, servidor ->
        val respuesta = checkNotNull(conexion.pedir(envio()))

        assertEquals(200, respuesta.estado)
        assertEquals("""{"rechazadas":[]}""", respuesta.cuerpo)
        val recibida = servidor.recibidas.single()
        assertEquals("POST /v1/llamadas HTTP/1.1", recibida.linea)
        assertEquals("Bearer $SECRETO", recibida.cabeceras["authorization"])
        assertEquals("""{"llamadas":[],"bajas":[]}""", recibida.cuerpo)
    }

    @Test
    fun mandaUnPostSinCuerpo() = conServidor(
        { _, salida -> salida.responder(204, longitud = null) },
    ) { conexion, servidor ->
        val respuesta = checkNotNull(conexion.pedir(PeticionHttp("POST", "/v1/borrar", SECRETO)))

        assertEquals(204, respuesta.estado)
        assertEquals("", servidor.recibidas.single().cuerpo)
    }

    @Test
    fun noDiceElModeloDelMovilNiGuardaCookies() = conServidor(
        { _, salida -> salida.responder(200, "{}".encodeToByteArray(), "Set-Cookie: a=b") },
    ) { conexion, servidor ->
        conexion.pedir(PeticionHttp("GET", "/v1/lista"))
        conexion.pedir(PeticionHttp("GET", "/v1/lista"))

        servidor.recibidas.forEach {
            assertEquals("AdiosLlamadas", it.cabeceras["user-agent"])
            assertNull(it.cabeceras["cookie"])
            assertNull(it.cabeceras["authorization"])
        }
    }

    @Test
    fun noSigueLasRedirecciones() {
        for (estado in listOf(301, 302, 307, 308)) {
            conServidor({ _, salida -> salida.responder(estado, cabeceras = arrayOf("Location: /otro")) }) { c, s ->
                assertEquals(estado, c.pedir(envio())?.estado)
                assertEquals(1, s.recibidas.size)
            }
        }
    }

    @Test
    fun unNoAutorizadoSinDesafioEsUnaRespuesta() {
        val borrado = PeticionHttp("POST", "/v1/borrar", SECRETO)
        for (peticion in listOf(envio(), borrado, PeticionHttp("GET", "/v1/lista"))) {
            pedir({ _, salida -> salida.responder(401) }, peticion) { assertEquals(401, it?.estado) }
        }
    }

    @Test
    fun leeCuandoPideRepetir() = pedir(
        { _, salida -> salida.responder(429, cabeceras = arrayOf("Retry-After: 3600")) },
        envio(),
    ) {
        assertEquals(429, it?.estado)
        assertEquals(3600L, it?.reintentarEn)
    }

    @Test
    fun unErrorSinCuerpoNiLongitudEsUnaRespuesta() {
        for (estado in listOf(400, 404, 413, 500, 503)) {
            pedir({ _, salida -> salida.responder(estado, longitud = null) }, envio()) {
                assertEquals(estado, it?.estado)
                assertNull(it?.reintentarEn)
            }
        }
    }

    @Test
    fun descomprimeLaRespuesta() {
        val texto = """{"version":1}"""
        pedir({ peticion, salida ->
            assertEquals("gzip", peticion.cabeceras["accept-encoding"])
            salida.responder(200, comprimir(texto.encodeToByteArray()), "Content-Encoding: gzip")
        }) { assertEquals(texto, it?.cuerpo) }
    }

    // Así contesta el servidor local a quien admite gzip.
    @Test
    fun unSinContenidoMarcadoComoComprimidoEsUnaRespuesta() = pedir(
        { _, salida -> salida.responder(204, cabeceras = arrayOf("Content-Encoding: gzip"), longitud = null) },
        envio(),
    ) { assertEquals(204, it?.estado) }

    @Test
    fun admiteUnaRespuestaEnElTope() {
        val enElTope = ByteArray(TOPE) { 'a'.code.toByte() }
        pedir({ _, salida -> salida.responder(200, enElTope) }) { assertEquals(TOPE, it?.cuerpo?.length) }
    }

    @Test
    fun descartaUnaRespuestaDesmesurada() = pedir({ _, salida -> salida.responder(200, ByteArray(TOPE + 1)) }) {
        assertNull(it)
    }

    @Test
    fun descartaUnaRespuestaDesmesuradaAlDescomprimir() {
        val pequena = comprimir(ByteArray(TOPE * 100))
        assertTrue(pequena.size < TOPE)
        pedir({ _, salida -> salida.responder(200, pequena, "Content-Encoding: gzip") }) { assertNull(it) }
    }

    @Test
    fun descartaUnaRespuestaCortada() {
        val cuerpo = """{"version":1}""".encodeToByteArray()
        // Con la longitud anunciada, por trozos y comprimida.
        pedir({ _, salida -> salida.responder(200, cuerpo, longitud = cuerpo.size + 10) }) { assertNull(it) }
        pedir({ _, salida ->
            salida.responder(200, "20\r\n{\"ver".encodeToByteArray(), "Transfer-Encoding: chunked", longitud = null)
        }) { assertNull(it) }
        val entera = comprimir(cuerpo)
        pedir({ _, salida ->
            salida.responder(200, entera.copyOf(entera.size - 6), "Content-Encoding: gzip", longitud = null)
        }) { assertNull(it) }
    }

    @Test
    fun noEsperaSiempreAUnServidorCallado() = pedir({ _, _ -> Thread.sleep(3_000) }) { assertNull(it) }

    @Test
    fun noEsperaSiempreAUnServidorQueContestaGotaAGota() = conServidor({ _, salida ->
        salida.responder(200, longitud = null)
        repeat(100) {
            salida.write(' '.code)
            salida.flush()
            Thread.sleep(100)
        }
    }) { conexion, _ ->
        val inicio = TimeSource.Monotonic.markNow()

        assertNull(conexion.pedir(PeticionHttp("GET", "/v1/lista")))

        assertTrue(inicio.elapsedNow() < 6.seconds)
    }

    @Test
    fun sinServidorNoHayRespuestaNiExcepcion() = runBlocking {
        val apagado = ServidorDePrueba { _, _ -> }
        apagado.close()

        assertNull(ConexionHttp(apagado.direccion, fallos::add, cortos).pedir(envio()))
        assertNull(ConexionHttp("no es una direccion", fallos::add, cortos).pedir(envio()))
        assertEquals(2, fallos.size)
    }

    @Test
    fun alCancelarSaleLaCancelacionSinEsperarAlServidor() = conServidor(
        { _, _ -> Thread.sleep(15_000) },
        limites = LimitesConexion(),
    ) { conexion, servidor ->
        kotlinx.coroutines.coroutineScope {
            val peticion = async(Dispatchers.Default) { conexion.pedir(envio()) }
            while (servidor.recibidas.isEmpty()) delay(10)
            val inicio = TimeSource.Monotonic.markNow()

            peticion.cancel()
            val resultado = runCatching { peticion.await() }

            assertTrue(resultado.exceptionOrNull() is CancellationException)
            assertTrue(inicio.elapsedNow() < 5.seconds)
            assertTrue(fallos.isEmpty())
        }
    }
}
