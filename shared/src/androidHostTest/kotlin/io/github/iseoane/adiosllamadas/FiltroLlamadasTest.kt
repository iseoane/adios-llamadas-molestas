// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.MarcaNumero
import io.github.iseoane.adiosllamadas.datos.Modo400
import io.github.iseoane.adiosllamadas.datos.ModoAplicado
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import io.github.iseoane.adiosllamadas.historial.motivosDelAviso
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

@Suppress("TooManyFunctions") // Una función por caso, más las que montan el filtro.
class FiltroLlamadasTest {
    private val ambito = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // Retiene las consultas «lentas» hasta que acaba la prueba, como una consulta que no vuelve.
    private val atasco = CountDownLatch(1)
    private val pasos = CopyOnWriteArrayList<String>()
    private val guardados = CopyOnWriteArrayList<DatosEvento>()
    private val fallos = CopyOnWriteArrayList<Throwable>()
    private val avisos = CopyOnWriteArrayList<Aviso>()
    private val enlaces = CopyOnWriteArrayList<Pair<Aviso, Long>>()

    @Volatile
    private var seguido = Seguimiento()

    @AfterTest
    fun soltar() {
        atasco.countDown()
        ambito.cancel()
    }

    @Test
    fun respondeAntesDeGuardar() {
        filtrar()

        assertEquals(listOf("SILENCIAR", "guardado"), pasos)
        assertEquals(ModoAplicado.SILENCIAR, guardados.single().modoAplicado)
    }

    @Test
    fun conLaAgendaRotaSoloSeTrataEl400() {
        filtrar(agenda = { error("agenda") })
        filtrar(numero = "612345678", agenda = { error("agenda") })

        assertEquals(listOf("SILENCIAR", "guardado", "PERMITIR"), pasos)
        assertEquals(2, fallos.size)
    }

    @Test
    fun conLaAgendaAtascadaRespondeAlVencerElPlazoConElModoLeido() {
        filtrar(numero = "612345678", agenda = { esperar() })
        filtrar(agenda = { esperar() })

        assertEquals(listOf("PERMITIR", "SILENCIAR", "guardado"), pasos)
    }

    @Test
    fun elPlazoCuentaDesdeQueLlegaLaLlamada() {
        // Con el plazo ya gastado antes de empezar, no espera a las consultas.
        filtrar(agenda = { esperar() }, llegada = TimeSource.Monotonic.markNow() - 1.minutes)

        assertEquals("PERMITIR", pasos.first())
    }

    @Test
    fun conCopiaDelModoSeFrenaAunqueElPlazoYaHayaPasado() {
        filtrar(
            agenda = { esperar() },
            copiaModo = { Modo400.RECHAZAR },
            modo = { error("no hay que mirar la base") },
            llegada = TimeSource.Monotonic.markNow() - 1.minutes,
        )

        assertEquals(listOf("COLGAR", "guardado"), pasos)
        assertEquals(emptyList(), fallos)
    }

    @Test
    fun conCopiaDelModoElContactoSuena() {
        filtrar(agenda = { true }, copiaModo = { Modo400.RECHAZAR })

        assertEquals(listOf("PERMITIR"), pasos)
    }

    @Test
    fun siFallaLaCopiaDelModoValeLaBase() {
        filtrar(copiaModo = { error("disco") }, modo = { Modo400.RECHAZAR })

        assertEquals("COLGAR", pasos.first())
    }

    @Test
    fun conElModoAtascadoOConErrorElNumeroSuena() {
        filtrar(modo = {
            esperar()
            Modo400.RECHAZAR
        })
        filtrar(modo = { error("base") })

        assertEquals(listOf("PERMITIR", "guardado", "PERMITIR", "guardado"), pasos)
        assertEquals(listOf(ModoAplicado.NINGUNO, ModoAplicado.NINGUNO), guardados.map { it.modoAplicado })
    }

    @Test
    fun unFalloAlGuardarOAlResponderNoRepiteLaRespuestaNiSale() {
        filtrar(guardar = { error("base") })
        filtrar(responder = {
            pasos.add(it.name)
            error("sistema")
        })

        assertEquals(listOf("SILENCIAR", "SILENCIAR", "guardado"), pasos)
        assertEquals(2, fallos.size)
    }

    @Test
    fun avisaDespuesDeResponderYEnlazaElAvisoConLaLlamadaGuardada() {
        filtrar()

        val aviso = Aviso(TipoAviso.SILENCIADA, "400 123 456", 0)
        assertEquals(listOf(aviso), avisos)
        assertEquals(listOf(aviso to ID_GUARDADO), enlaces)
    }

