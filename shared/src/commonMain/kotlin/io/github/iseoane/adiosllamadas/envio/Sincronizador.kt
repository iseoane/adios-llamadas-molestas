// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.envio

import io.github.iseoane.adiosllamadas.Plazos
import io.github.iseoane.adiosllamadas.datos.AjustesCompartir
import io.github.iseoane.adiosllamadas.datos.CandidataConSecreto
import io.github.iseoane.adiosllamadas.datos.EstadoIdentificador
import io.github.iseoane.adiosllamadas.datos.Identificador
import io.github.iseoane.adiosllamadas.datos.RepositorioEnvios
import io.github.iseoane.adiosllamadas.datos.RepositorioIdentificadores
import io.github.iseoane.adiosllamadas.datos.RepositorioLista
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

/** En qué ha quedado encender «Avisar a otros». */
enum class ResultadoActivar {
    ACTIVADO,
    HACE_FALTA_CODIGO,
    CODIGO_NO_VALE,

    /** No hay conexión o el servidor no puede ahora. */
    REPETIR_MAS_TARDE,
}

/**
 * Si ahora se comparte, y si se quiere pero el servidor ha dejado de admitir el código. [hayQueBorrar]: queda
 * algo en el servidor cuyo borrado no se ha pedido. [porBorrar]: se ha pedido y el servidor no lo ha confirmado.
 */
data class Comparte(
    val compartiendo: Boolean,
    val codigoNoVale: Boolean,
    val hayQueBorrar: Boolean,
    val porBorrar: Boolean,
)

// Cada una espera lo suyo cuando el servidor pide esperar. Las bajas, aparte: no gastan el límite del día.
private enum class Espera { BORRAR, RENOVAR, BAJAS, LLAMADAS, LISTA }

/**
 * Habla con el servidor: envía, corrige y borra lo compartido, renueva el secreto y baja la lista. No sabe nada
 * de Android. [nuevoSecreto] da 64 cifras hexadecimales que nadie pueda adivinar.
 */
