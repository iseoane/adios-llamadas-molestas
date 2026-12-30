// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.envio

import io.github.iseoane.adiosllamadas.LlamadaEntrante
import io.github.iseoane.adiosllamadas.NormalizadorTelefono
import io.github.iseoane.adiosllamadas.datos.AjustesCompartir
import io.github.iseoane.adiosllamadas.datos.ContextoHistorial
import io.github.iseoane.adiosllamadas.datos.EstadoIdentificador
import io.github.iseoane.adiosllamadas.datos.OrigenSilencio
import io.github.iseoane.adiosllamadas.datos.RepositorioEnvios
import io.github.iseoane.adiosllamadas.datos.RepositorioIdentificadores
import io.github.iseoane.adiosllamadas.datos.RepositorioLista
import io.github.iseoane.adiosllamadas.datos.RepositorioLlamadas
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.crearBaseDatos
import io.github.iseoane.adiosllamadas.datos.datos
import io.github.iseoane.adiosllamadas.datos.driverEnMemoria
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

private const val MOVIL = "612345678"
private const val OTRO = "600000001"
private const val COMERCIAL = "400123456"
private const val FIJO = "912345678"
private const val ENVIOS = "/v1/llamadas"

@Suppress("TooManyFunctions", "LargeClass") // Una función por punto en el que se puede cortar una pasada.
class SincronizadorTest {
    private var ahora = Instant.parse("2026-11-04T09:00:00Z")
    private val reloj =
        object : Clock {
            override fun now() = ahora
        }
    private val contactos = mutableSetOf<String>()
    private var hayAgenda = true
    private val consultasAgenda = mutableListOf<String>()

    private val driver = driverEnMemoria()
    private val base = crearBaseDatos(driver)
    private val historial = RepositorioLlamadas(base, Dispatchers.Unconfined)
    private val ajustes = AjustesCompartir({ base }, Dispatchers.Unconfined)
    private val identificadores = RepositorioIdentificadores({ base }, Dispatchers.Unconfined)
    private var ids = 0
    private val envios =
        RepositorioEnvios(
            { base },
            Dispatchers.Unconfined,
            estaEnAgenda = {
                consultasAgenda += it
                (it in contactos).takeIf { hayAgenda }
            },
            nuevoId = { (++ids).toString(16).padStart(32, '0') },
        )
    private val lista = RepositorioLista({ base }, Dispatchers.Unconfined)
    private val servidor = ServidorSimulado()
    private var secretos = 0
    private val sincronizador =
        Sincronizador(servidor, ajustes, identificadores, envios, lista, reloj) {
            (++secretos).toString(16).padStart(64, 'a')
        }

    // Apoyos.

    private fun pasa(tiempo: Duration) {
        ahora += tiempo
    }

    private suspend fun activar() = assertEquals(ResultadoActivar.ACTIVADO, sincronizador.activar("AAAAAAAA"))

    private suspend fun llega(
        numero: String = MOVIL,
    ): Long {
        pasa(1.minutes)
        val datos = datos(numero, ahora.toEpochMilliseconds())
        return historial.guardar(datos.copy(duracionMs = 20_000))
    }

    private fun responde(
        evento: Long,
        respuesta: Respuesta,
        numero: String = MOVIL,
    ) {
        val etiquetas = base.etiquetaUsuarioQueries
        val ms = ahora.toEpochMilliseconds()
        if (etiquetas.porEvento(evento).executeAsOneOrNull() == null) {
            etiquetas.insertar(evento, numero, respuesta, ms, ms, solo_local = false)
        } else {
            etiquetas.cambiar(respuesta, ms, solo_local = false, evento)
        }
    }

    private suspend fun pasada() = sincronizador.sincronizar()

    private fun guardadas() = servidor.llamadas.values.map { it.llamada }

    private fun numeros() = guardadas().map { it.getValue("numero").jsonPrimitive.content }.sorted()

    private fun respuestas() = guardadas().mapNotNull { it["respuesta"]?.jsonPrimitive?.content }

    private suspend fun estados() = identificadores.todos().map { it.estado }

    /** Empieza una pasada y la deja esperando la respuesta de la lista, con el cerrojo cogido. */
    private suspend fun CoroutineScope.pasadaRetenida(ruta: String = "/v1/lista"): PasadaRetenida {
        val llego = CompletableDeferred<Unit>()
        val soltar = CompletableDeferred<Unit>()
        servidor.alRecibir = {
            if (it == ruta && llego.complete(Unit)) soltar.await()
        }
        val pasada = launch(start = CoroutineStart.UNDISPATCHED) { pasada() }
        llego.await()
        return PasadaRetenida {
            soltar.complete(Unit)
            pasada.join()
        }
    }

    private fun interface PasadaRetenida {
        suspend fun soltar()
    }

    // Permiso y agenda.

    @Test
    fun sinPermisoNoSaleNingunaLlamadaNiSeMiraLaAgenda() = runBlocking {
        activar()
        sincronizador.desactivar()
        llega()
        llega(COMERCIAL)
        pasa(2.days)

        assertTrue(pasada())

        assertEquals(emptyList(), servidor.peticiones(ENVIOS))
        assertEquals(emptyList(), consultasAgenda)
    }

