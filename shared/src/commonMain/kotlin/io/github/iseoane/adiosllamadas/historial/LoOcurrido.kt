// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.historial

import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.TipoNumero
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.ModoAplicado
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import kotlin.math.roundToLong

// Lo que se cuenta de una llamada sale de lo que se guardó de ella, nunca del ajuste actual.

/** En qué quedó una llamada. */
enum class Desenlace {
    NO_SONO,
    COLGADA,
    CONTESTADA,
    NO_CONTESTADA,
    SONO,
}

/** Qué hizo la app con una llamada. */
enum class Actuacion {
    SILENCIO,

    /** Silenció un número que el usuario había silenciado. */
    SILENCIO_POR_TI,
    COLGO,
    AVISO,

    /** Era de publicidad y sonó sin que la app aplicara ningún modo. */
    NO_PUDO_FRENAR,
    DEJO_SONAR,
}

val DatosEvento.desenlace: Desenlace
    get() = when (resultado) {
        ResultadoLlamada.SILENCIADA -> Desenlace.NO_SONO
        ResultadoLlamada.RECHAZADA -> Desenlace.COLGADA
        ResultadoLlamada.CONTESTADA -> Desenlace.CONTESTADA
        ResultadoLlamada.PERDIDA -> Desenlace.NO_CONTESTADA
        ResultadoLlamada.DESCONOCIDO -> Desenlace.SONO
    }

val DatosEvento.actuacion: Actuacion
    get() = when (modoAplicado) {
        ModoAplicado.SILENCIAR ->
            if (categoria == Categoria.COMERCIAL) Actuacion.SILENCIO else Actuacion.SILENCIO_POR_TI

        ModoAplicado.RECHAZAR -> Actuacion.COLGO

        ModoAplicado.AVISAR -> Actuacion.AVISO

        ModoAplicado.NINGUNO ->
            if (categoria == Categoria.COMERCIAL) Actuacion.NO_PUDO_FRENAR else Actuacion.DEJO_SONAR
    }

/**
 * El número que el usuario puede silenciar desde esta llamada. Nulo si no hay número nacional que guardar
 * o si es un 400, que sigue el modo elegido para los 400.
 */
val DatosEvento.numeroSilenciable: String?
    get() = numeroNacional?.takeIf { tipoNumero != TipoNumero.COMERCIAL_400 }

/** La app frena una llamada cuando la silencia o la cuelga: el móvil no suena. */
val ModoAplicado.frena: Boolean
    get() = this == ModoAplicado.SILENCIAR || this == ModoAplicado.RECHAZAR

/** Cuánto sonó una llamada. */
sealed interface Timbre {
    /** El móvil no sonó, así que no hay nada que contar. */
    data object NoSono : Timbre

    data object SinMedir : Timbre

    /** [segundos] es aproximado y nunca menor que 1. */
    data class Medido(
        val segundos: Long,
    ) : Timbre
}

val DatosEvento.timbre: Timbre
    get() {
        if (modoAplicado.frena) return Timbre.NoSono
        val medido = timbreMs ?: return Timbre.SinMedir
        return Timbre.Medido((medido / MS_POR_SEGUNDO).roundToLong().coerceAtLeast(1))
    }

private const val MS_POR_SEGUNDO = 1000.0

/** Las llamadas de publicidad de la última semana. */
data class ResumenSemanal(
    val frenadas: Int,
    val sonaron: Int,
)

fun resumir(comercialesPorModo: Map<ModoAplicado, Int>): ResumenSemanal {
    val (frenadas, sonaron) = comercialesPorModo.entries.partition { it.key.frena }
    return ResumenSemanal(frenadas.sumOf { it.value }, sonaron.sumOf { it.value })
}
