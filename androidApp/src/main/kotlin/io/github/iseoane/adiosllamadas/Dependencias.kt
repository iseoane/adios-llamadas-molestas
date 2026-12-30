// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import android.content.Context
import android.util.Log
import io.github.iseoane.adiosllamadas.datos.AjustesCompartir
import io.github.iseoane.adiosllamadas.datos.ContextoHistorial
import io.github.iseoane.adiosllamadas.datos.CopiaModo400EnFichero
import io.github.iseoane.adiosllamadas.datos.CopiaSilenciadosEnFichero
import io.github.iseoane.adiosllamadas.datos.RepositorioAjustes
import io.github.iseoane.adiosllamadas.datos.RepositorioEnvios
import io.github.iseoane.adiosllamadas.datos.RepositorioIdentificadores
import io.github.iseoane.adiosllamadas.datos.RepositorioLista
import io.github.iseoane.adiosllamadas.datos.RepositorioLlamadas
import io.github.iseoane.adiosllamadas.datos.RepositorioRespuestas
import io.github.iseoane.adiosllamadas.datos.RepositorioSeguimiento
import io.github.iseoane.adiosllamadas.datos.RepositorioSilenciados
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoRespuesta
import io.github.iseoane.adiosllamadas.datos.crearBaseDatos
import io.github.iseoane.adiosllamadas.datos.crearDriver
import io.github.iseoane.adiosllamadas.envio.Compartir
import io.github.iseoane.adiosllamadas.envio.ConexionHttp
import io.github.iseoane.adiosllamadas.envio.ProgramadorEnvios
import io.github.iseoane.adiosllamadas.envio.Sincronizador
import io.github.iseoane.adiosllamadas.exportacion.Exportador
import io.github.iseoane.adiosllamadas.filtrado.Agenda
import io.github.iseoane.adiosllamadas.notificaciones.NotificacionPregunta
import io.github.iseoane.adiosllamadas.notificaciones.Notificaciones
import io.github.iseoane.adiosllamadas.ui.bienvenida.PreferenciasBienvenida
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import java.io.File
import java.security.SecureRandom
import kotlin.time.Clock

const val ETIQUETA_REGISTRO = "AdiosLlamadas"

private const val OCTETOS_DE_SECRETO = 32
private const val OCTETOS_DE_ENVIO = 16