    @Test
    fun alDarElPermisoSoloCuentanLasPosteriores() = runBlocking {
        llega(MOVIL)
        pasa(1.minutes)
        activar()
        llega(OTRO)
        pasa(25.hours)

        pasada()

        assertEquals(listOf(OTRO), numeros())
    }

    @Test
    fun siSeRetiraElPermisoEntreDosLotesNoSaleElSegundo() = runBlocking {
        activar()
        repeat(101) { llega("6000000${(it + 10).toString().padStart(2, '0').takeLast(2)}") }
        pasa(25.hours)
        servidor.alRecibir = { if (it == ENVIOS) sincronizador.desactivar() }

        pasada()

        assertEquals(listOf(100), servidor.peticiones(ENVIOS).map { it.llamadas.size })
    }

    @Test
    fun sinPoderMirarLaAgendaNoSaleNadaYSeMiraOtraVezEnLaSiguientePasada() = runBlocking {
        activar()
        llega(MOVIL)
        llega(MOVIL)
        llega(COMERCIAL)
        pasa(25.hours)
        hayAgenda = false

        pasada()
        assertEquals(emptyList(), servidor.peticiones(ENVIOS))

        hayAgenda = true
        consultasAgenda.clear()
        pasada()

        assertEquals(listOf(COMERCIAL, MOVIL, MOVIL), numeros())
        // Dos formas de escribir cada número, y no una consulta por llamada.
        assertEquals(setOf(MOVIL, "+34$MOVIL", COMERCIAL, "+34$COMERCIAL"), consultasAgenda.toSet())
        assertEquals(4, consultasAgenda.size)
    }

    @Test
    fun deUnContactoYDeUnSilenciadoAManoNoSaleNadaYLoEnviadoSeBorra() = runBlocking {
        activar()
        llega(MOVIL)
        llega(OTRO)
        pasa(25.hours)
        pasada()
        assertEquals(2, guardadas().size)

        contactos += "+34$MOVIL"
        base.numeroSilenciadoQueries.silenciar(OTRO, OrigenSilencio.MANUAL, null, ahora.toEpochMilliseconds())
        pasada()

        assertEquals(emptyList(), numeros())
    }

    @Test
    fun loEnviadoDeUnNumeroQueEntraEnContactosSeBorraAunqueNoSeComparta() = runBlocking {
        activar()
        llega(MOVIL)
        llega(OTRO)
        pasa(25.hours)
        pasada()
        sincronizador.desactivar()
        llega(COMERCIAL)
        contactos += "+34$MOVIL"

        hayAgenda = false
        pasada()
        assertEquals(listOf(OTRO, MOVIL), numeros())

        hayAgenda = true
        consultasAgenda.clear()
        pasada()

        assertEquals(listOf(OTRO), numeros())
        // La del 400 no se ha enviado: sin permiso no se mira.
        assertEquals(setOf(MOVIL, "+34$MOVIL", OTRO, "+34$OTRO"), consultasAgenda.toSet())
    }

    @Test
    fun sinSecretoEnVigorLoQueEntraEnContactosSeBorraConElRetirado() = runBlocking {
        activar()
        pasa(88.days)
        llega(MOVIL)
        pasa(25.hours)
        pasada()
        pasa(2.days)
        pasada()
        // El servidor deja de conocer el nuevo.
        servidor.secretos.keys.remove(identificadores.enVigor()?.secreto?.valor)
        llega(OTRO)
        pasa(25.hours)
        pasada()
        assertTrue(sincronizador.comparte().codigoNoVale)
        assertEquals(listOf(MOVIL), numeros())

        contactos += MOVIL
        pasada()

        assertEquals(emptyList(), numeros())
    }

    // Respuestas que se pierden.

    @Test
    fun siSePierdeElAltaSeRepiteConElMismoSecreto() = runBlocking {
        servidor.averiar("/v1/alta", Averia.Despues)

        assertEquals(ResultadoActivar.REPETIR_MAS_TARDE, sincronizador.activar("AAAAAAAA"))
        activar()

        val altas = servidor.peticiones("/v1/alta")
        assertEquals(altas[0].secreto, altas[1].secreto)
        assertEquals(1, servidor.secretos.size)
    }

    @Test
    fun siSePierdeUnEnvioSeRepiteConLosMismosIdsYNoSeDuplica() = runBlocking {
        for (averia in listOf(Averia.Antes, Averia.Despues)) {
            val numero = if (averia == Averia.Antes) MOVIL else OTRO
            if (secretos == 0) activar()
            llega(numero)
            pasa(25.hours)
            servidor.recibidas.clear()
            servidor.averiar(ENVIOS, averia)

            assertFalse(pasada())
            assertTrue(pasada())

            val (primera, segunda) = servidor.peticiones(ENVIOS)
            assertEquals(primera.cuerpo, segunda.cuerpo)
            assertEquals(primera.secreto, segunda.secreto)
        }
        assertEquals(listOf(OTRO, MOVIL), numeros())
    }

