// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.ContextoHistorial
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.Modo400
import io.github.iseoane.adiosllamadas.datos.RepositorioLlamadas
import io.github.iseoane.adiosllamadas.datos.crearBaseDatos
import io.github.iseoane.adiosllamadas.datos.datos
import io.github.iseoane.adiosllamadas.datos.driverEnMemoria
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.TimeSource

/** El filtro con el motor y la base de verdad: lo que se avisa y lo que queda guardado. */
class AvisoDeSospechaTest {
    private val zona = { TimeZone.of("Europe/Madrid") }
    private val base = crearBaseDatos(driverEnMemoria())
    private val repositorio = RepositorioLlamadas(base, Dispatchers.Unconfined)
    private val motor = MotorReglas(listOf(ReglaRespuestaUsuario, ReglaCorrelacion400(zona), ReglaGeneral(zona)))
    private val respuestas = mutableListOf<RespuestaFiltrado>()
    private val avisos = mutableListOf<Aviso>()

    // Un martes.
    private fun ms(hora: String) = LocalDateTime.parse("2026-12-22T$hora:00").toInstant(zona()).toEpochMilliseconds()

    @Test
    fun unMovilTrasUn400PerdidoEnLaMismaFranjaSuenaConNivelYMotivo() {
        antes("400123456", "10:00")

        val guardada = llamar("612345678", "10:20")

        assertEquals(listOf(RespuestaFiltrado.PERMITIR), respuestas)
        assertEquals(NivelAviso.AMARILLO, guardada.nivel)
        // Se guardan las que contaron: es lo que luego se comparte.
        assertTrue(Senal.CERCANIA_400 in guardada.senales)
        assertEquals("Recibiste una llamada 400 el mismo día, antes de esta llamada", avisos.single().motivo)
    }

    @Test
    fun unFijoEnElMismoCasoSuenaYNoPasaDeAmarillo() {
        antes("400123456", "10:00")
        antes("400000000", "10:05")
        antes("687654321", "10:10")

        val guardada = llamar("912345678", "10:20")

        assertEquals(listOf(RespuestaFiltrado.PERMITIR), respuestas)
        assertEquals(NivelAviso.AMARILLO, guardada.nivel)
        assertEquals(listOf(TipoAviso.SOSPECHOSA), avisos.map { it.tipo })
    }

    @Test
    fun unFijoSoloCercanoYEnHorarioLaboralSuenaSinAviso() {
        antes("400123456", "10:00")

        val guardada = llamar("912345678", "11:00")

        assertEquals(listOf(RespuestaFiltrado.PERMITIR), respuestas)
        assertEquals(NivelAviso.NINGUNO, guardada.nivel)
        assertEquals(emptyList(), avisos)
    }

    @Test
    fun unMovilConNivelRojoSinMarcarSuena() {
        antes("400123456", "10:00")
        antes("400000000", "10:05")
        antes("687654321", "10:10")

        val guardada = llamar("612345678", "10:20")

        assertEquals(listOf(RespuestaFiltrado.PERMITIR), respuestas)
        assertEquals(NivelAviso.ROJO, guardada.nivel)
        assertEquals(listOf(TipoAviso.MUY_SOSPECHOSA), avisos.map { it.tipo })
    }

    private fun antes(
        numero: String,
        hora: String,
    ) {
        runBlocking { repositorio.guardar(datos(numero, ms(hora))) }
    }

    /** Filtra la llamada y devuelve lo que ha quedado guardado de ella. */
    private fun llamar(
        numero: String,
        hora: String,
    ): DatosEvento = runBlocking {
        val ambito = CoroutineScope(Dispatchers.Unconfined)
        val filtro =
            FiltroLlamadas(
                ambito = ambito,
                despachadorLecturas = Dispatchers.Unconfined,
                estaEnAgenda = { false },
                leerCopiaModo = { Modo400.SILENCIAR },
                leerModo = { Modo400.SILENCIAR },
                leerCopiaMarcas = { emptyMap() },
                leerMarcas = { emptyMap() },
                leerAvisarDesconocidos = { false },
                esConocido = { false },
                puntuar = { motor.evaluar(it, ContextoHistorial(base, Clock.System)) },
                guardar = { repositorio.guardar(it) },
                completar = { id, datos -> repositorio.completar(id, datos) },
                avisador =
                object : Avisador {
                    override fun mostrar(aviso: Aviso) {
                        avisos.add(aviso)
                    }

                    override fun enlazar(
                        aviso: Aviso,
                        idLlamada: Long,
                    ) = Unit
                },
                seguimiento =
                SeguimientoLlamadas(ambito, Dispatchers.Unconfined, { Seguimiento() }, {}, { throw it }),
                alFallar = { throw it },
            )

        filtro.filtrar(numero, ms(hora), TimeSource.Monotonic.markNow()) { respuestas.add(it) }.join()

        repositorio.recientes(1).first().single().datos
    }
}
