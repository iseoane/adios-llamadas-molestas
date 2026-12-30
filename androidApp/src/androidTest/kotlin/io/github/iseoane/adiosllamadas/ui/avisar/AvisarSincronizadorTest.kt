// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.avisar

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.test.platform.app.InstrumentationRegistry
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import io.github.iseoane.adiosllamadas.datos.AjustesCompartir
import io.github.iseoane.adiosllamadas.datos.BaseDatos
import io.github.iseoane.adiosllamadas.datos.RepositorioEnvios
import io.github.iseoane.adiosllamadas.datos.RepositorioIdentificadores
import io.github.iseoane.adiosllamadas.datos.RepositorioLista
import io.github.iseoane.adiosllamadas.datos.crearBaseDatos
import io.github.iseoane.adiosllamadas.envio.Compartir
import io.github.iseoane.adiosllamadas.envio.Conexion
import io.github.iseoane.adiosllamadas.envio.RespuestaHttp
import io.github.iseoane.adiosllamadas.envio.Sincronizador
import io.github.iseoane.adiosllamadas.ui.esperarHasta
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Collections
import kotlin.time.Clock

/** Dejarlo mientras se espera, con el [Sincronizador] de verdad: compartir queda apagado. */
class AvisarSincronizadorTest {
    private val instrumentacion = InstrumentationRegistry.getInstrumentation()
    private val rutas: MutableList<String> = Collections.synchronizedList(mutableListOf())
    private val retenidas = mutableMapOf<String, CompletableDeferred<Unit>>()
    private var sinRespuesta = false

    private val conexion =
        Conexion { peticion ->
            val ruta = peticion.ruta.substringBefore('?')
            rutas += ruta
            retenidas[ruta]?.await()
            when {
                sinRespuesta -> null

                ruta != "/v1/lista" -> RespuestaHttp(204)

                else ->
                    RespuestaHttp(200, """{"version":1,"completa":true,"avisar":[],"silenciar":[],"quitar":[]}""")
            }
        }

    private val ajustes: AjustesCompartir
    private val sincronizador: Sincronizador

    init {
        val base = crearBaseDatos(AndroidSqliteDriver(BaseDatos.Schema, instrumentacion.targetContext, null))
        ajustes = AjustesCompartir({ base }, Dispatchers.IO)
        sincronizador =
            Sincronizador(
                conexion = conexion,
                ajustes = ajustes,
                identificadores = RepositorioIdentificadores({ base }, Dispatchers.IO),
                envios = RepositorioEnvios({ base }, Dispatchers.IO, { false }) { "0".repeat(32) },
                lista = RepositorioLista({ base }, Dispatchers.IO),
                reloj = Clock.System,
                nuevoSecreto = { "a".repeat(64) },
            )
    }

    private val compartir = Compartir(sincronizador) {}
    private var terminadas = 0

    private val modelo = nuevoModelo()

    private fun nuevoModelo() = ModeloAvisar(
        PeticionesAvisar(
            activar = { codigo -> compartir.activar(codigo).also { terminadas++ } },
            desactivar = compartir::desactivar,
            borrados = { compartir.borrados },
        ),
        ambito = CoroutineScope(Dispatchers.Main.immediate),
        alDecidir = {},
        alFallar = {},
    )

    private fun enPrincipal(hacer: () -> Unit) = instrumentacion.runOnMainSync(hacer)

    private fun pedirCodigo() {
        enPrincipal { modelo.avisar() }
        esperarHasta { modelo.paso == PasoAvisar.CODIGO }
        modelo.codigo = "AAAAAAAA"
    }

    /** Pide con el código, lo deja mientras espera y solo entonces suelta [ruta]. */
    private fun dejarMientrasEspera(
        ruta: String,
        dejar: () -> Unit,
    ) {
        enPrincipal { modelo.seguir() }
        esperarHasta { ruta in rutas }
        enPrincipal(dejar)
        retenidas.getValue(ruta).complete(Unit)
        esperarHasta { terminadas == 2 }

        assertNull(runBlocking { ajustes.permisoDesde() })
        assertNotEquals(PasoAvisar.GRACIAS, modelo.paso)
    }

    @Test
    fun sinNingunaPasada() {
        pedirCodigo()
        retenidas["/v1/alta"] = CompletableDeferred()

        dejarMientrasEspera("/v1/alta") { modelo.atras() }
    }

    // Como al tocar el aviso de una llamada, volver a la pregunta y decir que no.
    @Test
    fun alCerrarLaPantallaYDecirQueNoEnOtra() {
        pedirCodigo()
        retenidas["/v1/alta"] = CompletableDeferred()

        dejarMientrasEspera("/v1/alta") {
            val pantalla = ViewModelStore()
            ViewModelProvider.create(pantalla, viewModelFactory { initializer { modelo } })[ModeloAvisar::class]
            pantalla.clear()
            nuevoModelo().ahoraNo()
        }
    }

    // Como si Android cierra la app en las gracias y al volver sale la pregunta.
    @Test
    fun ahoraNoApagaUnSiYaGuardado() {
        pedirCodigo()
        enPrincipal { modelo.seguir() }
        esperarHasta { modelo.paso == PasoAvisar.GRACIAS }
        assertNotNull(runBlocking { ajustes.permisoDesde() })

        enPrincipal { nuevoModelo().ahoraNo() }

        esperarHasta { runBlocking { ajustes.permisoDesde() } == null }
    }

    @Test
    fun conUnaPasadaEsperandoUnReintento() {
        sinRespuesta = true
        assertEquals(false, runBlocking { sincronizador.sincronizar() })
        sinRespuesta = false
        pedirCodigo()
        retenidas["/v1/alta"] = CompletableDeferred()

        dejarMientrasEspera("/v1/alta") { modelo.ahoraNo() }
    }

    @Test
    fun conUnaPasadaEnMarcha() = runBlocking {
        pedirCodigo()
        retenidas["/v1/lista"] = CompletableDeferred()
        val pasada = async(Dispatchers.IO) { sincronizador.sincronizar() }
        esperarHasta { "/v1/lista" in rutas }

        dejarMientrasEspera("/v1/lista") { modelo.ahoraNo() }

        pasada.await()
        assertEquals(emptyList<String>(), rutas.filter { it == "/v1/alta" })
    }
}
