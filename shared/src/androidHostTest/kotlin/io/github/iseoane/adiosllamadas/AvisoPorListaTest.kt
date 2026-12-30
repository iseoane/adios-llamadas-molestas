// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.ContextoHistorial
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.Modo400
import io.github.iseoane.adiosllamadas.datos.RepositorioLista
import io.github.iseoane.adiosllamadas.datos.RepositorioLlamadas
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.crearBaseDatos
import io.github.iseoane.adiosllamadas.datos.datos
import io.github.iseoane.adiosllamadas.datos.driverEnMemoria
import io.github.iseoane.adiosllamadas.envio.ListaRemota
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
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant
import kotlin.time.TimeSource

private const val MOVIL_MARCADO = "612345678"
private const val FIJO_MARCADO = "912345678"
private const val MOTIVO = Motivos.VARIAS_PERSONAS

/** El efecto de la lista de números marcados, con el filtro, el motor y la base de verdad. */
@Suppress("TooManyFunctions") // Una por fila y por condición de la lista.
class AvisoPorListaTest {
    private val zona = { TimeZone.of("Europe/Madrid") }
    private val driver = driverEnMemoria()
    private val base = crearBaseDatos(driver)
    private val repositorio = RepositorioLlamadas(base, Dispatchers.Unconfined)
    private val lista = RepositorioLista({ base }, Dispatchers.Unconfined)
    private val motor = MotorReglas(listOf(ReglaRespuestaUsuario, ReglaCorrelacion400(zona), ReglaGeneral(zona)))
    private val respuestas = mutableListOf<RespuestaFiltrado>()
    private val avisos = mutableListOf<Aviso>()
    private val fallos = mutableListOf<Throwable>()

    // Cuántas respuestas se habían dado al sistema cada vez que se miró la lista.
    private val respondidasAlMirar = mutableListOf<Int>()
    private var ahora = Instant.fromEpochMilliseconds(0)

    // Un martes.
    private fun ms(hora: String) = LocalDateTime.parse("2026-12-22T$hora:00").toInstant(zona()).toEpochMilliseconds()

    private val contexto =
        ContextoHistorial(
            base,
            object : Clock {
                override fun now() = ahora
            },
            alFallar = { fallos.add(it) },
        )

    @Test
    fun unMovilDeLaListaSuenaEnRojoConSuMotivoAunqueEsteMarcadoParaSilenciar() {
        bajada(silenciar = setOf(MOVIL_MARCADO))

        val guardada = llamar(MOVIL_MARCADO, "14:30")

        assertEquals(listOf(RespuestaFiltrado.PERMITIR), respuestas)
        assertEquals(NivelAviso.ROJO, guardada.nivel)
        assertEquals(80, guardada.puntuacion)
        assertEquals(Categoria.SOSPECHOSA, guardada.categoria)
        assertEquals(MOTIVO, guardada.motivos.first())
        assertEquals(listOf(TipoAviso.MUY_SOSPECHOSA to MOTIVO), avisos.map { it.tipo to it.motivo })
        assertEquals(listOf(1), respondidasAlMirar)
    }

    @Test
    fun siElMovilYaDabaAvisoPorSiSoloSumaDiez() {
        antes("400123456", "10:00")
        antes("400000000", "10:05")
        antes("687654321", "10:10")
        val sinLista = motor.evaluar(entrante(MOVIL_MARCADO, "10:20"), contexto)
        bajada(avisar = setOf(MOVIL_MARCADO))

        val guardada = llamar(MOVIL_MARCADO, "10:20")

        assertTrue(sinLista.nivel != NivelAviso.NINGUNO)
        assertEquals((maxOf(sinLista.puntuacion, 80) + 10).coerceAtMost(100), guardada.puntuacion)
        assertEquals(listOf(MOTIVO) + sinLista.motivos, guardada.motivos)
    }

    @Test
    fun unMovilDeLaListaConElQueSeHabloMasDeUnMinutoSeQuedaEnAmarillo() {
        antes(MOVIL_MARCADO, "09:00", duracionMs = 61_000)
        bajada(avisar = setOf(MOVIL_MARCADO))

        val guardada = llamar(MOVIL_MARCADO, "14:30")

        assertEquals(NivelAviso.AMARILLO, guardada.nivel)
        assertEquals(MOTIVO, avisos.single().motivo)
    }

    @Test
    fun unFijoDeLaListaSinUn400AnteriorSuenaEnAmarillo() {
        bajada(avisar = setOf(FIJO_MARCADO))

        val guardada = llamar(FIJO_MARCADO, "14:30")

        assertEquals(listOf(RespuestaFiltrado.PERMITIR), respuestas)
        assertEquals(NivelAviso.AMARILLO, guardada.nivel)
        assertEquals(listOf(TipoAviso.SOSPECHOSA to MOTIVO), avisos.map { it.tipo to it.motivo })
    }

    @Test
    fun unFijoDeLaListaTrasUn400NoPasaDeAmarillo() {
        antes("400123456", "10:00")
        antes("400000000", "10:05")
        antes("687654321", "10:10")
        bajada(avisar = setOf(FIJO_MARCADO))

        val guardada = llamar(FIJO_MARCADO, "10:20")

        assertEquals(NivelAviso.AMARILLO, guardada.nivel)
        assertEquals(MOTIVO, avisos.single().motivo)
    }

