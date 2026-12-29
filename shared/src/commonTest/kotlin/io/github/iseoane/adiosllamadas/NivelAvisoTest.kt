// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import io.github.iseoane.adiosllamadas.datos.ResultadoSaliente
import kotlin.test.Test
import kotlin.test.assertEquals

class NivelAvisoTest {
    private val motor =
        MotorReglas(listOf(ReglaRespuestaUsuario, ReglaCorrelacion400 { MADRID }, ReglaGeneral { MADRID }))
    private val tres = setOf(Senal.CERCANIA_400, Senal.MISMA_FRANJA, Senal.HORARIO_LABORAL)
    private val comercial = evento(COMERCIAL, "2026-11-04T06:00")

    @Test
    fun losUmbralesSonTreintaYMasDeSesenta() {
        val casos =
            mapOf(
                29 to NivelAviso.NINGUNO,
                30 to NivelAviso.AMARILLO,
                60 to NivelAviso.AMARILLO,
                61 to NivelAviso.ROJO,
            )

        casos.forEach { (puntos, nivel) ->
            assertEquals(nivel, nivelDeAviso(TipoNumero.MOVIL, puntos, tres, false), "$puntos")
        }
    }

    @Test
    fun elRojoPideTresSenalesAFavor() {
        val dos = setOf(Senal.CERCANIA_400, Senal.MISMA_FRANJA)
        val dosYDosEnContra = dos + Senal.CONVERSACION_REAL + Senal.NOCHE_O_FIN_DE_SEMANA

        assertEquals(NivelAviso.AMARILLO, nivelDeAviso(TipoNumero.MOVIL, 100, dos, false))
        assertEquals(NivelAviso.AMARILLO, nivelDeAviso(TipoNumero.MOVIL, 100, dosYDosEnContra, false))
        assertEquals(NivelAviso.ROJO, nivelDeAviso(TipoNumero.MOVIL, 100, tres, false))
    }

    @Test
    fun laSumaMaximaSeLimitaACienYEsRojaSoloEnUnMovil() {
        val movil = evaluar(todoEnContraDe(MOVIL), llamada(MOVIL))
        val fijo = evaluar(todoEnContraDe(FIJO), llamada(FIJO))

        assertEquals(100, movil.puntuacion)
        assertEquals(NivelAviso.ROJO, movil.nivel)
        assertEquals(100, fijo.puntuacion)
        assertEquals(NivelAviso.AMARILLO, fijo.nivel)
        assertEquals(Senal.entries.filter { it.aFavor }.toSet(), fijo.senales)
        assertEquals(Categoria.SOSPECHOSA, fijo.categoria)
    }

    @Test
    fun unNumeroConElQueSeHabloMasDeUnMinutoNoPasaDeAmarillo() {
        fun habladoDurante(duracionMs: Long) = evaluar(
            todoEnContraDe(MOVIL) +
                evento(MOVIL, "2026-11-01T10:00", ResultadoLlamada.CONTESTADA, duracionMs = duracionMs),
            llamada(MOVIL),
        )

        val conversado = habladoDurante(60_001)
        val justo = habladoDurante(60_000)

        val sinLaDevolucion = Senal.entries.filter { it.aFavor && it != Senal.DEVOLUCION_SIN_EXITO }.toSet()
        assertEquals(sinLaDevolucion + Senal.CONVERSACION_REAL, conversado.senales)
        assertEquals(true, conversado.puntuacion > UmbralesAviso.ROJO_DESDE_MAS_DE)
        assertEquals(NivelAviso.AMARILLO, conversado.nivel)
        assertEquals(NivelAviso.ROJO, justo.nivel)
    }

    @Test
    fun laDevolucionCambiaElNivelDeLaSiguienteLlamada() {
        fun tras(resultado: ResultadoSaliente) = evaluar(
            todoEnContraDe(MOVIL).map {
                val anotado = resultado.takeIf { _ -> it.datos.resultadoSaliente != null }
                it.copy(datos = it.datos.copy(resultadoSaliente = anotado))
            },
            llamada(MOVIL),
        )

        val poco = tras(ResultadoSaliente.DESCONOCIDO)
        val conversacion = tras(ResultadoSaliente.CONVERSACION)

        assertEquals(false, Senal.DEVOLUCION_SIN_EXITO in poco.senales || Senal.CONVERSACION_REAL in poco.senales)
        assertEquals(NivelAviso.ROJO, poco.nivel)
        assertEquals(true, conversacion.puntuacion > UmbralesAviso.ROJO_DESDE_MAS_DE)
        assertEquals(NivelAviso.AMARILLO, conversacion.nivel)
    }