    @Test
    fun siSePierdeUnaBajaSeRepite() = runBlocking {
        activar()
        for (averia in listOf(Averia.Antes, Averia.Despues)) {
            val evento = llega()
            pasa(2.hours)
            responde(evento, Respuesta.PUBLICIDAD)
            pasada()
            responde(evento, Respuesta.CONOCIDO)
            servidor.recibidas.clear()
            servidor.averiar(ENVIOS, averia)

            assertFalse(pasada())
            assertEquals(if (averia == Averia.Antes) 1 else 0, guardadas().size)
            assertTrue(pasada())

            assertEquals(2, servidor.peticiones(ENVIOS).count { it.bajas.size == 1 })
            assertEquals(emptyList(), guardadas())
            assertEquals(emptyList(), base.envioQueries.todos().executeAsList())
            // Para que el número deje de ser conocido en la siguiente vuelta.
            responde(evento, Respuesta.NO_LO_SE)
            pasa(31.days)
        }
    }

    @Test
    fun siSePierdeUnaRenovacionSeRepiteYLoViejoSigueConSuSecreto() = runBlocking {
        activar()
        pasa(88.days)
        val evento = llega()
        pasa(25.hours)
        pasada()
        assertEquals(emptyList(), servidor.peticiones("/v1/renovar"))
        pasa(1.days)
        responde(evento, Respuesta.ESTAFA)
        servidor.averiar("/v1/renovar", Averia.Despues)

        assertFalse(pasada())
        assertEquals(listOf(EstadoIdentificador.EN_VIGOR, EstadoIdentificador.PENDIENTE), estados())
        assertTrue(pasada())

        val (una, otra) = servidor.peticiones("/v1/renovar")
        assertEquals(una.cuerpo, otra.cuerpo)
        assertEquals(listOf(EstadoIdentificador.RETIRADO, EstadoIdentificador.EN_VIGOR), estados())
        // La corrección sale con el secreto con el que se envió la llamada.
        assertEquals(una.secreto, servidor.peticiones(ENVIOS).last().secreto)
        assertEquals(listOf("ESTAFA"), respuestas())
    }

    @Test
    fun unBorradoSinConexionQuedaPendienteConTodosLosSecretos() = runBlocking {
        activar()
        llega()
        pasa(91.days)
        pasada()
        llega(OTRO)
        pasa(25.hours)
        pasada()
        servidor.averiar("/v1/borrar", Averia.Antes, Averia.Despues)

        sincronizador.borrarLoCompartido()
        assertFalse(pasada())
        pasa(200.days)
        assertFalse(pasada())
        assertEquals(List(2) { EstadoIdentificador.POR_BORRAR }, estados())
        assertTrue(sincronizador.comparte().porBorrar)
        assertTrue(pasada())

        assertEquals(emptyList(), estados())
        assertEquals(emptyList(), guardadas())
        assertEquals(emptyMap<String, Boolean>(), servidor.secretos)
    }

    @Test
    fun unBorradoPedidoAMitadDeUnaRenovacionNoSePierde() = runBlocking {
        activar()
        pasa(91.days)
        servidor.alRecibir = { if (it == "/v1/renovar") sincronizador.borrarLoCompartido() }

        pasada()
        assertEquals(List(2) { EstadoIdentificador.POR_BORRAR }, estados())
        pasada()

        assertEquals(emptyMap<String, Boolean>(), servidor.secretos)
    }

    @Test
    fun unBorradoPedidoAMitadDelAltaNoEnciendeCompartir() = runBlocking {
        servidor.alRecibir = { if (it == "/v1/alta") sincronizador.borrarLoCompartido() }

        assertEquals(ResultadoActivar.REPETIR_MAS_TARDE, sincronizador.activar("AAAAAAAA"))

        assertEquals(null, ajustes.permisoDesde())
        assertEquals(listOf(EstadoIdentificador.POR_BORRAR), estados())
    }

    @Test
    fun unExitoQueNoEsElDelContratoNoDaPorBorrado() = runBlocking {
        activar()
        servidor.averiar("/v1/borrar", Averia.Contesta(200, "<html>"))
        sincronizador.borrarLoCompartido()

        assertFalse(pasada())

        assertEquals(listOf(EstadoIdentificador.POR_BORRAR), estados())
    }

    // Códigos del contrato.

    @Test
    fun conUn401DejaDeEnviarYSePuedeDecir() = runBlocking {
        activar()
        llega()
        pasa(25.hours)
        servidor.secretos.clear()

        pasada()
        llega(OTRO)
        pasa(25.hours)
        pasada()

        assertEquals(1, servidor.peticiones(ENVIOS).size)
        assertTrue(sincronizador.comparte().codigoNoVale)
        pasa(100.days)
        pasada()
        assertTrue(sincronizador.comparte().codigoNoVale)
        assertEquals(ResultadoActivar.ACTIVADO, sincronizador.activar("BBBBBBBB"))
        assertFalse(sincronizador.comparte().codigoNoVale)
    }

    @Test
    fun loRechazadoYLoDeUn400NoSeRepite() = runBlocking {
        activar()
        llega(MOVIL)
        llega(OTRO)
        pasa(25.hours)
        servidor.rechazos[OTRO] = "NUMERO"
        pasada()
        pasada()
        assertEquals(1, servidor.peticiones(ENVIOS).size)

        llega(FIJO.replace('9', '6'))
        pasa(25.hours)
        servidor.averiar(ENVIOS, Averia.Contesta(400))
        pasada()
        pasada()
        assertEquals(2, servidor.peticiones(ENVIOS).size)
    }

