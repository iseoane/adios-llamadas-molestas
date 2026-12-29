// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import io.github.iseoane.adiosllamadas.Plazos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

@Suppress("TooManyFunctions") // Una función por caso.
class RepositorioRespuestasTest {
    private val carpeta = createTempDirectory().toFile()
    private val copia = CopiaSilenciadosEnFichero(File(carpeta, "numeros_silenciados"))
    private val driver = driverEnMemoria()
    private val base = crearBaseDatos(driver)
    private val llamadas = RepositorioLlamadas(base, Dispatchers.Unconfined)
    private val silenciados = RepositorioSilenciados({ base }, Dispatchers.IO, copia) { throw it }
    private val llamada = Instant.fromEpochMilliseconds(1_000_000)
    private var hora = llamada + 1.minutes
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
    fun publicidadYEstafaSilencianElNumeroConSuMarca() = runBlocking {
        for ((respuesta, marca) in MARCAS) {
            val id = contestada()

            assertEquals(ResultadoRespuesta.Guardada(silenciado = true), respuestas.responder(id, respuesta))

            assertEquals(mapOf(NUMERO to marca), copia.leer(), "$respuesta")
            assertEquals(mapOf(NUMERO to marca), silenciados.activos.first(), "$respuesta")
            val fila = "MARCADO ${etiquetaDe(id)}"
            assertEquals(listOf(fila), filasSilenciadas(), "$respuesta")
        }
    }

    @Test
    fun cambiarLaRespuestaSustituyeLaAnterior() = runBlocking {
        val id = contestada()
        respuestas.responder(id, Respuesta.PUBLICIDAD)
        val primera = etiquetaDe(id)
        hora += 1.minutes

        respuestas.responder(id, Respuesta.ESTAFA)

        assertEquals(
            listOf("$primera ESTAFA ${hora.toEpochMilliseconds()} 0 0"),
            etiquetas(),
        )
        assertEquals(mapOf(NUMERO to MarcaNumero.ESTAFA), copia.leer())
    }

    @Test
    fun conocidoDeshaceElSilencioDeCualquierOrigen() = runBlocking {
        val id = contestada()
        respuestas.responder(id, Respuesta.PUBLICIDAD)
        assertEquals(ResultadoRespuesta.Guardada(silenciado = false), respuestas.responder(id, Respuesta.CONOCIDO))
        assertEquals(emptyMap(), copia.leer())

        silenciados.silenciar(NUMERO, desdeMs = 1)
        assertEquals(ResultadoRespuesta.Guardada(silenciado = false), respuestas.responder(id, Respuesta.CONOCIDO))
        assertEquals(emptyMap(), copia.leer())
    }

    @Test
    fun noLoSeNoTocaElSilencioPeroYaNoDiceQueLoMarco() = runBlocking {
        val sinSilenciar = contestada()
        assertEquals(
            ResultadoRespuesta.Guardada(silenciado = false),
            respuestas.responder(sinSilenciar, Respuesta.NO_LO_SE),
        )
        assertEquals(emptyMap(), copia.leer())

        val id = contestada()
        respuestas.responder(id, Respuesta.PUBLICIDAD)
        assertEquals(ResultadoRespuesta.Guardada(silenciado = true), respuestas.responder(id, Respuesta.NO_LO_SE))
        assertEquals(mapOf(NUMERO to MarcaNumero.SILENCIADO_A_MANO), copia.leer())

        respuestas.responder(id, Respuesta.ESTAFA)
        assertEquals(mapOf(NUMERO to MarcaNumero.ESTAFA), copia.leer())
    }

    @Test
    fun cambiarEntrePublicidadYEstafaNoVuelveASilenciarLoQueElUsuarioDeshizo() = runBlocking {
        val id = contestada()
        respuestas.responder(id, Respuesta.PUBLICIDAD)
        silenciados.dejarDeSilenciar(NUMERO)

        assertEquals(ResultadoRespuesta.Guardada(silenciado = false), respuestas.responder(id, Respuesta.ESTAFA))
        assertEquals(ResultadoRespuesta.Guardada(silenciado = false), respuestas.responder(id, Respuesta.PUBLICIDAD))
        assertEquals(emptyMap(), copia.leer())
    }

    @Test
    fun unaRespuestaNuevaVuelveASilenciar() = runBlocking {
        val id = contestada()
        respuestas.responder(id, Respuesta.PUBLICIDAD)
        silenciados.dejarDeSilenciar(NUMERO)

        // Sobre otra llamada del mismo número.
        assertEquals(
            ResultadoRespuesta.Guardada(silenciado = true),
            respuestas.responder(contestada(), Respuesta.PUBLICIDAD),
        )

        // Sobre la misma, pasando por otra respuesta.
        silenciados.dejarDeSilenciar(NUMERO)
        respuestas.responder(id, Respuesta.NO_LO_SE)
        assertEquals(ResultadoRespuesta.Guardada(silenciado = true), respuestas.responder(id, Respuesta.ESTAFA))
    }