    @Test
    fun unFijoConSoloLasSenalesDelConjuntoNoRecibeAviso() {
        val historial =
            listOf(
                evento(COMERCIAL, "2026-11-04T05:00"),
                evento(COMERCIAL, "2026-11-04T06:00"),
                evento(OTRO_MOVIL, "2026-11-04T07:00"),
                evento(OTRO_FIJO, "2026-11-04T07:00"),
            )
        val delConjunto =
            setOf(Senal.CERCANIA_400, Senal.HORARIO_LABORAL, Senal.EL_400_PARA, Senal.VARIOS_NUMEROS)

        val fijo = evaluar(historial, llamada(FIJO))

        assertEquals(delConjunto, fijo.senales)
        assertEquals(62, fijo.puntuacion)
        assertEquals(NivelAviso.NINGUNO, fijo.nivel)
    }

    @Test
    fun unFijoConSoloCercaniaYHorarioNoRecibeAviso() {
        val fijo = evaluar(listOf(comercial), llamada(FIJO))
        val movil = evaluar(listOf(comercial), llamada(MOVIL))

        assertEquals(37, fijo.puntuacion)
        assertEquals(NivelAviso.NINGUNO, fijo.nivel)
        assertEquals(Categoria.NINGUNA, fijo.categoria)
        assertEquals(NivelAviso.AMARILLO, movil.nivel)
    }

    @Test
    fun unFijoRecibeAvisoConCualquierSenalPropia() {
        val senalesPropias =
            mapOf(
                Senal.MISMA_FRANJA to listOf(evento(COMERCIAL, "2026-11-03T10:10")),
                Senal.MISMO_TIMBRE to
                    listOf(
                        evento(COMERCIAL, "2026-11-04T05:00", timbreMs = 20_000),
                        evento(FIJO, "2026-11-02T18:00", timbreMs = 20_000),
                    ),
                Senal.INTERVALOS_REGULARES to
                    listOf(
                        evento(FIJO, "2026-11-02T10:00", ResultadoLlamada.CONTESTADA),
                        evento(FIJO, "2026-11-03T10:00", ResultadoLlamada.CONTESTADA),
                    ),
                Senal.DEVOLUCION_SIN_EXITO to
                    listOf(devuelta(FIJO, "2026-11-03T12:00", ResultadoSaliente.SIN_RESPUESTA)),
            )

        senalesPropias.forEach { (senal, eventos) ->
            val fijo = evaluar(eventos + comercial, llamada(FIJO))

            assertEquals(true, senal in fijo.senales, "$senal")
            assertEquals(NivelAviso.AMARILLO, fijo.nivel, "$senal")
        }
    }

    @Test
    fun unFijoConSenalPropiaNecesitaLlegarATreinta() {
        val senales = setOf(Senal.CERCANIA_400, Senal.MISMA_FRANJA)

        assertEquals(NivelAviso.NINGUNO, nivelDeAviso(TipoNumero.GEOGRAFICO, 29, senales, false))
        assertEquals(NivelAviso.AMARILLO, nivelDeAviso(TipoNumero.GEOGRAFICO, 30, senales, false))
    }

    @Test
    fun unFijoSinUn400PrevioNoRecibeAviso() {
        val historial = todoEnContraDe(FIJO).filterNot { it.datos.tipoNumero == TipoNumero.COMERCIAL_400 }

        val fijo = evaluar(historial, llamada(FIJO))

        assertEquals(30, fijo.puntuacion)
        assertEquals(NivelAviso.NINGUNO, fijo.nivel)
        assertEquals(NivelAviso.AMARILLO, evaluar(todoEnContraDe(MOVIL).filterNot(::es400), llamada()).nivel)
    }

    @Test
    fun losGratuitosYDeTarifaEspecialNoSePuntuan() {
        listOf("800123456", "900123456", "807123456").forEach {
            assertEquals(Evaluacion.SIN_OPINION, evaluar(todoEnContraDe(it), llamada(it)), it)
        }
    }