    @Test
    fun unRechazoDeLasLlamadasNoArrastraLasBajas() = runBlocking {
        activar()
        val evento = llega()
        pasa(2.hours)
        responde(evento, Respuesta.PUBLICIDAD)
        pasada()
        responde(evento, Respuesta.CONOCIDO)
        llega(OTRO)
        pasa(25.hours)
        servidor.recibidas.clear()

        pasada()

        val (bajas, llamadas) = servidor.peticiones(ENVIOS)
        assertEquals(1 to 0, bajas.bajas.size to bajas.llamadas.size)
        assertEquals(0 to 1, llamadas.bajas.size to llamadas.llamadas.size)
    }

    @Test
    fun loRechazadoPorSecretoRetiradoSaleConElSiguiente() = runBlocking {
        activar()
        llega()
        pasa(25.hours)
        servidor.secretos.keys.toList().forEach { servidor.secretos[it] = true }
        pasada()
        assertEquals(emptyList(), guardadas())

        servidor.secretos.keys.toList().forEach { servidor.secretos[it] = false }
        pasada()

        assertEquals(listOf(MOVIL), numeros())
    }

    @Test
    fun conUn429EsperaLoQuePideTambienEnLaSiguientePasadaYLasBajasSalen() = runBlocking {
        activar()
        val evento = llega()
        pasa(2.hours)
        responde(evento, Respuesta.PUBLICIDAD)
        pasada()
        llega(OTRO)
        pasa(25.hours)
        servidor.averiar(ENVIOS, Averia.Contesta(429, reintentarEn = 3600))
        servidor.recibidas.clear()

        assertFalse(pasada())
        responde(evento, Respuesta.CONOCIDO)
        pasa(59.minutes)
        assertFalse(pasada())
        assertEquals(listOf(1, 0), servidor.peticiones(ENVIOS).map { it.llamadas.size })
        assertEquals(1, servidor.peticiones(ENVIOS).last().bajas.size)

        pasa(1.minutes)
        assertTrue(pasada())
        assertEquals(listOf(OTRO), numeros())
    }

    @Test
    fun elBorradoLaRenovacionYLaListaTambienEsperan() = runBlocking {
        activar()
        pasa(91.days)
        for (ruta in listOf("/v1/renovar", "/v1/lista", "/v1/borrar")) {
            if (ruta == "/v1/borrar") sincronizador.borrarLoCompartido()
            servidor.averiar(ruta, Averia.Contesta(503, reintentarEn = 600))
            servidor.recibidas.clear()

            assertFalse(pasada(), ruta)
            assertFalse(pasada(), ruta)
            assertEquals(1, servidor.peticiones(ruta).size, ruta)

            pasa(600.seconds)
            assertTrue(pasada(), ruta)
            // Tras renovar hay dos secretos, y el borrado hace una petición por cada uno.
            val esperadas = if (ruta == "/v1/borrar") 3 else 2
            assertEquals(esperadas, servidor.peticiones(ruta).size, ruta)
        }
    }

    @Test
    fun unaEsperaDesmesuradaSeQuedaEnUnDia() = runBlocking {
        servidor.averiar("/v1/lista", Averia.Contesta(429, reintentarEn = Long.MAX_VALUE))
        pasada()

        pasada()
        assertEquals(1, servidor.peticiones("/v1/lista").size)

        pasa(1.days)
        pasada()

        assertEquals(3, servidor.peticiones("/v1/lista").size)
    }

    // Lotes, renovación y marcas.

    @Test
    fun losLotesCumplenLosLimites() = runBlocking {
        activar()
        val marcadas = (10 until 35).map { llega("6000000$it") to "6000000$it" }
        for (n in 35 until 99) llega("6000000$n")
        for (n in 10 until 50) llega("7100000$n")
        pasa(2.hours)
        marcadas.forEach { (evento, numero) -> responde(evento, Respuesta.PUBLICIDAD, numero) }
        pasa(23.hours)

        pasada()

        val lotes = servidor.peticiones(ENVIOS)
        assertEquals(129, guardadas().size)
        assertTrue(lotes.all { it.llamadas.size <= 100 })
        assertTrue(lotes.all { lote -> lote.llamadas.count { "respuesta" in it } <= 20 })

        contactos += (10 until 99).map { "6000000$it" }
        contactos += (10 until 50).map { "7100000$it" }
        servidor.recibidas.clear()
        pasada()

        assertEquals(listOf(100, 29), servidor.peticiones(ENVIOS).map { it.bajas.size })
    }

    @Test
    fun trasRenovarNoSeVuelveAMandarLaRespuestaSobreElMismoNumero() = runBlocking {
        activar()
        pasa(89.days)
        val primera = llega()
        pasa(2.hours)
        responde(primera, Respuesta.PUBLICIDAD)
        pasada()
        pasa(1.days)
        val segunda = llega()
        responde(segunda, Respuesta.PUBLICIDAD)

        pasada()

        assertEquals(2, guardadas().size)
        assertEquals(listOf("PUBLICIDAD"), respuestas())
        val usados = servidor.llamadas.values.map { it.secreto }.toSet()
        assertEquals(2, usados.size)
    }