@Suppress(
    "LongParameterList", // Son sus dependencias, y las pruebas sustituyen cada una.
    "TooManyFunctions", // Una por paso de la pasada y por cada cosa que puede pedir la persona.
)
class Sincronizador(
    conexion: Conexion,
    private val ajustes: AjustesCompartir,
    private val identificadores: RepositorioIdentificadores,
    private val envios: RepositorioEnvios,
    private val lista: RepositorioLista,
    private val reloj: Clock,
    private val nuevoSecreto: () -> String,
) {
    private val cliente = ClienteServidor(conexion)
    private val selector = SelectorEnvio(Plazos)

    // Dos a la vez mandarían lo mismo dos veces.
    private val cerrojo = Mutex()

    // Apagar no espera a la pasada en marcha, así que lo que la espere o esté en camino no puede deshacerlo.
    private val cerrojoPermiso = Mutex()
    private var vecesApagado = 0

    // Si en esta pasada algo ha quedado para cuando diga el servidor.
    private var aplazado = false

    /** Si para compartir hace falta un código de invitación. */
    suspend fun haceFaltaCodigo(): Boolean = identificadores.enVigor() == null

    /** Avisa al suscribirse y cada vez que ha podido cambiar [comparte]. */
    val cambiosAlCompartir: Flow<Unit> get() = merge(ajustes.cambios, identificadores.cambios)

    suspend fun comparte(): Comparte {
        val quiere = ajustes.permisoDesde() != null
        val estados = identificadores.todos().map { it.estado }
        val admitido = EstadoIdentificador.EN_VIGOR in estados
        // Uno pendiente no se ha llegado a usar para enviar nada.
        val sinPedir = estados.any { it != EstadoIdentificador.PENDIENTE && it != EstadoIdentificador.POR_BORRAR }
        return Comparte(
            compartiendo = quiere && admitido,
            codigoNoVale = quiere && !admitido,
            hayQueBorrar = sinPedir,
            porBorrar = EstadoIdentificador.POR_BORRAR in estados,
        )
    }

    /** Enciende compartir, desde ahora. [codigo] solo cuenta si [haceFaltaCodigo]. */
    suspend fun activar(codigo: String?): ResultadoActivar {
        // Se cuenta antes de esperar a la pasada en marcha: lo que se apague desde ahora es posterior.
        val antes = cerrojoPermiso.withLock { vecesApagado }
        // Sin esperar a la pasada en marcha: la pantalla del código se abre al momento.
        if (codigo == null && haceFaltaCodigo()) return ResultadoActivar.HACE_FALTA_CODIGO
        return cerrojo.withLock {
            if (haceFaltaCodigo()) {
                if (codigo == null) return@withLock ResultadoActivar.HACE_FALTA_CODIGO
                val pendiente =
                    siNoSeHaApagado(antes) { identificadores.pendiente(reloj.now(), nuevoSecreto) }
                        ?: return@withLock ResultadoActivar.REPETIR_MAS_TARDE
                when (cliente.darDeAlta(pendiente.secreto.valor, codigo)) {
                    is Resultado.Hecho ->
                        // Falso si mientras tanto ha pedido borrar lo compartido.
                        if (!identificadores.ponerEnVigor(pendiente, reloj.now())) {
                            return@withLock ResultadoActivar.REPETIR_MAS_TARDE
                        }

                    Resultado.NoAdmitida, Resultado.NoVale -> return@withLock ResultadoActivar.CODIGO_NO_VALE

                    is Resultado.Ocupado, Resultado.SinRespuesta -> return@withLock ResultadoActivar.REPETIR_MAS_TARDE
                }
            }
            val encendido = siNoSeHaApagado(antes) { ajustes.permitir(reloj.now()) }
            if (encendido == null) ResultadoActivar.REPETIR_MAS_TARDE else ResultadoActivar.ACTIVADO
        }
    }

    // Nulo, sin hacer nada, si se ha apagado desde que se contaron [antes] veces.
    private suspend fun <T : Any> siNoSeHaApagado(
        antes: Int,
        hacer: suspend () -> T,
    ): T? = cerrojoPermiso.withLock { if (vecesApagado == antes) hacer() else null }

    /** Deja de compartir al momento, aunque haya un envío en marcha: no sale ningún lote de llamadas más. */
    suspend fun desactivar() = apagar { ajustes.retirarPermiso() }

    /**
     * Deja de compartir y pide borrar todo lo compartido. La petición queda anotada al momento, sin esperar a la
     * pasada en marcha; la manda [sincronizar].
     */
    suspend fun borrarLoCompartido() = apagar { ajustes.retirarPermisoYPedirBorrado() }

    private suspend fun apagar(guardar: suspend () -> Unit) = cerrojoPermiso.withLock {
        vecesApagado++
        guardar()
    }

    /** Devuelve falso si algo se ha quedado sin hacer y conviene repetirlo pronto. */
    suspend fun sincronizar(): Boolean = cerrojo.withLock {
        aplazado = false
        identificadores.olvidarCaducados(reloj.now())
        val conConexion = borrarLoPedido() && renovar() && enviar() && bajarLista()
        conConexion && !aplazado
    }

    private suspend fun <T> conEspera(
        espera: Espera,
        pedir: suspend () -> Resultado<T>,
    ): Resultado<T> {
        val clave = espera.name.lowercase()
        val ahora = reloj.now()
        // Más de lo que se puede pedir es que el reloj del móvil ha cambiado.
        val falta = ajustes.noAntesDe(clave)?.minus(ahora)?.takeIf { it > Duration.ZERO && it <= ESPERA_MAXIMA }
        val resultado = if (falta == null) pedir() else Resultado.Ocupado(falta)
        if (resultado is Resultado.Ocupado) {
            aplazado = true
            ajustes.esperarHasta(clave, ahora + resultado.reintentarEn)
        }
        return resultado
    }

    // Cada paso devuelve falso si no hay conexión.

    private suspend fun borrarLoPedido(): Boolean {
        for (identificador in identificadores.todos().filter { it.estado == EstadoIdentificador.POR_BORRAR }) {
            when (conEspera(Espera.BORRAR) { cliente.borrar(identificador.secreto.valor) }) {
                is Resultado.Hecho -> identificadores.borrar(identificador)

                Resultado.SinRespuesta -> return false

                // No se da por borrado lo que no lo está.
                is Resultado.Ocupado, Resultado.NoAdmitida, Resultado.NoVale -> Unit
            }
        }
        return true
    }

    private suspend fun renovar(): Boolean {
        // De una vez: un borrado pedido después ve también el secreto nuevo, y uno anterior impide crearlo.
        val cambio =
            cerrojoPermiso.withLock {
                identificadores
                    .enVigor()
                    ?.takeIf { tocaRenovar(it) && ajustes.permisoDesde() != null }
                    ?.let { it to identificadores.pendiente(reloj.now(), nuevoSecreto) }
            }
        return cambio == null || cambiarSecreto(cambio.first, cambio.second)
    }

    private fun tocaRenovar(actual: Identificador): Boolean {
        val desde = Instant.fromEpochMilliseconds(actual.desde_ms)
        return reloj.now() >= desde + Plazos.RENOVAR_IDENTIFICADOR
    }

    private suspend fun cambiarSecreto(
        actual: Identificador,
        nuevo: Identificador,
    ): Boolean {
        val resultado = conEspera(Espera.RENOVAR) { cliente.renovar(actual.secreto.valor, nuevo.secreto.valor) }
        when (resultado) {
            is Resultado.Hecho -> identificadores.ponerEnVigor(nuevo, reloj.now())

            Resultado.NoVale -> identificadores.noVale(actual, reloj.now())

            // Se repite en otra pasada: mientras tanto sirve el que hay.
            is Resultado.Ocupado, Resultado.NoAdmitida, Resultado.SinRespuesta -> Unit
        }
        return resultado != Resultado.SinRespuesta
    }

    private suspend fun enviar(): Boolean {
        val ahora = reloj.now()
        val permiso = ajustes.permisoDesde()
        // Sin un secreto en vigor se ha dejado de enviar, también las correcciones: solo quedan las bajas.
        val permisoDesde = permiso.takeIf { identificadores.enVigor() != null }
        val cambios =
            envios.candidatas(ahora, mirarTodas = permisoDesde != null).mapNotNull {
                cambio(it, permisoDesde, ahora)?.let { cambio -> it.identificador to cambio }
            }
        // En lotes aparte, para que ni un límite ni un rechazo de las llamadas detengan las bajas.
        val (bajas, mandadas) = cambios.partition { it.second is CambioEnvio.Borrar }
        // La persona ha podido apagarlo, o volver a encenderlo, mientras salía el lote anterior.
        val puedenSalir = suspend { ajustes.permisoDesde() == permiso && identificadores.enVigor() != null }
        return enviarEnLotes(bajas, Espera.BAJAS) { true } && enviarEnLotes(mandadas, Espera.LLAMADAS, puedenSalir)
    }

    private fun cambio(
        candidata: CandidataConSecreto,
        permisoDesde: Instant?,
        ahora: Instant,
    ): CambioEnvio? {
        val llamada = candidata.candidata
        return when (val decision = selector.decidir(llamada, permisoDesde, ahora)) {
            is DecisionEnvio.Enviar -> CambioEnvio.Mandar(llamada.evento.id, decision.llamada)
            DecisionEnvio.DarDeBaja -> CambioEnvio.Borrar(llamada.evento.id, llamada.idEnvio)
            DecisionEnvio.Nada -> null
        }
    }

    private suspend fun enviarEnLotes(
        cambios: List<Pair<Identificador, CambioEnvio>>,
        espera: Espera,
        seguir: suspend () -> Boolean,
    ): Boolean {
        val lotes =
            cambios
                .groupBy({ it.first }, { it.second })
                .flatMap { (identificador, suyos) -> enLotes(suyos).map { identificador to it } }
        var resultado: Resultado<*>? = null
        for ((identificador, lote) in lotes) {
            if (resultado is Resultado.Ocupado || resultado == Resultado.SinRespuesta || !seguir()) break
            // Ha podido dejar de servir con un lote anterior, o porque la persona pidió borrar.
            if (identificadores.sirve(identificador.id)) resultado = enviarLote(lote, identificador, espera)
        }
        return resultado != Resultado.SinRespuesta
    }

    private suspend fun enviarLote(
        lote: List<CambioEnvio>,
        identificador: Identificador,
        espera: Espera,
    ): Resultado<List<Rechazada>> {
        val mandadas = lote.filterIsInstance<CambioEnvio.Mandar>()
        val bajas = lote.filterIsInstance<CambioEnvio.Borrar>()
        val resultado =
            conEspera(espera) {
                envios.anotar(mandadas.associate { it.eventoId to it.llamada }, identificador, reloj.now())
                envios.anotarBajas(bajas.map { it.eventoId })
                val cuerpo = cuerpoDelLote(mandadas.map { it.llamada }, bajas.map { it.idEnvio })
                cliente.enviar(identificador.secreto.valor, cuerpo)
            }
        when (resultado) {
            is Resultado.Hecho -> {
                val rechazadas = resultado.valor.mapNotNull { mandadas.getOrNull(it.posicion)?.eventoId }.toSet()
                val porRetirado = resultado.valor.filter { it.porSecretoRetirado }
                val sinEnviar = porRetirado.mapNotNull { mandadas.getOrNull(it.posicion)?.eventoId }
                envios.cerrar(
                    confirmadas = mandadas.map { it.eventoId } - sinEnviar.toSet(),
                    olvidadas = bajas.map { it.eventoId } + sinEnviar,
                    sinMarca = mandadas.filter { it.llamada.respuesta == null }.map { it.eventoId } - rechazadas,
                )
            }

            // No se arregla repitiéndolo. Las bajas se vuelven a pedir: no se da por borrado lo que no lo está.
            Resultado.NoAdmitida -> envios.cerrar(confirmadas = mandadas.map { it.eventoId })

            Resultado.NoVale -> identificadores.noVale(identificador, reloj.now())

            is Resultado.Ocupado, Resultado.SinRespuesta -> Unit
        }
        return resultado
    }

    private suspend fun bajarLista(): Boolean {
        // La completa puede ir por detrás: después se piden los cambios que le falten.
        var intentos = 2
        var resultado: Resultado<ListaRemota>
        do {
            resultado = conEspera(Espera.LISTA) { cliente.lista(lista.version()) }
            if (resultado is Resultado.Hecho) lista.aplicar(resultado.valor, reloj.now())
        } while (--intentos > 0 && resultado is Resultado.Hecho && resultado.valor.completa)
        return resultado != Resultado.SinRespuesta
    }
}
