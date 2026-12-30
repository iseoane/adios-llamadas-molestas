// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.envio

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.Collections
import java.util.zip.GZIPOutputStream
import kotlin.concurrent.thread

/** Lo que llegó al servidor de prueba. Las cabeceras, con el nombre en minúscula. */
class PeticionRecibida(
    val linea: String,
    val cabeceras: Map<String, String>,
    val cuerpo: String,
)

/** Un servidor en 127.0.0.1 que contesta lo que diga [contestar], byte a byte: así puede contestar mal. */
class ServidorDePrueba(
    private val contestar: (PeticionRecibida, OutputStream) -> Unit,
) : AutoCloseable {
    private val escucha = ServerSocket(0, 10, InetAddress.getByName("127.0.0.1"))
    private val abiertos = Collections.synchronizedList(mutableListOf<Socket>())
    val recibidas: MutableList<PeticionRecibida> = Collections.synchronizedList(mutableListOf())
    val direccion = "http://127.0.0.1:${escucha.localPort}"

    init {
        thread(isDaemon = true) {
            while (!escucha.isClosed) {
                val cliente = runCatching { escucha.accept() }.getOrNull() ?: break
                abiertos += cliente
                thread(isDaemon = true) { atender(cliente) }
            }
        }
    }

    // Quien pide puede cortar antes de tiempo: es lo que prueban algunos casos.
    private fun atender(cliente: Socket) {
        runCatching {
            cliente.use {
                val peticion = leer(it.getInputStream())
                recibidas += peticion
                contestar(peticion, it.getOutputStream())
                it.getOutputStream().flush()
            }
        }
    }

    private fun leer(entrada: InputStream): PeticionRecibida {
        val linea = leerLinea(entrada)
        val cabeceras =
            generateSequence { leerLinea(entrada).takeIf(String::isNotEmpty) }
                .associate { it.substringBefore(':').lowercase() to it.substringAfter(':').trim() }
        val cuerpo = ByteArray(cabeceras["content-length"]?.toInt() ?: 0)
        var leidos = 0
        while (leidos < cuerpo.size) {
            val mas = entrada.read(cuerpo, leidos, cuerpo.size - leidos)
            check(mas >= 0)
            leidos += mas
        }
        return PeticionRecibida(linea, cabeceras, cuerpo.decodeToString())
    }

    private fun leerLinea(entrada: InputStream): String {
        val linea = StringBuilder()
        var octeto = entrada.read()
        while (octeto >= 0 && octeto != '\n'.code) {
            if (octeto != '\r'.code) linea.append(octeto.toChar())
            octeto = entrada.read()
        }
        return linea.toString()
    }

    override fun close() {
        escucha.close()
        abiertos.toList().forEach { it.close() }
    }
}

/** Escribe una respuesta entera, o la que anuncia [longitud] bytes aunque lleve menos. */
fun OutputStream.responder(
    estado: Int,
    cuerpo: ByteArray = ByteArray(0),
    vararg cabeceras: String,
    longitud: Int? = cuerpo.size,
) {
    val lineas =
        listOf("HTTP/1.1 $estado X", "Connection: close") +
            listOfNotNull(longitud?.let { "Content-Length: $it" }) +
            cabeceras
    write((lineas.joinToString("\r\n") + "\r\n\r\n").encodeToByteArray())
    write(cuerpo)
}

fun comprimir(texto: ByteArray): ByteArray {
    val salida = ByteArrayOutputStream()
    GZIPOutputStream(salida).use { it.write(texto) }
    return salida.toByteArray()
}