    @Test
    fun retirarUnaMarcaQueQuizaLlegoSinPoderCorregirlaLaBorra() = runBlocking {
        activar()
        val evento = llega()
        pasa(2.hours)
        responde(evento, Respuesta.PUBLICIDAD)
        pasada()
        responde(evento, Respuesta.NO_LO_SE)
        // La corrección no llega: el servidor sigue teniendo la marca, aunque lo último mandado no la lleve.
        servidor.averiar(ENVIOS, Averia.Antes)
        pasada()
        assertEquals(listOf("PUBLICIDAD"), respuestas())
        sincronizador.desactivar()

        pasada()

        assertEquals(emptyList(), guardadas())
    }

    @Test
    fun siElServidorNoAdmiteLaRetiradaDeUnaMarcaLaLlamadaSeBorra() = runBlocking {
        activar()
        val evento = llega()
        pasa(2.hours)
        responde(evento, Respuesta.PUBLICIDAD)
        pasada()
        responde(evento, Respuesta.NO_LO_SE)
        servidor.rechazos[MOVIL] = "HORA"
        pasada()

        pasada()

        assertEquals(emptyList(), guardadas())
    }

    @Test
    fun loQueNoSeSabeSiLlegoNoSeReenviaTrasVolverADarElPermiso() = runBlocking {
        activar()
        llega()
        pasa(25.hours)
        servidor.averiar(ENVIOS, Averia.Antes)
        pasada()
        sincronizador.desactivar()
        activar()

        pasada()

        assertEquals(emptyList(), guardadas())
    }

    // Lo que no dice el servidor, y lo que la persona apaga a mitad.

    @Test
    fun loQueContestaAlgoPorElCaminoNoDescartaNada() = runBlocking {
        activar()
        llega()
        pasa(25.hours)
        for (estado in listOf(302, 403)) {
            servidor.averiar(ENVIOS, Averia.Contesta(estado))
            assertFalse(pasada(), "$estado")
        }

        assertTrue(pasada())

        assertEquals(listOf(MOVIL), numeros())
    }

    @Test
    fun sinSecretoEnVigorNoSeCorrigeConUnoRetiradoYLaMarcaRetiradaSeBorra() = runBlocking {
        activar()
        pasa(89.days)
        val marcada = llega()
        val retirada = llega(OTRO)
        pasa(2.hours)
        responde(retirada, Respuesta.PUBLICIDAD, OTRO)
        pasada()
        pasa(1.days)
        pasada()
        // El servidor deja de conocer el nuevo.
        servidor.secretos.keys.remove(identificadores.enVigor()?.secreto?.valor)
        llega(FIJO.replace('9', '6'))
        pasa(25.hours)
        pasada()
        assertTrue(sincronizador.comparte().codigoNoVale)

        responde(marcada, Respuesta.ESTAFA)
        responde(retirada, Respuesta.NO_LO_SE, OTRO)
        servidor.recibidas.clear()
        pasada()

        assertEquals(emptyList(), servidor.peticiones(ENVIOS).flatMap { it.llamadas })
        assertEquals(listOf(MOVIL), numeros())
        assertEquals(emptyList(), respuestas())
    }

    @Test
    fun apagarAMitadDelAltaNoDejaCompartirEncendido() = runBlocking {
        servidor.alRecibir = { if (it == "/v1/alta") sincronizador.desactivar() }

        assertEquals(ResultadoActivar.REPETIR_MAS_TARDE, sincronizador.activar("AAAAAAAA"))

        assertEquals(null, ajustes.permisoDesde())
    }

    @Test
    fun apagarOPedirElBorradoMientrasSeEsperaParaEncenderNoLoDejaEncendido() = runBlocking {
        activar()
        for (apagar in listOf(sincronizador::desactivar, sincronizador::borrarLoCompartido)) {
            val retenida = pasadaRetenida()
            val encendido = async(start = CoroutineStart.UNDISPATCHED) { sincronizador.activar(null) }
            apagar()
            retenida.soltar()

            // Tras el borrado contesta que hace falta un código, que también es verdad.
            assertNotEquals(ResultadoActivar.ACTIVADO, encendido.await())
            assertEquals(null, ajustes.permisoDesde())
        }
    }

    @Test
    fun pedirElBorradoMientrasSeEsperaParaEncenderNoDaDeAltaOtroSecreto() = runBlocking {
        for (apagar in listOf(sincronizador::desactivar, sincronizador::borrarLoCompartido)) {
            val retenida = pasadaRetenida()
            val encendido = async(start = CoroutineStart.UNDISPATCHED) { sincronizador.activar("AAAAAAAA") }
            apagar()
            retenida.soltar()

            assertEquals(ResultadoActivar.REPETIR_MAS_TARDE, encendido.await())
            assertEquals(null, ajustes.permisoDesde())
            assertEquals(emptyList(), servidor.peticiones("/v1/alta"))
            assertEquals(emptyList(), estados())
        }
    }

    // Cortes al apagar.