    @Test
    fun deUnNumeroDeLaListaQueLaPersonaDijoQueConoceNoSeAvisa() {
        responde(Respuesta.CONOCIDO)
        bajada(avisar = setOf(MOVIL_MARCADO))

        val guardada = llamar(MOVIL_MARCADO, "14:30")

        assertEquals(NivelAviso.NINGUNO, guardada.nivel)
        assertEquals(emptyList(), guardada.motivos)
        assertEquals(emptyList(), avisos)
    }

    @Test
    fun deUnNumeroQueLaPersonaMarcoMandaSuRespuestaComoSinLista() {
        responde(Respuesta.PUBLICIDAD)
        val sinLista = motor.evaluar(entrante(MOVIL_MARCADO, "14:30"), contexto)
        bajada(avisar = setOf(MOVIL_MARCADO))

        assertEquals(sinLista, motor.evaluar(entrante(MOVIL_MARCADO, "14:30"), contexto))
    }

    @Test
    fun laListaNoTocaUn400() {
        // El servidor no puede poner un 400: se escribe en la tabla a la fuerza.
        bajada()
        base.numeroRemotoQueries.guardar("400123456", silenciar = true, version = 1)

        val guardada = llamar("400123456", "14:30")

        assertEquals(listOf(RespuestaFiltrado.SILENCIAR), respuestas)
        assertTrue(MOTIVO !in guardada.motivos)
        assertEquals(emptyList(), respondidasAlMirar)
    }

    @Test
    fun laListaCuentaJustoHastaLosCatorceDias() {
        bajada(avisar = setOf(MOVIL_MARCADO), hace = 14.days)

        assertEquals(NivelAviso.ROJO, llamar(MOVIL_MARCADO, "14:30").nivel)
    }

    @Test
    fun pasadosLosCatorceDiasLaListaNoCuenta() {
        bajada(avisar = setOf(MOVIL_MARCADO), hace = 14.days + 1.milliseconds)

        assertEquals(NivelAviso.NINGUNO, llamar(MOVIL_MARCADO, "14:30").nivel)
        assertEquals(emptyList(), avisos)
    }

    @Test
    fun unaBajadaSinCambiosRenuevaElPlazo() {
        bajada(avisar = setOf(MOVIL_MARCADO), hace = 20.days)
        bajada(completa = false)

        assertEquals(NivelAviso.ROJO, llamar(MOVIL_MARCADO, "14:30").nivel)
    }

    @Test
    fun unaListaSinFechaDeBajadaNoCuenta() {
        // Como la dejó la versión anterior: números y versión, sin fecha.
        base.numeroRemotoQueries.guardar(MOVIL_MARCADO, silenciar = false, version = 1)
        base.ajustesQueries.guardar("version_lista", "1")

        assertEquals(NivelAviso.NINGUNO, llamar(MOVIL_MARCADO, "14:30").nivel)
    }

    @Test
    fun siNoSePuedeMirarLaListaSeAvisaYSeGuardaComoSinLista() {
        antes("400123456", "10:00")
        bajada(avisar = setOf(MOVIL_MARCADO))
        driver.execute(null, "DROP TABLE numero_remoto", 0)

        val guardada = llamar(MOVIL_MARCADO, "10:20")

        assertEquals(NivelAviso.AMARILLO, guardada.nivel)
        assertTrue(MOTIVO !in guardada.motivos)
        assertEquals(listOf(TipoAviso.SOSPECHOSA), avisos.map { it.tipo })
        assertEquals(1, fallos.size)
    }

    private fun bajada(
        avisar: Set<String> = emptySet(),
        silenciar: Set<String> = emptySet(),
        completa: Boolean = true,
        hace: Duration = Duration.ZERO,
    ) = runBlocking {
        val cambios = ListaRemota(1, completa, avisar, silenciar, emptySet())
        lista.aplicar(cambios, Instant.fromEpochMilliseconds(ms("14:30")) - hace)
    }

    private fun entrante(
        numero: String,
        hora: String,
    ): LlamadaEntrante {
        ahora = Instant.fromEpochMilliseconds(ms(hora))
        return LlamadaEntrante(numero, NormalizadorTelefono.normalizar(numero), ms(hora))
    }

    private fun antes(
        numero: String,
        hora: String,
        duracionMs: Long? = null,
    ) {
        runBlocking { repositorio.guardar(datos(numero, ms(hora)).copy(duracionMs = duracionMs)) }
    }

    private fun responde(respuesta: Respuesta) {
        val evento = runBlocking { repositorio.guardar(datos(MOVIL_MARCADO, ms("09:00"))) }
        val cuando = ms("09:01")
        base.etiquetaUsuarioQueries.insertar(evento, MOVIL_MARCADO, respuesta, cuando, cuando, solo_local = false)
    }

    /** Filtra la llamada y devuelve lo que ha quedado guardado de ella. */
    private fun llamar(
        numero: String,
        hora: String,
    ): DatosEvento = runBlocking {
        ahora = Instant.fromEpochMilliseconds(ms(hora))
        val ambito = CoroutineScope(Dispatchers.Unconfined)
        val mirando =
            object : ContextoRegla by contexto {
                override fun enLista(llamada: LlamadaEntrante): Boolean {
                    respondidasAlMirar.add(respuestas.size)
                    return contexto.enLista(llamada)
                }
            }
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
                puntuar = { motor.evaluar(it, mirando) },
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
