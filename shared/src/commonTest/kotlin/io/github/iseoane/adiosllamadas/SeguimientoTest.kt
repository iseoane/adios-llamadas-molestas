// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.Direccion
import io.github.iseoane.adiosllamadas.datos.ModoAplicado
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private const val ID = 7L
private const val LLEGADA = 1_000_000L

@Suppress("TooManyFunctions") // Una función por caso, más las que montan la secuencia.
class SeguimientoTest {
    @Test
    fun laQueSuenaYNadieCogeEsPerdida() {
        val final = recorrer(evento(ResultadoLlamada.DESCONOCIDO), sonando(100), reposo(9_100))

        assertEquals(EstadoFinal(ResultadoLlamada.PERDIDA, 9_000), final)
    }

    @Test
    fun laSilenciadaSigueSilenciadaOPasaAContestada() {
        val silenciada = evento(ResultadoLlamada.SILENCIADA)

        assertEquals(
            EstadoFinal(ResultadoLlamada.SILENCIADA, 70_000),
            recorrer(silenciada, sonando(100), reposo(70_100)),
        )
        assertEquals(
            EstadoFinal(ResultadoLlamada.CONTESTADA, 4_000),
            recorrer(silenciada, sonando(100), descolgado(4_100)),
        )
    }

    @Test
    fun laContestadaGuardaAlTerminarLoQueSeHaHablado() {
        val final = recorrer(evento(), sonando(100), descolgado(4_100), reposo(24_100))

        assertEquals(EstadoFinal(ResultadoLlamada.CONTESTADA, 4_000, duracionMs = 20_000), final)
    }

    @Test
    fun laDuracionNoDependeDeCuandoSeGuardaElEvento() {
        val pasos = listOf(sonando(100), descolgado(4_100), reposo(24_100))
        val esperada = EstadoFinal(ResultadoLlamada.CONTESTADA, 4_000, duracionMs = 20_000)

        for (guardadoTras in 0..pasos.size) {
            assertEquals(Actualizacion(ID, esperada), seguir(evento(), pasos, guardadoTras), "$guardadoTras")
        }
    }

    @Test
    fun loQueNoSePuedeMedirNoTieneDuracion() {
        val contestada = EstadoFinal(ResultadoLlamada.CONTESTADA, 4_000)
        // Sin RINGING.
        assertNull(recorrer(evento(), descolgado(4_000), reposo(24_000))?.duracionMs)
        // El reloj ha ido hacia atrás, o ha pasado más de lo que dura una conversación.
        assertEquals(contestada, recorrer(evento(), sonando(100), descolgado(4_100), reposo(1_000)))
        assertEquals(contestada, recorrer(evento(), sonando(100), descolgado(4_100), reposo(90_000_000)))
    }

    @Test
    fun conOtraLlamadaEnMedioDeLaConversacionLaDuracionQuedaNula() {
        val contestada = EstadoFinal(ResultadoLlamada.CONTESTADA, 4_000)
        val inicio = arrayOf(sonando(100), descolgado(4_100))
        // La segunda suena y la cuelga quien llama, o se contesta.
        assertEquals(contestada, recorrer(evento(), *inicio, sonando(8_000), descolgado(12_000), reposo(20_000)))
        assertEquals(contestada, recorrer(evento(), *inicio, sonando(8_000), reposo(20_000)))
        // Un descolgado repetido: falta el fin de la primera o hay otra llamada.
        assertEquals(contestada, recorrer(evento(), *inicio, descolgado(9_000), reposo(20_000)))
    }

    @Test
    fun unaLlamadaQueLlegaMientrasSeHablaNoDejaDuracionEnNingunaDeLasDos() {
        var seguimiento = Seguimiento().alLlegar(evento()).alGuardar(LLEGADA, ID).seguimiento
        for ((estado, ahora) in listOf(sonando(100), descolgado(4_100))) {
            seguimiento = seguimiento.alCambiar(estado, ahora).seguimiento
        }

        // La segunda es de un desconocido, que tendría evento, o de un contacto.
        for (segunda in listOf(evento(instanteMs = LLEGADA + 8_000), null)) {
            val conSegunda = seguimiento.alLlegar(segunda).alGuardar(LLEGADA + 8_000, ID + 1)
            assertNull(conSegunda.actualizacion)
            assertNull(conSegunda.seguimiento.alCambiar(EstadoTelefono.EN_REPOSO, LLEGADA + 20_000).actualizacion)
        }
    }

    @Test
    fun laOtraLlamadaNoQuitaElResultadoDeLaQueAunNoEstabaGuardada() {
        val pasos = listOf(sonando(100), descolgado(4_100), sonando(8_000))

        assertEquals(
            Actualizacion(ID, EstadoFinal(ResultadoLlamada.CONTESTADA, 4_000)),
            seguir(evento(), pasos, guardadoTras = pasos.size),
        )
    }

    @Test
    fun contestadaSinRingingNoTieneTimbre() {
        val final = recorrer(evento(ResultadoLlamada.DESCONOCIDO), descolgado(4_000))

        assertEquals(EstadoFinal(ResultadoLlamada.CONTESTADA, null), final)
    }