    @Test
    fun elBorradoSePideEnteroONoSePide() = runBlocking {
        activar()
        // El corte, en cada una de las dos cosas que se guardan.
        for (cambio in listOf("UPDATE ON identificador", "INSERT ON ajustes")) {
            driver.execute(null, "CREATE TRIGGER corte BEFORE $cambio BEGIN SELECT RAISE(ABORT, 'corte'); END", 0)

            assertFails(cambio) { sincronizador.borrarLoCompartido() }

            driver.execute(null, "DROP TRIGGER corte", 0)
            assertTrue(ajustes.permisoDesde() != null, cambio)
            assertEquals(listOf(EstadoIdentificador.EN_VIGOR), estados(), cambio)
        }
    }

    // Lista.

    private fun numerosRemotos(): List<Pair<String, Boolean>> {
        val guardados = base.numeroRemotoQueries.todos().executeAsList()
        return guardados.map { it.numero_nacional to it.silenciar }
    }

    @Test
    fun laCompletaSustituyeLosCambiosSeSumanYTrasLaCompletaSePidenLosQueFalten() = runBlocking {
        servidor.listas += lista(version = 3, avisar = listOf(FIJO), silenciar = listOf(OTRO))
        servidor.listas += lista(version = 4, completa = false, silenciar = listOf(MOVIL), quitar = listOf(OTRO))

        pasada()

        assertEquals(listOf(MOVIL to true, FIJO to false), numerosRemotos())
        assertEquals(4, lista.version())

        servidor.listas += lista(version = 9, avisar = listOf(OTRO))
        pasada()
        assertEquals(listOf(OTRO to false), numerosRemotos())
    }

    @Test
    fun siSePierdeLaSegundaPeticionSeConservaLaCompletaYSePidenLosCambios() = runBlocking {
        servidor.listas += lista(version = 3, avisar = listOf(FIJO))
        servidor.alRecibir = {
            if (servidor.peticiones("/v1/lista").size == 1) servidor.averiar("/v1/lista", Averia.Antes)
        }

        assertFalse(pasada())
        assertEquals(listOf(FIJO to false), numerosRemotos())
        servidor.recibidas.clear()
        assertTrue(pasada())

        assertEquals(listOf(3L), servidor.peticiones("/v1/lista").map { it.desde })
    }

    @Test
    fun unaListaNoValidaConservaLaAnterior() = runBlocking {
        servidor.listas += lista(version = 3, avisar = listOf(FIJO))
        servidor.listas += lista(version = 3, completa = false)
        pasada()
        val noValidas =
            listOf(
                lista(version = 5, silenciar = listOf(FIJO)),
                lista(version = 5, avisar = listOf(COMERCIAL)),
                // Cambios sobre una versión anterior a la que se pide.
                lista(version = 2, completa = false, quitar = listOf(FIJO)),
                "<html>",
            )
        for (noValida in noValidas) {
            servidor.listas += noValida
            assertFalse(pasada(), noValida)
            assertEquals(listOf(FIJO to false), numerosRemotos(), noValida)
            assertEquals(3, lista.version(), noValida)
        }
    }

    @Test
    fun sinListaGuardadaNoSeAplicanCambiosSueltos() = runBlocking {
        servidor.listas += lista(version = 3, completa = false, avisar = listOf(FIJO))

        pasada()

        assertEquals(emptyList(), numerosRemotos())
        assertEquals(null, lista.version())
    }

    private fun avisaPorLaLista(): Boolean {
        val llamada = LlamadaEntrante(MOVIL, NormalizadorTelefono.normalizar(MOVIL), ahora.toEpochMilliseconds())
        return ContextoHistorial(base, reloj) { throw it }.enLista(llamada)
    }

    @Test
    fun unaRespuestaConMilesDeListasUObjetosAnidadosNoVale() = runBlocking {
        activar()
        servidor.listas += lista(version = 3, avisar = listOf(FIJO))
        pasada()
        val hondo = 100_000
        val anidados =
            listOf(
                "[".repeat(hondo),
                "[".repeat(hondo) + "]".repeat(hondo),
                "{\"a\":".repeat(hondo) + "1" + "}".repeat(hondo),
                """{"rechazadas":""" + "[".repeat(hondo) + "]".repeat(hondo) + "}",
                lista(version = 5).dropLast(1) + ",\"a\":" + "[".repeat(hondo) + "]".repeat(hondo) + "}",
            )

        for (cuerpo in anidados) {
            val caso = cuerpo.take(20)
            servidor.averiar(ENVIOS, Averia.Contesta(200, cuerpo))
            llega()
            pasa(25.hours)
            assertFalse(pasada(), caso)
            servidor.listas += cuerpo
            assertFalse(pasada(), caso)
            assertEquals(listOf(FIJO to false), numerosRemotos(), caso)
        }
    }

    // Quien la apagó en una versión anterior vuelve a recibirla.
    @Test
    fun unRecibirListaApagadoYaNoCuenta() = runBlocking {
        base.ajustesQueries.guardar("recibir_lista", "false")
        servidor.listas += lista(version = 3, avisar = listOf(MOVIL))

        pasada()

        assertEquals(listOf(MOVIL to false), numerosRemotos())
        assertTrue(avisaPorLaLista())
    }