/** Objetos que comparte toda la app. */
@Suppress("TooManyFunctions") // Una por cada cosa que piden las pantallas y los avisos.
class Dependencias(
    contexto: Context,
) {
    // Dura lo que el proceso: nadie lo cancela.
    private val ambito = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // Para lo que se pide desde una pantalla y sigue aunque se cierre. En el hilo principal, el de su estado.
    val ambitoDePantallas = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    // La base se abre al usarla por primera vez, siempre desde una corrutina de entrada y salida.
    private val baseDatos by lazy { crearBaseDatos(crearDriver(contexto)) }
    val repositorioAjustes by lazy {
        val copia = CopiaModo400EnFichero(File(contexto.filesDir, "modo_400"))
        RepositorioAjustes({ baseDatos }, Dispatchers.IO, copia, ::anotarFalloCopia)
    }
    val repositorioSilenciados by lazy {
        val copia = CopiaSilenciadosEnFichero(File(contexto.filesDir, "numeros_silenciados"))
        RepositorioSilenciados({ baseDatos }, Dispatchers.IO, copia, ::anotarFalloCopia)
    }
    val repositorioRespuestas by lazy {
        RepositorioRespuestas(repositorioSilenciados, { baseDatos }, Clock.System, Dispatchers.IO)
    }
    val repositorioLlamadas by lazy { RepositorioLlamadas(baseDatos, Dispatchers.IO) }
    val exportador = Exportador(contexto, { repositorioLlamadas }, Dispatchers.IO)
    private val repositorioSeguimiento by lazy { RepositorioSeguimiento(baseDatos, Dispatchers.IO) }

    private val notificaciones = Notificaciones(contexto)
    val notificacionPregunta = NotificacionPregunta(contexto)

    private val motorSospecha by lazy {
        val zona = { TimeZone.currentSystemDefault() }
        MotorReglas(listOf(ReglaRespuestaUsuario, ReglaCorrelacion400(zona), ReglaGeneral(zona)))
    }

    val preferenciasBienvenida by lazy { PreferenciasBienvenida(contexto) }

    // Solo el tipo del error: su mensaje puede llevar un número.
    private val alFallar = { error: Throwable ->
        Log.w(ETIQUETA_REGISTRO, "Fallo al filtrar: ${error.javaClass.name}")
        Unit
    }

    val seguimientoLlamadas =
        SeguimientoLlamadas(
            ambito = ambito,
            despachador = Dispatchers.IO,
            leer = { repositorioSeguimiento.leer() },
            guardar = { repositorioSeguimiento.guardar(it) },
            alFallar = alFallar,
            alMedirDuracion = { id ->
                repositorioRespuestas.marcarPregunta(id)?.let {
                    // Con la pregunta, el aviso de la misma llamada ya no aporta nada.
                    notificaciones.retirar(it.instanteMs)
                    notificacionPregunta.preguntar(it)
                }
            },
        )

    val filtroLlamadas =
        FiltroLlamadas(
            ambito = ambito,
            despachadorLecturas = Dispatchers.IO,
            estaEnAgenda = Agenda(contexto)::estaEnAgenda,
            leerCopiaModo = { repositorioAjustes.leerCopiaModo400() },
            leerModo = { repositorioAjustes.leerModo400() },
            leerCopiaMarcas = { repositorioSilenciados.leerCopia() },
            leerMarcas = { repositorioSilenciados.leer() },
            leerAvisarDesconocidos = { repositorioAjustes.leerAvisarDesconocidos() },
            esConocido = { repositorioRespuestas.esConocido(it) },
            puntuar = { motorSospecha.evaluar(it, ContextoHistorial(baseDatos, Clock.System, alFallar)) },
            guardar = { repositorioLlamadas.guardar(it) },
            completar = { id, datos -> repositorioLlamadas.completar(id, datos) },
            avisador = notificaciones,
            seguimiento = seguimientoLlamadas,
            alFallar = alFallar,
        )

    private val programadorEnvios by lazy { ProgramadorEnvios(contexto) }

    /**
     * Lo compartido con el servidor; nulo si la app se compiló sin su dirección. Hay un solo [Sincronizador] en
     * todo el proceso: sus cerrojos no protegen entre dos.
     */
    val compartir: Compartir? by lazy {
        BuildConfig.DIRECCION_SERVIDOR.takeIf { it.isNotEmpty() }?.let { direccion ->
            val aleatorio = SecureRandom()
            val cifras = { octetos: Int -> ByteArray(octetos).also(aleatorio::nextBytes).toHexString() }
            val sincronizador =
                Sincronizador(
                    conexion = ConexionHttp(direccion, ::anotarFalloConexion),
                    ajustes = AjustesCompartir({ baseDatos }, Dispatchers.IO),
                    identificadores = RepositorioIdentificadores({ baseDatos }, Dispatchers.IO),
                    envios =
                    RepositorioEnvios({ baseDatos }, Dispatchers.IO, Agenda(contexto)::estaEnAgenda) {
                        cifras(OCTETOS_DE_ENVIO)
                    },
                    lista = RepositorioLista({ baseDatos }, Dispatchers.IO),
                    reloj = Clock.System,
                    nuevoSecreto = { cifras(OCTETOS_DE_SECRETO) },
                )
            Compartir(sincronizador, programadorEnvios::enviarPronto)
        }
    }

    /**
     * Pide compartir, o deja de hacerlo y no llega a empezar si se está pidiendo. Sigue aunque se salga de la
     * pantalla. No bloquea.
     */
    fun cambiarCompartir(quiere: Boolean): Job = ambitoDePantallas.launch {
        runCatching { if (quiere) compartir?.encender() else compartir?.desactivar() }
            .onFailure(::anotarFalloCompartir)
    }

    /** Pide borrar lo compartido. Sigue aunque se salga de la pantalla. No bloquea. */
    fun borrarLoCompartido(): Job = ambitoDePantallas.launch {
        runCatching { compartir?.borrarLoCompartido() }.onFailure(::anotarFalloCompartir)
    }

    fun anotarFalloCompartir(error: Throwable) {
        // Solo el tipo del error: su mensaje puede llevar el código o un número.
        Log.w(ETIQUETA_REGISTRO, "Fallo al cambiar lo que se comparte: ${error.javaClass.name}")
    }

    /** Deja programados los envíos, o ninguna tarea si no hay servidor. No bloquea. */
    fun prepararEnvios() {
        ambito.launch {
            runCatching { if (compartir == null) programadorEnvios.cancelar() else programadorEnvios.programar() }
                .onFailure { Log.w(ETIQUETA_REGISTRO, "Fallo al programar los envíos: ${it.javaClass.name}") }
        }
    }

    /**
     * Guarda la respuesta dada en el aviso sobre la llamada [idLlamada] y cuenta en él lo que ha pasado. No
     * bloquea.
     */
    fun responderDesdeAviso(
        idLlamada: Long,
        respuesta: Respuesta,
    ): Job = ambito.launch {
        val resultado =
            runCatching { repositorioRespuestas.responder(idLlamada, respuesta, desdeAviso = true) }
                .onFailure { Log.w(ETIQUETA_REGISTRO, "Fallo al guardar la respuesta: ${it.javaClass.name}") }
        notificacionPregunta.respondida(idLlamada, resultado.getOrNull())
        // La pregunta no se retira: en su sitio están las gracias.
        if (resultado.getOrNull() is ResultadoRespuesta.Guardada) {
            val datos = runCatching { repositorioLlamadas.porId(idLlamada).first()?.datos }.getOrNull()
            val numero = datos?.let { formatearNumero(it.numeroOriginal, it.numeroNacional) }
            numero?.let { retirarSospechas(it, respuesta) }
        }
    }

    /** Quita los avisos de [numero], ya formateado, que sobran tras guardar [respuesta]. */
    fun retirarAvisos(
        numero: String,
        respuesta: Respuesta,
    ) {
        notificacionPregunta.retirarDe(numero)
        retirarSospechas(numero, respuesta)
    }

    private fun retirarSospechas(
        numero: String,
        respuesta: Respuesta,
    ) {
        if (respuesta == Respuesta.CONOCIDO) notificaciones.retirarSospechasDe(numero)
    }

    /**
     * Deja las copias del modo de los 400 y de las marcas de los números como la base, antes de la
     * siguiente llamada. No bloquea.
     */
    fun prepararCopias() {
        ambito.launch { runCatching { repositorioAjustes.igualarCopia() }.onFailure(::anotarFalloCopia) }
        ambito.launch { runCatching { repositorioSilenciados.igualarCopia() }.onFailure(::anotarFalloCopia) }
    }

    /** Borra los ficheros de llamadas ya compartidos. No bloquea. */
    fun limpiarExportaciones() {
        ambito.launch {
            // Solo el tipo del error.
            runCatching { exportador.limpiar() }
                .onFailure { Log.w(ETIQUETA_REGISTRO, "Fallo al borrar exportaciones: ${it.javaClass.name}") }
        }
    }

    // Solo el tipo del error: su mensaje puede llevar la dirección.
    private fun anotarFalloConexion(error: Throwable) {
        Log.w(ETIQUETA_REGISTRO, "Sin respuesta del servidor: ${error.javaClass.name}")
    }

    private fun anotarFalloCopia(error: Throwable) {
        Log.w(ETIQUETA_REGISTRO, "Fallo con una copia de la base: ${error.javaClass.name}")
    }
}
