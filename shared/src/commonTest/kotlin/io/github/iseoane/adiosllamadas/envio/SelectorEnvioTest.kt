// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.envio

import io.github.iseoane.adiosllamadas.COMERCIAL
import io.github.iseoane.adiosllamadas.FIJO
import io.github.iseoane.adiosllamadas.MOVIL
import io.github.iseoane.adiosllamadas.Motivos
import io.github.iseoane.adiosllamadas.NivelAviso
import io.github.iseoane.adiosllamadas.Plazos
import io.github.iseoane.adiosllamadas.Senal
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.Direccion
import io.github.iseoane.adiosllamadas.datos.EtiquetaUsuario
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import io.github.iseoane.adiosllamadas.evento
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

private const val ID = "0f8fad5bd9cb469fa165408677289501"

/** Las 10:20 en Madrid: las 09:20 en UTC. */
private const val LLEGADA = "2026-11-04T10:20"

class SelectorEnvioTest {
    private val selector = SelectorEnvio(Plazos)
    private val llegada = Instant.fromEpochMilliseconds(evento(MOVIL, LLEGADA).datos.instanteMs)
    private val pasadoElPlazo = llegada + 24.hours + 1.milliseconds

    private fun candidata(
        numero: String = MOVIL,
        agenda: Agenda = Agenda.NO_ESTA,
        cambiar: DatosEvento.() -> DatosEvento = { this },
    ): CandidataEnvio {
        val evento = evento(numero, LLEGADA)
        return CandidataEnvio(evento.copy(datos = evento.datos.cambiar()), ID, orden = 1, agenda = agenda)
    }

    private fun CandidataEnvio.respondida(
        respuesta: Respuesta,
        cuando: Instant = llegada + 5.minutes,
    ) = copy(
        respuesta =
        EtiquetaUsuario(
            id = 1,
            eventoId = evento.id,
            numeroNacional = evento.datos.numeroNacional,
            respuesta = respuesta,
            instanteLlamadaMs = evento.datos.instanteMs,
            instanteRespuestaMs = cuando.toEpochMilliseconds(),
            soloLocal = false,
        ),
        respuestaDelNumero = respuesta.takeIf { it != Respuesta.NO_LO_SE },
    )

    private fun decidir(
        candidata: CandidataEnvio,
        ahora: Instant = pasadoElPlazo,
        colaborarDesde: Instant? = llegada - 1.days,
    ) = selector.decidir(candidata, colaborarDesde, ahora)

    private fun sale(
        candidata: CandidataEnvio,
        ahora: Instant = pasadoElPlazo,
    ) = decidir(candidata, ahora) is DecisionEnvio.Enviar

    private fun enviada(
        candidata: CandidataEnvio,
        ahora: Instant = pasadoElPlazo,
    ) = (decidir(candidata, ahora) as DecisionEnvio.Enviar).llamada

    // Qué llamadas se comparten: una prueba por fila de la tabla de la especificación.

    @Test
    fun un400SaleSalvoQueDijeraQueNoEraPublicidad() {
        assertEquals(true, sale(candidata(COMERCIAL)))
        assertEquals(false, sale(candidata(COMERCIAL).copy(respuestaDelNumero = Respuesta.CONOCIDO)))
    }

    @Test
    fun unMovilMarcadoSaleAunqueHablaranMucho() {
        for (respuesta in LlamadaCompartida.RESPUESTAS) {
            assertEquals(true, sale(candidata().respondida(respuesta).copy(huboConversacion = true)))
        }
    }

    @Test
    fun unMovilSinMarcarSaleSalvoQueHablaranMasDeUnMinuto() {
        assertEquals(true, sale(candidata()))
        assertEquals(true, sale(candidata().respondida(Respuesta.NO_LO_SE)))
        assertEquals(false, sale(candidata().copy(huboConversacion = true)))
    }

    @Test
    fun unFijoSaleMarcadoOConAviso() {
        val conAviso = candidata(FIJO) { copy(nivel = NivelAviso.AMARILLO) }

        assertEquals(true, sale(candidata(FIJO).respondida(Respuesta.PUBLICIDAD)))
        assertEquals(true, sale(conAviso))
        assertEquals(false, sale(conAviso.copy(huboConversacion = true)))
    }

    @Test
    fun otroFijoNoSale() {
        assertEquals(false, sale(candidata(FIJO)))
        assertEquals(false, sale(candidata(FIJO).respondida(Respuesta.NO_LO_SE)))
    }

    @Test
    fun deAlguienConocidoNoSaleNingunaLlamada() {
        assertEquals(false, sale(candidata().respondida(Respuesta.CONOCIDO)))
        // Lo dijo en otra llamada del mismo número.
        val otraLlamada = candidata().respondida(Respuesta.PUBLICIDAD).copy(respuestaDelNumero = Respuesta.CONOCIDO)
        assertEquals(false, sale(otraLlamada))
        // Lo dijo de esta, aunque después marcara el número.
        val esta = candidata().respondida(Respuesta.CONOCIDO).copy(respuestaDelNumero = Respuesta.PUBLICIDAD)
        assertEquals(false, sale(esta))
    }

