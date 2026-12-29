// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.envio

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.FilterInputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.GZIPInputStream
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val MAXIMO_DE_RESPUESTA = 6 * 1024 * 1024

/**
 * Hasta dónde se espera al servidor y cuánto se le admite. [bytes] se cuentan ya descomprimidos: la lista más
 * larga que acepta la app ocupa menos de la mitad.
 */
data class LimitesConexion(
    val conectar: Duration = 15.seconds,
    val leer: Duration = 30.seconds,
    val total: Duration = 2.minutes,
    val bytes: Int = MAXIMO_DE_RESPUESTA,
)

/**
 * La conexión con el servidor de [direccion]. [alFallar] recibe el error cuando no hay respuesta entera; de él
 * solo se puede registrar el tipo, porque el mensaje puede llevar la dirección.
 */
class ConexionHttp(
    direccion: String,
    private val alFallar: (Throwable) -> Unit,
    private val limites: LimitesConexion = LimitesConexion(),
    private val despachador: CoroutineDispatcher = Dispatchers.IO,
) : Conexion {
    private val raiz = direccion.trimEnd('/')

    // Los fallos de red llegan como excepciones de muchas clases, y ninguna puede salir de aquí.
    @Suppress("TooGenericExceptionCaught")
    override suspend fun pedir(peticion: PeticionHttp): RespuestaHttp? = withContext(despachador) {
        coroutineScope {
            try {
                val http = URL(raiz + peticion.ruta).openConnection() as HttpURLConnection
                // Cortar la conexión es la única forma de soltar una lectura bloqueada: al cancelar o al
                // pasar el tiempo total.
                val vigia =
                    launch(start = CoroutineStart.UNDISPATCHED) {
                        try {
                            delay(limites.total)
                        } finally {
                            http.disconnect()
                        }
                    }
                try {
                    hacer(http, peticion).takeUnless { vigia.isCompleted }
                } finally {
                    vigia.cancel()
                }
            } catch (error: Exception) {
                // Si el fallo es por haber cancelado, sale la cancelación.
                ensureActive()
                alFallar(error)
                null
            }
        }
    }

    private fun hacer(
        http: HttpURLConnection,
        peticion: PeticionHttp,
    ): RespuestaHttp {
        preparar(http, peticion)
        val estado = http.responseCode
        if (estado < 0) throw IOException("Respuesta sin código")
        // El cuerpo de un error no dice nada, y leerlo podría fallar y esconder el código.
        // Sin contenido no hay nada que descomprimir, aunque la cabecera diga que viene comprimido.
        val conCuerpo = estado < HttpURLConnection.HTTP_MULT_CHOICE && estado != HttpURLConnection.HTTP_NO_CONTENT
        val cuerpo = if (conCuerpo) leer(http) else ""
        return RespuestaHttp(estado, cuerpo, http.getHeaderField("Retry-After")?.trim()?.toLongOrNull())
    }

    private fun preparar(
        http: HttpURLConnection,
        peticion: PeticionHttp,
    ) {
        http.requestMethod = peticion.metodo
        // Una redirección llevaría el secreto a otro sitio.
        http.instanceFollowRedirects = false
        http.useCaches = false
        http.connectTimeout = limites.conectar.inWholeMilliseconds.toInt()
        http.readTimeout = limites.leer.inWholeMilliseconds.toInt()
        // El de Android dice el modelo del móvil.
        http.setRequestProperty("User-Agent", AGENTE)
        // Pedido aquí, Android no descomprime por su cuenta y el tope vale sobre lo descomprimido.
        http.setRequestProperty("Accept-Encoding", "gzip")
        peticion.secreto?.let { http.setRequestProperty("Authorization", "Bearer $it") }
        if (peticion.metodo == "POST") {
            val cuerpo = peticion.cuerpo.orEmpty().encodeToByteArray()
            http.doOutput = true
            // Con la longitud fijada, Android no repite un envío por su cuenta.
            http.setFixedLengthStreamingMode(cuerpo.size)
            if (cuerpo.isNotEmpty()) http.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            http.outputStream.use { it.write(cuerpo) }
        }
    }

    private fun leer(http: HttpURLConnection): String {
        val recibido = Contador(http.inputStream, http.contentLengthLong)
        val comprimido = "gzip".equals(http.contentEncoding, ignoreCase = true)
        val cuerpo = (if (comprimido) GZIPInputStream(recibido) else recibido).use { leerHastaElTope(it, recibido) }
        return cuerpo.decodeToString(throwOnInvalidSequence = true)
    }

    private fun leerHastaElTope(
        entrada: InputStream,
        recibido: Contador,
    ): ByteArray {
        val cuerpo = ByteArrayOutputStream()
        val trozo = ByteArray(DEFAULT_BUFFER_SIZE)
        var leidos = entrada.read(trozo)
        while (leidos >= 0) {
            if (cuerpo.size() + leidos > limites.bytes) throw IOException("Respuesta desmesurada")
            cuerpo.write(trozo, 0, leidos)
            leidos = entrada.read(trozo)
        }
        // Hay versiones que dan por terminada una respuesta que se ha cortado.
        while (recibido.read(trozo) >= 0) {
            if (recibido.total > limites.bytes) throw IOException("Respuesta desmesurada")
        }
        return cuerpo.toByteArray().also { recibido.comprobarEntera() }
    }

    private class Contador(
        entrada: InputStream,
        private val anunciado: Long,
    ) : FilterInputStream(entrada) {
        var total = 0L
            private set

        override fun read(): Int = super.read().also { if (it >= 0) total++ }

        override fun read(
            b: ByteArray,
            off: Int,
            len: Int,
        ): Int = super.read(b, off, len).also { if (it > 0) total += it }

        fun comprobarEntera() {
            if (anunciado >= 0 && total < anunciado) throw IOException("Respuesta cortada")
        }
    }

    private companion object {
        const val AGENTE = "AdiosLlamadas"
    }
}
