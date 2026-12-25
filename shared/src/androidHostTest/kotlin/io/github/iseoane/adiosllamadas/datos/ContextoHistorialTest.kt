// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import io.github.iseoane.adiosllamadas.LlamadaEntrante
import io.github.iseoane.adiosllamadas.NormalizadorTelefono
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Instant

class ContextoHistorialTest {
    private val driver = driverEnMemoria()
    private val base = crearBaseDatos(driver)
    private val llamadas = RepositorioLlamadas(base, Dispatchers.Unconfined)
    private var hora = Instant.fromEpochMilliseconds(10_000)
    private val contexto =
        ContextoHistorial(
            base,
            object : Clock {
                override fun now() = hora
            },
        )

    @Test
    fun laHoraEsLaDelReloj() {
        assertEquals(hora, contexto.ahora)

        hora = Instant.fromEpochMilliseconds(20_000)

        assertEquals(hora, contexto.ahora)
    }

    @Test
    fun noVeLlamadasAnterioresAlLimite() = runBlocking {
        llamadas.guardar(datos("612345678", instanteMs = 999))
        val enElLimite = datos("612345678", instanteMs = 1_000)
        val saliente =
            datos("612345678", instanteMs = 2_000).copy(
                direccion = Direccion.SALIENTE,
                duracionMs = 7_000,
                resultadoSaliente = ResultadoSaliente.CONVERSACION,
                notificacionPregunta = true,
            )
        val idLimite = llamadas.guardar(enElLimite)
        val idSaliente = llamadas.guardar(saliente)

        assertEquals(
            listOf(EventoLlamada(idSaliente, saliente), EventoLlamada(idLimite, enElLimite)),
            contexto.eventosDesde(Instant.fromEpochMilliseconds(1_000)),
        )
    }

    @Test
    fun laRespuestaEsLaMasRecienteDelNumero() {
        assertEquals(null, respuestaPara("612345678"))

        // La última respuesta es la de la llamada más antigua: se cambió después.
        responder(eventoId = 1, numero = "612345678", respuesta = "ESTAFA", llamadaMs = 100, respuestaMs = 900)
        responder(eventoId = 2, numero = "612345678", respuesta = "CONOCIDO", llamadaMs = 500, respuestaMs = 600)
        responder(eventoId = 3, numero = "600000000", respuesta = "PUBLICIDAD", llamadaMs = 800, respuestaMs = 950)

        assertEquals(
            EtiquetaUsuario(1, 1, "612345678", Respuesta.ESTAFA, 100, 900, soloLocal = true),
            respuestaPara("612345678"),
        )
    }

    @Test
    fun noLoSeNoTapaUnaRespuestaAnterior() {
        responder(eventoId = 1, numero = "612345678", respuesta = "NO_LO_SE", llamadaMs = 100, respuestaMs = 200)
        assertEquals(null, respuestaPara("612345678"))

        responder(eventoId = 2, numero = "612345678", respuesta = "PUBLICIDAD", llamadaMs = 300, respuestaMs = 400)
        responder(eventoId = 3, numero = "612345678", respuesta = "NO_LO_SE", llamadaMs = 500, respuestaMs = 600)

        assertEquals(Respuesta.PUBLICIDAD, respuestaPara("612345678")?.respuesta)
    }

    @Test
    fun unNumeroExtranjeroSeBuscaComoLlego() = runBlocking {
        val id = llamadas.guardar(datos("+33123456789"))
        llamadas.guardar(datos("+33987654321"))
        base.etiquetaUsuarioQueries.insertar(id, null, Respuesta.ESTAFA, 100, 200, false)

        assertEquals(Respuesta.ESTAFA, respuestaPara("+33123456789")?.respuesta)
        assertEquals(null, respuestaPara("+33987654321"))
        assertEquals(null, contexto.respuestaPara(LlamadaEntrante(null, NormalizadorTelefono.normalizar(null), 0)))
    }

    private fun respuestaPara(numero: String): EtiquetaUsuario? {
        val llamada = LlamadaEntrante(numero, NormalizadorTelefono.normalizar(numero), 0)
        return contexto.respuestaPara(llamada)
    }

    private fun responder(
        eventoId: Long,
        numero: String,
        respuesta: String,
        llamadaMs: Long,
        respuestaMs: Long,
    ) {
        driver.execute(
            null,
            "INSERT INTO etiqueta_usuario " +
                "(evento_id, numero_nacional, respuesta, instante_llamada_ms, instante_respuesta_ms, solo_local) " +
                "VALUES ($eventoId, '$numero', '$respuesta', $llamadaMs, $respuestaMs, 1)",
            0,
        )
    }
}