    @Test
    fun conElGuardadoAtascadoElAvisoSaleIgual() {
        val avisado = CountDownLatch(1)

        // El guardado solo acaba cuando ya se ha avisado: si el aviso lo esperara, no llegaría.
        filtrar(
            guardar = {
                if (avisado.await(ESPERA_MAXIMA_S, TimeUnit.SECONDS)) pasos.add("guardado")
            },
            alAvisar = { avisado.countDown() },
        )

        assertEquals(listOf("SILENCIAR", "guardado"), pasos)
    }

    @Test
    fun siElGuardadoFallaAvisaSinEnlazar() {
        filtrar(guardar = { error("base") })

        assertEquals(listOf(TipoAviso.SILENCIADA), avisos.map { it.tipo })
        assertEquals(emptyList(), enlaces)
    }

    @Test
    fun siEl400AcabaSonandoElAvisoNoDiceQueSeFreno() {
        filtrar(modo = { error("base") })
        filtrar(responder = { error("sistema") })

        assertEquals(listOf(TipoAviso.PUBLICIDAD, TipoAviso.PUBLICIDAD), avisos.map { it.tipo })
    }

    @Test
    fun siResponderFallaSeGuardaYSeSigueComoUnaQueSono() {
        filtrar(responder = { error("sistema") })

        assertEquals(ResultadoLlamada.DESCONOCIDO, guardados.single().resultado)
        assertEquals(ModoAplicado.NINGUNO, guardados.single().modoAplicado)
        assertEquals(false, seguido.pendiente?.silenciada)
        assertEquals(ID_GUARDADO, seguido.pendiente?.id)
    }

    @Test
    fun avisaDeUnDesconocidoSoloConElAjusteLeidoYActivo() {
        filtrar(numero = "612345678")
        filtrar(numero = "612345678", avisarDesconocidos = { error("base") })
        filtrar(numero = "612345678", avisarDesconocidos = { !esperar() })
        assertEquals(emptyList(), avisos)

        filtrar(numero = "612345678", avisarDesconocidos = { true })
        assertEquals(listOf(Aviso(TipoAviso.DESCONOCIDO, "612 345 678", 0)), avisos)
    }

    @Test
    fun noAvisaDeContactosNiDeNumerosOcultosNiSinComprobarLaAgenda() {
        filtrar(agenda = { true }, avisarDesconocidos = { true })
        filtrar(numero = "", avisarDesconocidos = { true })
        filtrar(numero = "612345678", agenda = { null }, avisarDesconocidos = { true })

        assertEquals(emptyList(), avisos)
    }

    @Test
    fun unSilenciadoNoSuenaConLaCopiaAunqueElPlazoYaHayaPasado() {
        filtrar(
            numero = "612345678",
            copiaSilenciados = { SILENCIADOS },
            silenciados = { error("no hay que mirar la base") },
            llegada = TimeSource.Monotonic.markNow() - 1.minutes,
        )

        assertEquals("SILENCIAR", pasos.first())
        assertEquals(emptyList(), fallos)
    }

    @Test
    fun sinCopiaDeLosSilenciadosValeLaBase() {
        for (copia in listOf<() -> Map<String, MarcaNumero>?>({ null }, { error("disco") })) {
            filtrar(numero = "612345678", copiaSilenciados = copia, silenciados = { SILENCIADOS })
        }

        assertEquals(listOf("SILENCIAR", "guardado", "SILENCIAR", "guardado"), pasos)
    }

    @Test
    fun sinCopiaYConLaBaseAtascadaOConErrorElSilenciadoSuena() {
        filtrar(numero = "612345678", silenciados = {
            esperar()
            SILENCIADOS
        })
        filtrar(numero = "612345678", silenciados = { error("base") })

        assertEquals(listOf("PERMITIR", "guardado", "PERMITIR", "guardado"), pasos)
    }

    @Test
    fun unNumeroQueNoEstaSilenciadoOUnContactoSilenciadoSuenan() {
        filtrar(numero = "600000000", copiaSilenciados = { SILENCIADOS })
        filtrar(numero = "612345678", agenda = { true }, copiaSilenciados = { SILENCIADOS })

        assertEquals(listOf("PERMITIR", "guardado", "PERMITIR"), pasos)
        assertEquals(emptyList(), avisos)
    }

    @Test
    fun sinComprobarLaAgendaElSilenciadoNoSuenaNiDejaRastro() {
        filtrar(numero = "612345678", agenda = { null }, copiaSilenciados = { SILENCIADOS })

        assertEquals(listOf("SILENCIAR"), pasos)
        assertEquals(emptyList(), avisos)
    }

    @Test
    fun avisaDeUnSilenciadoSinLeerElAjusteDeDesconocidos() {
        filtrar(
            numero = "612345678",
            copiaSilenciados = { SILENCIADOS },
            avisarDesconocidos = { error("no hace falta") },
        )

        assertEquals(listOf(TipoAviso.SILENCIADA_POR_TI), avisos.map { it.tipo })
        assertEquals(emptyList(), fallos)
    }