    @Test
    fun unNumeroSinNacionalSeRespondeSinSilenciar() = runBlocking {
        val id = contestada("+33123456789")

        assertEquals(ResultadoRespuesta.Guardada(silenciado = false), respuestas.responder(id, Respuesta.ESTAFA))

        assertEquals(1, etiquetas().size)
        assertEquals(emptyList(), filasSilenciadas())
    }

    @Test
    fun noGuardaUnaRespuestaCaducadaNiQueNoToca() = runBlocking {
        val id = contestada()
        val perdida = llamadas.guardar(datos(NUMERO, llamada.toEpochMilliseconds()))
        val de400 = llamadas.guardar(datos("400123456", llamada.toEpochMilliseconds()))

        hora = llamada + Plazos.RESPUESTA + 1.milliseconds
        for (respuesta in Respuesta.entries) {
            assertEquals(ResultadoRespuesta.NoPermitida, respuestas.responder(id, respuesta), "$respuesta")
        }
        hora = llamada + Plazos.RESPUESTA
        assertEquals(ResultadoRespuesta.NoPermitida, respuestas.responder(perdida, Respuesta.PUBLICIDAD))
        assertEquals(ResultadoRespuesta.NoPermitida, respuestas.responder(de400, Respuesta.CONOCIDO))
        assertEquals(ResultadoRespuesta.NoPermitida, respuestas.responder(999, Respuesta.CONOCIDO))
        assertEquals(emptyList(), etiquetas())
        assertEquals(emptyList(), filasSilenciadas())

        assertEquals(ResultadoRespuesta.Guardada(silenciado = true), respuestas.responder(id, Respuesta.PUBLICIDAD))
    }

    @Test
    fun soloEsLocalUnConocidoSinContestar() = runBlocking {
        val contestada = contestada()
        val perdida = llamadas.guardar(datos("600000000", llamada.toEpochMilliseconds()))

        respuestas.responder(contestada, Respuesta.CONOCIDO)
        respuestas.responder(perdida, Respuesta.CONOCIDO)

        assertEquals(listOf("0 0", "1 0"), driver.filas("$SOLO_LOCAL ORDER BY evento_id", ::dos))
    }

    @Test
    fun un400QueNoEraPublicidadQuedaEnLaCopiaSinPlazoYSoloLocal() = runBlocking {
        val de400 = llamadas.guardar(datos("400123456", llamada.toEpochMilliseconds()))
        hora = llamada + Plazos.RESPUESTA * 30

        assertEquals(true, respuestas.noEraPublicidad(de400))

        assertEquals(mapOf("400123456" to MarcaNumero.NO_ES_PUBLICIDAD), copia.leer())
        assertEquals(emptyMap(), silenciados.activos.first())
        assertEquals(listOf("1 0"), driver.filas(SOLO_LOCAL, ::dos))
        assertEquals(true, esConocido("400123456"))
    }

    @Test
    fun losQueNoSonPublicidadSeLeenComoLista() = runBlocking {
        val de400 = llamadas.guardar(datos("400123456", llamada.toEpochMilliseconds()))
        assertEquals(emptySet(), respuestas.numerosQueNoSonPublicidad.first())

        respuestas.noEraPublicidad(de400)

        assertEquals(setOf("400123456"), respuestas.numerosQueNoSonPublicidad.first())
    }

    @Test
    fun noEraPublicidadSoloValeParaUn400() = runBlocking {
        val id = contestada()

        assertEquals(false, respuestas.noEraPublicidad(id))
        assertEquals(false, respuestas.noEraPublicidad(999))

        assertEquals(emptyList(), etiquetas())
    }

    @Test
    fun esConocidoMiraLaUltimaRespuestaQueDiceAlgo() = runBlocking {
        val primera = contestada()
        val segunda = contestada()
        assertEquals(false, esConocido(NUMERO))

        respuestas.responder(primera, Respuesta.CONOCIDO)
        hora += 1.minutes
        respuestas.responder(segunda, Respuesta.NO_LO_SE)
        assertEquals(true, esConocido(NUMERO))

        respuestas.responder(segunda, Respuesta.PUBLICIDAD)
        assertEquals(false, esConocido(NUMERO))
    }

    @Test
    fun unExtranjeroRespondidoComoConocidoSeReconoce() = runBlocking {
        respuestas.responder(contestada("+33123456789"), Respuesta.CONOCIDO)

        assertEquals(true, esConocido("+33123456789"))
        assertEquals(false, esConocido("+33987654321"))
    }