    @Test
    fun deLaAgendaOSinPoderMirarlaNoSaleNingunNumero() {
        for (agenda in listOf(Agenda.ESTA, Agenda.SIN_COMPROBAR)) {
            assertEquals(false, sale(candidata(MOVIL, agenda).respondida(Respuesta.PUBLICIDAD)))
            assertEquals(false, sale(candidata(COMERCIAL, agenda)))
        }
    }

    @Test
    fun unSilenciadoAManoNoSale() {
        assertEquals(false, sale(candidata().copy(silenciadoAMano = true)))
    }

    @Test
    fun ocultosExtranjerosGratuitosYDeTarificacionEspecialNoSalen() {
        for (numero in listOf("", "+33123456789", "800123456", "900123456", "803123456", "902123456", "12345")) {
            assertEquals(false, sale(candidata(numero).copy(respuestaDelNumero = Respuesta.PUBLICIDAD)), numero)
        }
    }

    @Test
    fun lasQueHizoLaPersonaNoSalen() {
        assertEquals(false, sale(candidata { copy(direccion = Direccion.SALIENTE) }))
    }

    // Cuándo salen.

    @Test
    fun soloSalenLasPosterioresAlPermiso() {
        assertEquals(DecisionEnvio.Nada, decidir(candidata(), colaborarDesde = null))
        assertEquals(DecisionEnvio.Nada, decidir(candidata(), colaborarDesde = llegada))
        assertEquals(true, decidir(candidata(), colaborarDesde = llegada - 1.milliseconds) is DecisionEnvio.Enviar)
    }

    @Test
    fun sinMarcarEsperaAQuePasenLas24HorasYSeDescartaA7Dias() {
        for (candidata in listOf(candidata(), candidata(COMERCIAL), candidata().respondida(Respuesta.NO_LO_SE))) {
            assertEquals(false, sale(candidata, llegada + 24.hours))
            assertEquals(true, sale(candidata, llegada + 24.hours + 1.milliseconds))
            assertEquals(true, sale(candidata, llegada + 24.hours + 7.days))
            assertEquals(false, sale(candidata, llegada + 24.hours + 7.days + 1.milliseconds))
        }
    }

    @Test
    fun marcadaSaleAlMomentoYSeDescartaA7Dias() {
        val respondio = llegada + 3.hours
        val marcada = candidata().respondida(Respuesta.PUBLICIDAD, respondio)

        assertEquals(true, sale(marcada, respondio))
        assertEquals(true, sale(marcada, respondio + 7.days))
        assertEquals(false, sale(marcada, respondio + 7.days + 1.milliseconds))
    }

    @Test
    fun otraLlamadaDeUnNumeroMarcadoSaleSinRespuestaYEspera() {
        val otra = candidata().copy(respuestaDelNumero = Respuesta.PUBLICIDAD, huboConversacion = true)

        assertEquals(false, sale(otra, llegada + 24.hours))
        assertNull(enviada(otra).respuesta)
    }

    // Correcciones y bajas.

    @Test
    fun loYaEnviadoNoSeRepite() {
        val marcada = candidata().respondida(Respuesta.PUBLICIDAD)
        for (candidata in listOf(candidata(), marcada)) {
            assertEquals(DecisionEnvio.Nada, decidir(candidata.copy(enviada = enviada(candidata))))
        }
    }

    @Test
    fun cambiarLaRespuestaMandaLaMismaLlamadaCorregida() {
        val primera = enviada(candidata().respondida(Respuesta.PUBLICIDAD), llegada + 6.minutes)

        val aEstafa = candidata().respondida(Respuesta.ESTAFA).copy(enviada = primera, orden = 7)
        assertEquals(primera.copy(respuesta = Respuesta.ESTAFA), enviada(aEstafa, llegada + 7.minutes))

        // Ya no la marca, pero de un móvil sin marcar también se comparte la llamada.
        val aNoLoSe = candidata().respondida(Respuesta.NO_LO_SE).copy(enviada = primera)
        assertEquals(primera.copy(respuesta = null), enviada(aNoLoSe, llegada + 7.minutes))
    }

    @Test
    fun seDaDeBajaLoEnviadoQueYaNoSeCompartiria() {
        val marcada = candidata(FIJO).respondida(Respuesta.PUBLICIDAD)
        val enviada = enviada(marcada)

        val yaNo =
            listOf(
                marcada.respondida(Respuesta.CONOCIDO),
                marcada.respondida(Respuesta.NO_LO_SE),
                marcada.copy(agenda = Agenda.ESTA),
                marcada.copy(silenciadoAMano = true),
                marcada.copy(respuestaDelNumero = Respuesta.CONOCIDO, agenda = Agenda.SIN_COMPROBAR),
            )
        for (candidata in yaNo) {
            val conEnvio = candidata.copy(enviada = enviada)
            assertEquals(DecisionEnvio.DarDeBaja, decidir(conEnvio))
            // Es borrar, no compartir: también sin permiso y mucho después.
            assertEquals(DecisionEnvio.DarDeBaja, decidir(conEnvio, llegada + 80.days, colaborarDesde = null))
        }
    }