    @Test
    fun unConocidoNoRecibeElAvisoDeDesconocidos() {
        val consultas =
            listOf<(DatosEvento) -> Boolean>({ true }, { error("base") }, {
                esperar()
                false
            })
        for (conocido in consultas) {
            for (numero in listOf("612345678", "+33123456789")) {
                filtrar(numero = numero, avisarDesconocidos = { true }, conocido = conocido)
            }
        }

        assertEquals(emptyList(), avisos)
    }

    @Test
    fun preguntaSiEsConocidoDespuesDeResponder() {
        filtrar(
            numero = "612345678",
            avisarDesconocidos = { true },
            conocido = {
                pasos.add("conocido ${it.numeroNacional}")
                false
            },
        )

        assertEquals("PERMITIR", pasos.first())
        assertEquals(true, "conocido 612345678" in pasos)
        assertEquals(listOf(TipoAviso.DESCONOCIDO), avisos.map { it.tipo })
    }

    @Test
    fun un400QueNoEraPublicidadSuenaConLaCopiaYOtro400No() {
        val marcas = mapOf("400123456" to MarcaNumero.NO_ES_PUBLICIDAD)
        for (numero in listOf("400123456", "400000000")) {
            filtrar(numero = numero, copiaModo = { Modo400.SILENCIAR }, copiaSilenciados = { marcas })
        }

        assertEquals(listOf("PERMITIR", "guardado", "SILENCIAR", "guardado"), pasos)
        assertEquals(listOf(TipoAviso.SILENCIADA), avisos.map { it.tipo })
    }

    @Test
    fun un400SinCopiaNiBaseSigueElModo() {
        filtrar(copiaModo = { Modo400.SILENCIAR }, silenciados = {
            esperar()
            emptyMap()
        })

        assertEquals("SILENCIAR", pasos.first())
    }

    @Test
    fun conElCalculoLentoLaLlamadaSuenaYSeGuardaYElAvisoSaleDespues() {
        val hecho = CountDownLatch(2)

        // El cálculo no acaba hasta que se ha respondido y guardado: si algo de eso lo esperara, no llegaría.
        filtrar(
            numero = "612345678",
            responder = {
                pasos.add(it.name)
                hecho.countDown()
            },
            guardar = {
                pasos.add("guardado")
                guardados.add(it)
                hecho.countDown()
            },
            puntuar = {
                if (hecho.await(ESPERA_MAXIMA_S, TimeUnit.SECONDS)) pasos.add("puntuada")
                AMARILLA
            },
        )

        assertEquals(listOf("PERMITIR", "guardado", "puntuada"), pasos)
        assertEquals(NivelAviso.AMARILLO, guardados.single().nivel)
        assertEquals(listOf(TipoAviso.SOSPECHOSA), avisos.map { it.tipo })
    }

    @Test
    fun elAvisoDeSospechosaSustituyeAlDeDesconocidosYNoDependeDeSuAjuste() {
        for (ajuste in listOf(true, false)) {
            filtrar(numero = "612345678", avisarDesconocidos = { ajuste }, puntuar = { AMARILLA })
        }

        val aviso = Aviso(TipoAviso.SOSPECHOSA, "612 345 678", 0, Motivos.HORA_PARECIDA)
        assertEquals(listOf(aviso, aviso), avisos)
        assertEquals(listOf(aviso to ID_GUARDADO, aviso to ID_GUARDADO), enlaces)
        assertEquals(NivelAviso.AMARILLO, guardados.last().nivel)
        assertEquals(45, guardados.last().puntuacion)
        assertEquals(Categoria.SOSPECHOSA, guardados.last().categoria)
    }

    @Test
    fun unSilenciadoConNivelSoloRecibeElAvisoDeSilenciado() {
        filtrar(numero = "612345678", copiaSilenciados = { SILENCIADOS }, puntuar = { AMARILLA })

        assertEquals(listOf(TipoAviso.SILENCIADA_POR_TI), avisos.map { it.tipo })
        assertEquals(listOf(Motivos.HORA_PARECIDA, Motivos.SILENCIADO_A_MANO), guardados.single().motivos)
        assertEquals(listOf(Motivos.HORA_PARECIDA), guardados.single().motivosDelAviso)
    }

    @Test
    fun enUnMarcadoSilenciadoLaMarcaNoSeRepiteEntreLosMotivos() {
        val marcado = Evaluacion.SIN_OPINION.copy(motivos = MOTIVOS_DE_MARCADO, nivel = NivelAviso.ROJO)
        val marcas = mapOf("612345678" to MarcaNumero.PUBLICIDAD)

        filtrar(numero = "612345678", copiaSilenciados = { marcas }, puntuar = { marcado })
        assertEquals(listOf(Motivos.HORA_PARECIDA), guardados.last().motivosDelAviso)

        // Si suena, es lo que explica el aviso.
        filtrar(numero = "612345678", puntuar = { marcado })
        assertEquals(MOTIVOS_DE_MARCADO, guardados.last().motivosDelAviso)
    }