    // El interruptor de «Avisar a otros».

    private val compartir = Compartir(sincronizador) {}

    private suspend fun completo() = compartir.estado.first()

    // De si hay algo que borrar hablan las pruebas que miran [completo].
    private suspend fun visto() = completo().copy(hayQueBorrar = false)

    private suspend fun conCodigoYApagado(codigo: String = "AAAAAAAA") {
        assertEquals(ResultadoActivar.ACTIVADO, sincronizador.activar(codigo))
        compartir.desactivar()
    }

    /** Ejecuta [hacer] sin pasadas, con una esperando un reintento y con una en marcha. */
    private fun conCadaPasada(hacer: suspend CoroutineScope.(suelta: suspend () -> Unit) -> Unit) {
        for ((vuelta, caso) in listOf("ninguna", "reintento", "en marcha").withIndex()) {
            runBlocking {
                // Tras un borrado, cada caso necesita otro código.
                val codigo = "CODIGO0$vuelta"
                servidor.codigos += codigo
                conCodigoYApagado(codigo)
                if (caso == "reintento") {
                    servidor.averiar("/v1/lista", Averia.Antes)
                    assertFalse(pasada())
                }
                val retenida = if (caso == "en marcha") pasadaRetenida() else null
                hacer { retenida?.soltar() }
                servidor.alRecibir = {}
            }
        }
    }

    private fun CoroutineScope.pedirEncender() = launch(start = CoroutineStart.UNDISPATCHED) { compartir.encender() }

    @Test
    fun encenderSeQuedaEncendido() = conCadaPasada { suelta ->
        val encendido = pedirEncender()
        suelta()
        encendido.join()

        assertEquals(EstadoCompartir(compartiendo = true), visto())
    }

    @Test
    fun apagarGanaAUnEncendidoPedidoAntes() = conCadaPasada { suelta ->
        val encendido = pedirEncender()
        compartir.desactivar()
        assertEquals(EstadoCompartir(), visto())
        suelta()
        encendido.join()

        assertEquals(EstadoCompartir(), visto())
        assertEquals(null, ajustes.permisoDesde())
    }

    @Test
    fun valeElUltimoDeEncenderApagarYEncender() = conCadaPasada { suelta ->
        val primero = pedirEncender()
        compartir.desactivar()
        val segundo = pedirEncender()
        suelta()
        primero.join()
        segundo.join()

        assertEquals(EstadoCompartir(compartiendo = true), visto())
    }

    @Test
    fun mientrasEsperaALaPasadaLoDice() = runBlocking {
        conCodigoYApagado()
        val retenida = pasadaRetenida()
        val encendido = pedirEncender()

        assertEquals(EstadoCompartir(pidiendo = true), visto())

        retenida.soltar()
        encendido.join()
    }

    @Test
    fun siElCodigoDejaDeValerSeDiceYConOtroSeVuelveACompartir() = runBlocking {
        activar()
        llega()
        pasa(25.hours)
        servidor.secretos.clear()
        val visto = async(start = CoroutineStart.UNDISPATCHED) { compartir.estado.first { it.codigoNoVale } }
        pasada()
        val esperado = EstadoCompartir(codigoNoVale = true, hayQueBorrar = true)
        assertEquals(esperado, withTimeout(5.seconds) { visto.await() })

        compartir.encender()
        assertEquals(EstadoCompartir(codigoNoVale = true, faltaCodigo = true), visto())
        assertEquals(ResultadoActivar.ACTIVADO, compartir.activar("BBBBBBBB"))

        assertTrue(visto().compartiendo)
    }

    @Test
    fun laPantallaDelCodigoNoSeAbreSolaSiSeDejoElApartado() = runBlocking {
        val encendido = pedirEncender()
        compartir.dejarDeMirar()
        encendido.join()

        assertEquals(EstadoCompartir(), visto())
    }

    @Test
    fun salirDelApartadoMientrasEsperaNoPierdeLoPedido() = runBlocking {
        conCodigoYApagado()
        val retenida = pasadaRetenida()
        val encendido = pedirEncender()

        compartir.dejarDeMirar()
        assertEquals(EstadoCompartir(pidiendo = true), visto())

        retenida.soltar()
        encendido.join()
        assertEquals(EstadoCompartir(compartiendo = true), visto())
    }

    @Test
    fun siHaceFaltaCodigoSeDiceSinEsperarALaPasada() = runBlocking {
        val retenida = pasadaRetenida()
        val encendido = pedirEncender()

        assertEquals(EstadoCompartir(faltaCodigo = true), visto())

        retenida.soltar()
        encendido.join()
    }

    @Test
    fun siElCodigoDejaDeValerTrasSalirNoSeAbreSuPantalla() = runBlocking {
        activar()
        llega()
        pasa(25.hours)
        servidor.secretos.clear()
        val retenida = pasadaRetenida(ENVIOS)
        compartir.desactivar()
        val encendido = pedirEncender()
        compartir.dejarDeMirar()

        retenida.soltar()
        encendido.join()

        assertTrue(sincronizador.haceFaltaCodigo())
        assertEquals(EstadoCompartir(), visto())
    }