    @Test
    fun loEnviadoSigueAunqueSeQuiteElPermisoONoSePuedaMirarLaAgenda() {
        val marcada = candidata().respondida(Respuesta.ESTAFA)
        val pendiente = marcada.copy(enviada = enviada(candidata()))

        assertEquals(DecisionEnvio.Nada, decidir(pendiente, colaborarDesde = null))
        assertEquals(DecisionEnvio.Nada, decidir(pendiente.copy(agenda = Agenda.SIN_COMPROBAR)))
        // Al volver a dar el permiso, lo enviado antes se sigue pudiendo corregir.
        assertEquals(true, decidir(pendiente, colaborarDesde = llegada + 1.hours) is DecisionEnvio.Enviar)
    }

    // Con qué datos.

    @Test
    fun llevaLaHoraEnUtcYElPuestoQueLeToca() {
        val llamada = enviada(candidata().copy(orden = 3))

        assertEquals(ID, llamada.id)
        assertEquals(MOVIL, llamada.numero)
        assertEquals("2026-11-04T09", llamada.hora)
        assertEquals(3, llamada.orden)
    }

    @Test
    fun deLaDuracionSoloSeDiceElTramo() {
        fun tramo(duracionMs: Long?) = enviada(candidata { copy(duracionMs = duracionMs) }).conversacion

        assertEquals(ConversacionCompartida.NINGUNA, tramo(null))
        assertEquals(ConversacionCompartida.NINGUNA, tramo(4_999))
        assertEquals(ConversacionCompartida.CORTA, tramo(5_000))
        assertEquals(ConversacionCompartida.CORTA, tramo(60_000))
        assertEquals(ConversacionCompartida.LARGA, tramo(60_001))
    }

    @Test
    fun elTimbreVaEnSegundosRedondeadosYConTope() {
        fun timbre(timbreMs: Long?) = enviada(candidata { copy(timbreMs = timbreMs) }).timbreSegundos

        assertNull(timbre(null))
        assertEquals(12, timbre(12_499))
        assertEquals(13, timbre(12_500))
        assertEquals(300, timbre(900_000))
    }

    @Test
    fun trasUnaRenovacionNoSeVuelveAContarLaRespuesta() {
        val marcada = candidata().respondida(Respuesta.PUBLICIDAD)

        assertEquals(Respuesta.PUBLICIDAD, enviada(marcada).respuesta)
        assertNull(enviada(marcada.copy(yaMarcadoConOtroIdentificador = true)).respuesta)
    }

    @Test
    fun laPuntuacionSeOmiteSiCuentaAlgoQueNoSeComparte() {
        val normales = setOf(Senal.CERCANIA_400, Senal.MISMA_FRANJA)
        val candidata = candidata { copy(puntuacion = 45) }.copy(senales = normales)
        assertEquals(45, enviada(candidata).puntuacion)
        assertEquals(normales, enviada(candidata).senales)

        for (reservada in listOf(Senal.DEVOLUCION_SIN_EXITO, Senal.CONVERSACION_REAL)) {
            val llamada = enviada(candidata.copy(senales = normales + reservada))
            assertNull(llamada.puntuacion)
            assertEquals(normales, llamada.senales)
        }
        for (motivo in listOf(Motivos.MARCASTE_PUBLICIDAD, Motivos.MARCASTE_ESTAFA)) {
            val yaMarcado = candidata { copy(puntuacion = 100, motivos = listOf(motivo)) }
            assertNull(enviada(yaMarcado).puntuacion)
        }
    }
}

class OrdenEnSuHoraTest {
    private fun recibida(
        id: Long,
        hora: String,
        numero: String = MOVIL,
    ) = evento(numero, hora, ResultadoLlamada.PERDIDA).copy(id = id)

    @Test
    fun cuentaLasAnterioresDeSuMismaHora() {
        val otraHora = recibida(1, "2026-11-04T09:59")
        val primera = recibida(2, "2026-11-04T10:00")
        val segunda = recibida(3, "2026-11-04T10:30", FIJO)
        val tercera = recibida(4, "2026-11-04T10:59")
        val recibidas = listOf(tercera, otraHora, segunda, primera)

        assertEquals(listOf(1, 2, 3), listOf(primera, segunda, tercera).map { ordenEnSuHora(it, recibidas) })
        assertEquals(1, ordenEnSuHora(otraHora, recibidas))
    }

    @Test
    fun aLaMismaHoraExactaMandaElIdentificador() {
        val una = recibida(1, "2026-11-04T10:30")
        val otra = recibida(2, "2026-11-04T10:30")

        assertEquals(1, ordenEnSuHora(una, listOf(otra, una)))
        assertEquals(2, ordenEnSuHora(otra, listOf(otra, una)))
    }

    @Test
    fun noCuentaLasQueHizoLaPersona() {
        val primera = recibida(1, "2026-11-04T10:00")
        val saliente = primera.copy(datos = primera.datos.copy(direccion = Direccion.SALIENTE))
        val recibida = recibida(2, "2026-11-04T10:30")

        assertEquals(1, ordenEnSuHora(recibida, listOf(saliente, recibida)))
    }
}