    @Test
    fun elResultadoNoDependeDeQuienLlegaAntesElGuardadoOElEstado() {
        val pasos = listOf(sonando(100), reposo(5_100))
        val guardadoAntes = seguir(evento(), pasos, guardadoTras = 0)

        assertEquals(guardadoAntes, seguir(evento(), pasos, guardadoTras = 1))
        assertEquals(guardadoAntes, seguir(evento(), pasos, guardadoTras = 2))
        assertEquals(Actualizacion(ID, EstadoFinal(ResultadoLlamada.PERDIDA, 5_000)), guardadoAntes)
    }

    @Test
    fun unEstadoDeOtraLlamadaNoCambiaNada() {
        // Sin fin: el segundo RINGING es de otra llamada.
        assertNull(recorrer(evento(), sonando(100), sonando(20_000), descolgado(25_000)))
        // RINGING mucho después de la llegada.
        assertNull(recorrer(evento(), sonando(60_000), reposo(65_000)))
        // Fin sin RINGING.
        assertNull(recorrer(evento(), reposo(5_000)))
        // Fin o respuesta más tarde de lo que puede sonar una llamada.
        assertNull(recorrer(evento(), sonando(100), reposo(600_000)))
        assertNull(recorrer(evento(), descolgado(600_000)))
        // El reloj ha ido hacia atrás.
        assertNull(recorrer(evento(), sonando(-5_000), reposo(1_000)))
    }

    @Test
    fun unaLlamadaNuevaDescartaLoPendiente() {
        val pendiente = Seguimiento().alLlegar(evento())

        assertNull(pendiente.alLlegar(null).pendiente)
        assertNull(pendiente.alLlegar(evento(ResultadoLlamada.RECHAZADA)).pendiente)
        val segunda = pendiente.alLlegar(evento(instanteMs = LLEGADA + 1))
        assertNull(segunda.alGuardar(LLEGADA, ID).seguimiento.pendiente?.id)
    }

    @Test
    fun conElTelefonoEnOtraLlamadaNoSeSigue() {
        val hablando = Seguimiento().alCambiar(EstadoTelefono.DESCOLGADO, LLEGADA).seguimiento

        assertNull(hablando.alLlegar(evento()).pendiente)
        val libre = hablando.alCambiar(EstadoTelefono.EN_REPOSO, LLEGADA).seguimiento
        assertEquals(LLEGADA, libre.alLlegar(evento()).pendiente?.instanteMs)
    }

    @Test
    fun laQueLlegaMientrasSuenaOtraNoRecibeSuRespuesta() {
        val contacto = Seguimiento().alLlegar(null)
        val desconocida = Seguimiento().alLlegar(evento(instanteMs = LLEGADA - 5_000))

        for (primera in listOf(contacto, desconocida)) {
            val sonando = primera.alCambiar(EstadoTelefono.SONANDO, LLEGADA - 4_000).seguimiento
            val conSegunda = sonando.alLlegar(evento()).alGuardar(LLEGADA, ID).seguimiento

            assertNull(conSegunda.alCambiar(EstadoTelefono.DESCOLGADO, LLEGADA + 1_000).actualizacion)
            assertNull(conSegunda.alCambiar(EstadoTelefono.EN_REPOSO, LLEGADA + 1_000).actualizacion)
        }
    }

    private fun sonando(tras: Long) = EstadoTelefono.SONANDO to LLEGADA + tras

    private fun descolgado(tras: Long) = EstadoTelefono.DESCOLGADO to LLEGADA + tras

    private fun reposo(tras: Long) = EstadoTelefono.EN_REPOSO to LLEGADA + tras

    private fun recorrer(
        evento: DatosEvento,
        vararg pasos: Pair<EstadoTelefono, Long>,
    ) = seguir(evento, pasos.toList(), guardadoTras = 0)?.final

    /** La última actualización que sale de la secuencia, con el evento guardado tras [guardadoTras] estados. */
    private fun seguir(
        evento: DatosEvento,
        pasos: List<Pair<EstadoTelefono, Long>>,
        guardadoTras: Int,
    ): Actualizacion? {
        var seguimiento = Seguimiento().alLlegar(evento)
        val actualizaciones = mutableListOf<Actualizacion>()

        fun aplicar(transicion: Transicion) {
            seguimiento = transicion.seguimiento
            transicion.actualizacion?.let(actualizaciones::add)
        }
        for (indice in 0..pasos.size) {
            if (indice == guardadoTras) aplicar(seguimiento.alGuardar(evento.instanteMs, ID))
            pasos.getOrNull(indice)?.let { aplicar(seguimiento.alCambiar(it.first, it.second)) }
        }
        return actualizaciones.lastOrNull()
    }

    private fun evento(
        resultado: ResultadoLlamada = ResultadoLlamada.DESCONOCIDO,
        instanteMs: Long = LLEGADA,
    ) = DatosEvento(
        numeroOriginal = "612345678",
        numeroNacional = "612345678",
        tipoNumero = TipoNumero.MOVIL,
        direccion = Direccion.ENTRANTE,
        instanteMs = instanteMs,
        timbreMs = null,
        resultado = resultado,
        modoAplicado = ModoAplicado.NINGUNO,
        puntuacion = 0,
        categoria = Categoria.NINGUNA,
        motivos = emptyList(),
    )
}