    @Test
    fun siElCalculoFallaSeGuardaSinNivelYNoSePuntuanLos400() {
        filtrar(numero = "612345678", puntuar = { error("base") })
        filtrar(puntuar = { AMARILLA })

        assertEquals(listOf(NivelAviso.NINGUNO, NivelAviso.NINGUNO), guardados.map { it.nivel })
        assertEquals(1, fallos.size)
    }

    @Test
    fun sinSaberSiEsUnContactoNoSeCalculaNiSeAvisa() {
        for (agenda in listOf(true, null)) {
            filtrar(numero = "612345678", agenda = { agenda }, puntuar = { error("no se puntúa") })
        }

        assertEquals(emptyList(), avisos)
        assertEquals(emptyList(), fallos)
    }

    private fun esperar(): Boolean {
        atasco.await(ESPERA_MAXIMA_S, TimeUnit.SECONDS)
        return false
    }

    @Suppress("LongParameterList") // Cada prueba cambia solo lo que le interesa.
    private fun filtrar(
        numero: String = "400123456",
        agenda: (String) -> Boolean? = { false },
        copiaModo: () -> Modo400? = { null },
        modo: () -> Modo400 = { Modo400.SILENCIAR },
        copiaSilenciados: () -> Map<String, MarcaNumero>? = { null },
        silenciados: () -> Map<String, MarcaNumero> = { emptyMap() },
        guardar: (DatosEvento) -> Unit = {
            pasos.add("guardado")
            guardados.add(it)
        },
        responder: (RespuestaFiltrado) -> Unit = { pasos.add(it.name) },
        avisarDesconocidos: () -> Boolean = { false },
        alAvisar: () -> Unit = {},
        conocido: (DatosEvento) -> Boolean = { false },
        puntuar: (LlamadaEntrante) -> Evaluacion = { Evaluacion.SIN_OPINION },
        llegada: TimeMark = TimeSource.Monotonic.markNow(),
    ) {
        val seguimiento = seguimiento()
        val filtro =
            FiltroLlamadas(
                ambito = ambito,
                despachadorLecturas = Dispatchers.IO,
                estaEnAgenda = agenda,
                leerCopiaModo = copiaModo,
                leerModo = { modo() },
                leerCopiaMarcas = copiaSilenciados,
                leerMarcas = { silenciados() },
                leerAvisarDesconocidos = { avisarDesconocidos() },
                esConocido = { conocido(it) },
                puntuar = { puntuar(it) },
                guardar = {
                    guardar(it)
                    ID_GUARDADO
                },
                completar = { id, datos ->
                    assertEquals(ID_GUARDADO, id)
                    guardados[guardados.lastIndex] = datos
                },
                avisador = avisador(alAvisar),
                seguimiento = seguimiento,
                alFallar = { fallos.add(it) },
                plazo = 200.milliseconds,
            )
        runBlocking {
            val trabajo = filtro.filtrar(numero, 0, llegada, responder)
            // Muy por debajo de la espera de las consultas atascadas: sin plazo, la prueba falla.
            withTimeout(5.seconds) {
                trabajo.join()
                // Un paso más espera a los anteriores, porque se aplican en orden.
                seguimiento.guardada(-1, 0).join()
            }
        }
    }

    private fun seguimiento() = SeguimientoLlamadas(
        ambito = ambito,
        despachador = Dispatchers.IO,
        leer = { seguido },
        guardar = { seguido = it.seguimiento },
        alFallar = { fallos.add(it) },
    )

    private fun avisador(alAvisar: () -> Unit) = object : Avisador {
        override fun mostrar(aviso: Aviso) {
            avisos.add(aviso)
            alAvisar()
        }

        override fun enlazar(
            aviso: Aviso,
            idLlamada: Long,
        ) {
            enlaces.add(aviso to idLlamada)
        }
    }

    private companion object {
        const val ID_GUARDADO = 7L
        val AMARILLA =
            Evaluacion(45, listOf(Motivos.HORA_PARECIDA), Categoria.SOSPECHOSA, nivel = NivelAviso.AMARILLO)
        val MOTIVOS_DE_MARCADO = listOf(Motivos.MARCASTE_PUBLICIDAD, Motivos.HORA_PARECIDA)
        val SILENCIADOS = mapOf("612345678" to MarcaNumero.SILENCIADO_A_MANO)
        const val ESPERA_MAXIMA_S = 30L
    }
}