    @Test
    fun unConocidoNoRecibeNivelSumenLoQueSumenLasSenales() {
        val evaluacion = evaluar(todoEnContraDe(MOVIL), llamada(), mapOf(MOVIL to Respuesta.CONOCIDO))

        assertEquals(Evaluacion.SIN_OPINION, evaluacion)
    }

    @Test
    fun loQueDiceElUsuarioDeUnFijoEsRojo() {
        val evaluacion = evaluar(emptyList(), llamada(FIJO), mapOf(FIJO to Respuesta.PUBLICIDAD))

        assertEquals(NivelAviso.ROJO, evaluacion.nivel)
    }

    @Test
    fun loQueMarcoElUsuarioNoLoRebajaNada() {
        // Un sábado por la noche, después de haber hablado minuto y medio.
        val historial =
            listOf(evento(MOVIL, "2026-11-03T12:00", ResultadoLlamada.CONTESTADA, duracionMs = 90_000))
        val entrante = llamada(hora = "2026-11-07T22:00")

        listOf(Respuesta.PUBLICIDAD, Respuesta.ESTAFA).forEach {
            val evaluacion = evaluar(historial, entrante, mapOf(MOVIL to it))

            assertEquals(100, evaluacion.puntuacion, "$it")
            assertEquals(NivelAviso.ROJO, evaluacion.nivel, "$it")
            assertEquals(emptySet(), evaluacion.senales, "$it")
        }
    }

    @Test
    fun unRepartidorQueInsisteNoPasaARojo() {
        val historial =
            listOf(
                evento(COMERCIAL, "2026-11-04T09:40"),
                evento(COMERCIAL, "2026-11-04T09:50"),
                evento(MOVIL, "2026-11-04T09:55"),
            )

        assertEquals(NivelAviso.AMARILLO, evaluar(historial, llamada()).nivel)
    }

    @Test
    fun unCentroDeSaludQueInsisteNoRecibeAviso() {
        val historial = listOf(comercial, evento(FIJO, "2026-11-04T09:56"), evento(FIJO, "2026-11-04T09:58"))

        assertEquals(NivelAviso.NINGUNO, evaluar(historial, llamada(FIJO)).nivel)
    }

    @Test
    fun elTotalNoBajaDeCero() {
        val historial =
            listOf(evento(MOVIL, "2026-11-03T12:00", ResultadoLlamada.CONTESTADA, duracionMs = 90_000))

        assertEquals(0, evaluar(historial, llamada()).puntuacion)
    }

    @Test
    fun lasReglasCompartenUnaSolaConsultaDelHistorial() {
        val contexto = HistorialDePrueba(todoEnContraDe(MOVIL))

        motor.evaluar(llamada(), contexto)

        assertEquals(1, contexto.consultas)
    }

    @Test
    fun losMotivosDeUnFijoNoHablanDePublicidadNiDeLaNorma() {
        val motivos = evaluar(todoEnContraDe(FIJO), llamada(FIJO)).motivos
        val palabras = "móvil|publicidad|comercial|norma|ilegal|incumpl|permitid|estafa|ayer|hoy"
        val prohibido = Regex(palabras, RegexOption.IGNORE_CASE)

        assertEquals(8, motivos.size)
        assertEquals(emptyList(), motivos.filter { prohibido.containsMatchIn(it) })
    }

    private fun EventoLlamada.conTimbre(ms: Long) = copy(datos = datos.copy(timbreMs = ms))

    private fun es400(evento: EventoLlamada) = evento.datos.tipoNumero == TipoNumero.COMERCIAL_400

    // Todas las señales a favor a la vez para una llamada de [numero] a las [AHORA].
    private fun todoEnContraDe(numero: String) = listOf(
        evento(numero, "2026-11-02T10:00", timbreMs = 20_000),
        devuelta(numero, "2026-11-03T10:00", ResultadoSaliente.SIN_TONO).conTimbre(20_000),
        evento(COMERCIAL, "2026-11-04T09:40", timbreMs = 20_000),
        evento(COMERCIAL, "2026-11-04T09:50", timbreMs = 20_000),
        evento(OTRO_MOVIL, "2026-11-04T09:55"),
        evento(TERCER_MOVIL, "2026-11-04T09:56"),
    )

    private fun evaluar(
        historial: List<EventoLlamada>,
        entrante: LlamadaEntrante,
        respuestas: Map<String, Respuesta> = emptyMap(),
    ) = motor.evaluar(entrante, HistorialDePrueba(historial, respuestas))
}