    @Test
    fun siNoSePuedeGuardarSeDiceYSeEnsenaLoQueHay() = runBlocking {
        conCodigoYApagado()
        val corte = "CREATE TRIGGER corte BEFORE INSERT ON ajustes BEGIN SELECT RAISE(ABORT, 'corte'); END"
        driver.execute(null, corte, 0)
        assertFails { compartir.encender() }
        assertEquals(EstadoCompartir(fallo = FalloCompartir.SIN_GUARDAR), visto())

        driver.execute(null, "DROP TRIGGER corte", 0)
        compartir.encender()
        driver.execute(null, corte, 0)
        assertFails { compartir.desactivar() }

        assertEquals(EstadoCompartir(compartiendo = true, fallo = FalloCompartir.SIN_GUARDAR), visto())
    }

    // Borrar lo compartido.

    private val porBorrar = EstadoCompartir(porBorrar = true)

    @Test
    fun pedirElBorradoApagaYQuedaPendienteHastaQueSeCompleta() = conCadaPasada { suelta ->
        compartir.mirar()
        // Lanzado: con una pasada en marcha espera a que acabe.
        val encendido = pedirEncender()
        assertTrue(completo().hayQueBorrar)

        compartir.borrarLoCompartido()

        assertEquals(porBorrar, completo())
        assertEquals(null, ajustes.permisoDesde())
        suelta()
        encendido.join()
        pasada()
        assertEquals(EstadoCompartir(borrado = true), completo())
        compartir.dejarDeMirar()
        assertEquals(EstadoCompartir(), completo())
    }

    @Test
    fun sinConexionSigueElBorradoPendienteTambienAlVolverAAbrirLaApp() = runBlocking {
        conCodigoYApagado()
        servidor.averiar("/v1/borrar", Averia.Antes, Averia.Antes)
        compartir.borrarLoCompartido()
        assertFalse(pasada())

        val otro = Compartir(sincronizador) {}
        assertEquals(porBorrar, otro.estado.first())
        otro.mirar()
        assertEquals(porBorrar, otro.estado.first())
        assertFalse(pasada())
        assertEquals(porBorrar, otro.estado.first())

        assertTrue(pasada())
        assertEquals(EstadoCompartir(borrado = true), otro.estado.first())
    }

    @Test
    fun siElBorradoTerminaSinElApartadoALaVistaNoSeDice() = runBlocking {
        conCodigoYApagado()
        compartir.mirar()
        compartir.borrarLoCompartido()
        compartir.dejarDeMirar()
        assertEquals(porBorrar, completo())

        pasada()
        compartir.mirar()

        assertEquals(EstadoCompartir(), completo())
    }

    @Test
    fun unBorradoQueAcabaAntesDeVersePendienteTambienSeDice() = runBlocking {
        conCodigoYApagado()
        compartir.mirar()
        compartir.borrarLoCompartido()

        pasada()

        assertEquals(EstadoCompartir(borrado = true), completo())
    }

    @Test
    fun encenderConUnBorradoPendientePideOtroCodigoYNoLoPierde() = runBlocking {
        conCodigoYApagado()
        servidor.averiar("/v1/borrar", Averia.Antes)
        compartir.borrarLoCompartido()

        compartir.encender()
        assertEquals(porBorrar.copy(faltaCodigo = true), completo())
        assertEquals(ResultadoActivar.ACTIVADO, compartir.activar("BBBBBBBB"))
        compartir.codigoPedido()

        assertEquals(porBorrar.copy(compartiendo = true, hayQueBorrar = true), completo())
        pasada()
        pasada()
        assertEquals(EstadoCompartir(compartiendo = true, hayQueBorrar = true), completo().copy(borrado = false))
        assertEquals(1, servidor.secretos.size)
    }

    @Test
    fun apagarNoBorraNiPideBorrar() = runBlocking {
        activar()

        compartir.desactivar()
        pasada()

        assertEquals(EstadoCompartir(hayQueBorrar = true), completo())
        assertEquals(emptyList(), servidor.peticiones("/v1/borrar"))
    }

    @Test
    fun siNoSePuedeGuardarElBorradoSeDiceYNoSeDaPorBorrado() = runBlocking {
        activar()
        compartir.mirar()
        val corte = "CREATE TRIGGER corte BEFORE UPDATE ON identificador BEGIN SELECT RAISE(ABORT, 'x'); END"
        driver.execute(null, corte, 0)

        assertFails { compartir.borrarLoCompartido() }

        val esperado = EstadoCompartir(compartiendo = true, hayQueBorrar = true, fallo = FalloCompartir.SIN_GUARDAR)
        assertEquals(esperado, completo())
    }

    // El secreto.

    @Test
    fun elSecretoNoSaleEnNingunTexto() = runBlocking {
        activar()
        llega()
        val secreto = servidor.secretos.keys.single()
        val textos =
            listOf(
                identificadores.todos().toString(),
                identificadores.todos().single().secreto.toString(),
                envios.candidatas(ahora, mirarTodas = true).map { it.identificador }.toString(),
                PeticionHttp("POST", "/v1/borrar", secreto).toString(),
            )

        for (texto in textos) assertFalse(secreto in texto, texto)
    }
}