    @Test
    fun volverASilenciarConservaLoQueDijoElUsuario() = runBlocking {
        val id = contestada()
        respuestas.responder(id, Respuesta.ESTAFA)
        silenciados.dejarDeSilenciar(NUMERO)

        silenciados.silenciar(NUMERO, desdeMs = 5)
        assertEquals(mapOf(NUMERO to MarcaNumero.ESTAFA), copia.leer())
        assertEquals(mapOf(NUMERO to MarcaNumero.ESTAFA), silenciados.activos.first())

        respuestas.responder(id, Respuesta.CONOCIDO)
        silenciados.silenciar(NUMERO, desdeMs = 6)
        assertEquals(mapOf(NUMERO to MarcaNumero.SILENCIADO_A_MANO), copia.leer())
        assertEquals(listOf("MANUAL null"), filasSilenciadas())
    }

    @Test
    fun volverASilenciarNoRecuperaUnaMarcaQueOtraLlamadaDesmintio() = runBlocking {
        respuestas.responder(contestada(), Respuesta.PUBLICIDAD)
        hora += 1.minutes
        respuestas.responder(contestada(), Respuesta.CONOCIDO)

        silenciados.silenciar(NUMERO, desdeMs = 5)

        assertEquals(mapOf(NUMERO to MarcaNumero.SILENCIADO_A_MANO), copia.leer())
        assertEquals(listOf("MANUAL null"), filasSilenciadas())
    }

    @Test
    fun laRespuestaDeUnaLlamadaSeVeAlCambiar() = runBlocking {
        val id = contestada()
        contestada().also { respuestas.responder(it, Respuesta.ESTAFA) }
        assertEquals(null, respuestas.respuestaDe(id).first())

        respuestas.responder(id, Respuesta.PUBLICIDAD)
        assertEquals(Respuesta.PUBLICIDAD, respuestas.respuestaDe(id).first())

        respuestas.responder(id, Respuesta.NO_LO_SE)
        assertEquals(Respuesta.NO_LO_SE, respuestas.respuestaDe(id).first())
    }

    @Test
    fun siFallaElSilencioNoSeGuardaLaRespuesta() = runBlocking {
        val id = contestada()
        silenciados.silenciar("600000000", desdeMs = 1)
        falla("INSERT ON numero_silenciado")

        assertFails { respuestas.responder(id, Respuesta.PUBLICIDAD) }

        assertEquals(emptyList(), etiquetas())
        assertEquals(mapOf("600000000" to MarcaNumero.SILENCIADO_A_MANO), copia.leer())
    }

    @Test
    fun siFallaLaRespuestaNoSeTocaElSilencio() = runBlocking {
        val id = contestada()
        respuestas.responder(id, Respuesta.PUBLICIDAD)
        val antes = etiquetas()
        falla("UPDATE ON etiqueta_usuario")

        assertFails { respuestas.responder(id, Respuesta.CONOCIDO) }

        assertEquals(antes, etiquetas())
        assertEquals(mapOf(NUMERO to MarcaNumero.PUBLICIDAD), copia.leer())
        assertEquals(mapOf(NUMERO to MarcaNumero.PUBLICIDAD), silenciados.activos.first())
    }

    private suspend fun esConocido(numero: String) = respuestas.esConocido(datos(numero))

    private fun falla(cuando: String) {
        driver.execute(null, "CREATE TRIGGER corte BEFORE $cuando BEGIN SELECT RAISE(ABORT, 'corte'); END", 0)
    }

    private suspend fun contestada(numero: String = NUMERO) = llamadas.guardar(
        datos(numero, llamada.toEpochMilliseconds())
            .copy(resultado = ResultadoLlamada.CONTESTADA, duracionMs = 60_000),
    )

    private fun etiquetaDe(evento: Long): Long? {
        val consulta = "SELECT id FROM etiqueta_usuario WHERE evento_id = $evento"
        return driver.filas(consulta) { it.getLong(0) }.single()
    }

    private fun etiquetas() = driver.filas(
        "SELECT id, respuesta, instante_respuesta_ms, solo_local, enviada FROM etiqueta_usuario",
    ) { fila -> (0..4).joinToString(" ") { fila.getString(it).orEmpty() } }

    private fun filasSilenciadas() = driver.filas("SELECT origen, etiqueta_id FROM numero_silenciado", ::dos)

    private fun dos(fila: app.cash.sqldelight.db.SqlCursor) = "${fila.getString(0)} ${fila.getString(1)}"

    private companion object {
        const val NUMERO = "612345678"
        const val SOLO_LOCAL = "SELECT solo_local, enviada FROM etiqueta_usuario"
        val MARCAS = listOf(Respuesta.PUBLICIDAD to MarcaNumero.PUBLICIDAD, Respuesta.ESTAFA to MarcaNumero.ESTAFA)
    }
}
