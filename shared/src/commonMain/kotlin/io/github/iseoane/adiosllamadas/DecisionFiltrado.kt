// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.Direccion
import io.github.iseoane.adiosllamadas.datos.MarcaNumero
import io.github.iseoane.adiosllamadas.datos.Modo400
import io.github.iseoane.adiosllamadas.datos.ModoAplicado
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada

/** Lo que se sabe de un número respecto de la agenda. [SIN_COMPROBAR]: sin permiso, con error o sin tiempo. */
enum class EstadoAgenda {
    EN_AGENDA,
    FUERA,
    SIN_COMPROBAR,
}

enum class RespuestaFiltrado {
    PERMITIR,
    SILENCIAR,
    COLGAR,
}

/** Qué se responde al sistema y qué se guarda; [evento] es nulo si la llamada no se registra. */
data class Decision(
    val respuesta: RespuestaFiltrado,
    val evento: DatosEvento?,
) {
    companion object {
        val SUENA_SIN_REGISTRO = Decision(RespuestaFiltrado.PERMITIR, null)
    }
}

/** Decide qué hacer con una llamada entrante. */
class DecisionFiltrado(
    private val motor: MotorReglas = MotorReglas(listOf(ReglaPrefijoComercial)),
    private val contexto: ContextoRegla = ContextoSinHistorial,
) {
    /**
     * Las llamadas de la agenda y las de número oculto suenan y no se registran. Con la agenda
     * [EstadoAgenda.SIN_COMPROBAR] solo se registran las comerciales, porque cualquier otra puede ser de
     * un contacto.
     *
     * [marca] es lo que el usuario decidió del número. Los números 400 siguen [modo]; con [modo] nulo,
     * porque no se ha podido leer, suenan, y también los que dijo que no eran publicidad, que no cuentan
     * como tal. Las demás solo se silencian si el usuario silenció el número; también con la agenda sin
     * comprobar, porque lo decidió él. La puntuación no frena ninguna.
     */
    fun decidir(
        llamada: LlamadaEntrante,
        agenda: EstadoAgenda,
        modo: Modo400?,
        marca: MarcaNumero? = null,
    ): Decision {
        if (llamada.numero.tipo == TipoNumero.OCULTO || agenda == EstadoAgenda.EN_AGENDA) {
            return Decision.SUENA_SIN_REGISTRO
        }
        val es400 = llamada.numero.tipo == TipoNumero.COMERCIAL_400
        val descartado = es400 && marca == MarcaNumero.NO_ES_PUBLICIDAD
        val publicidad = es400 && !descartado
        val motivoSilencio = marca?.takeIf { !es400 }?.let(::motivoSilencio)
        val evaluado = if (descartado) SIN_OPINION else motor.evaluar(llamada, contexto)
        val aplicado =
            when {
                publicidad -> aplicar(modo)
                motivoSilencio != null -> ModoAplicado.SILENCIAR
                else -> ModoAplicado.NINGUNO
            }
        val resultado = evaluado.copy(motivos = evaluado.motivos + listOfNotNull(motivoSilencio))
        val respuesta =
            when (aplicado) {
                ModoAplicado.SILENCIAR -> RespuestaFiltrado.SILENCIAR
                ModoAplicado.RECHAZAR -> RespuestaFiltrado.COLGAR
                ModoAplicado.AVISAR, ModoAplicado.NINGUNO -> RespuestaFiltrado.PERMITIR
            }
        val seRegistra = agenda == EstadoAgenda.FUERA || publicidad
        return Decision(respuesta, evento(llamada, resultado, aplicado).takeIf { seRegistra })
    }

    private fun motivoSilencio(marca: MarcaNumero) = when (marca) {
        MarcaNumero.SILENCIADO_A_MANO -> Motivos.SILENCIADO_A_MANO
        MarcaNumero.PUBLICIDAD -> Motivos.SILENCIADO_PUBLICIDAD
        MarcaNumero.ESTAFA -> Motivos.SILENCIADO_ESTAFA
        MarcaNumero.NO_ES_PUBLICIDAD -> null
    }

    private fun aplicar(modo: Modo400?) = when (modo) {
        Modo400.SILENCIAR -> ModoAplicado.SILENCIAR
        Modo400.RECHAZAR -> ModoAplicado.RECHAZAR
        Modo400.AVISAR -> ModoAplicado.AVISAR
        null -> ModoAplicado.NINGUNO
    }

    private fun evento(
        llamada: LlamadaEntrante,
        resultado: ResultadoRegla,
        aplicado: ModoAplicado,
    ) = DatosEvento(
        numeroOriginal = llamada.numeroOriginal,
        numeroNacional = llamada.numero.nacional,
        tipoNumero = llamada.numero.tipo,
        direccion = Direccion.ENTRANTE,
        instanteMs = llamada.instanteMs,
        timbreMs = null,
        resultado =
        when (aplicado) {
            ModoAplicado.SILENCIAR -> ResultadoLlamada.SILENCIADA
            ModoAplicado.RECHAZAR -> ResultadoLlamada.RECHAZADA
            ModoAplicado.AVISAR, ModoAplicado.NINGUNO -> ResultadoLlamada.DESCONOCIDO
        },
        modoAplicado = aplicado,
        puntuacion = resultado.puntuacion,
        categoria = resultado.categoria,
        motivos = resultado.motivos,
    )

    private companion object {
        val SIN_OPINION = ResultadoRegla(MotorReglas.PUNTUACION_MINIMA, emptyList(), Categoria.NINGUNA)
    }
}
