// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

/** Cómo de sospechoso es un número. */
enum class NivelAviso {
    NINGUNO,
    AMARILLO,
    ROJO,
}

object UmbralesAviso {
    /** Puntuación mínima del aviso amarillo. */
    const val AMARILLO = 30

    /** El aviso rojo pide más de esta puntuación. */
    const val ROJO_DESDE_MAS_DE = 60

    /** Señales a favor que pide, además, el aviso rojo. */
    const val SENALES_PARA_ROJO = 3
}

private val PROPIAS_DEL_NUMERO =
    setOf(Senal.MISMA_FRANJA, Senal.MISMO_TIMBRE, Senal.INTERVALOS_REGULARES, Senal.DEVOLUCION_SIN_EXITO)

/**
 * El nivel que corresponde a una puntuación ya sumada. Solo se avisa de móviles y fijos, salvo que la
 * puntuación venga de lo que dijo el usuario ([delUsuario]). Un fijo no pasa de amarillo, y necesita un
 * 400 anterior y alguna señal propia de su número. Tampoco pasa de amarillo un número con el que ya hubo
 * conversación, salvo por lo que dijo el usuario.
 */
internal fun nivelDeAviso(
    tipo: TipoNumero,
    puntuacion: Int,
    senales: Set<Senal>,
    delUsuario: Boolean,
): NivelAviso {
    val tresAFavor = senales.count { it.aFavor } >= UmbralesAviso.SENALES_PARA_ROJO
    val fijoSinPruebas =
        tipo == TipoNumero.GEOGRAFICO &&
            (Senal.CERCANIA_400 !in senales || senales.none { it in PROPIAS_DEL_NUMERO })
    val avisa = puntuacion >= UmbralesAviso.AMARILLO && (delUsuario || (sePuntua(tipo) && !fijoSinPruebas))
    val movilSinConversacion = tipo == TipoNumero.MOVIL && Senal.CONVERSACION_REAL !in senales
    val puedeSerRojo = delUsuario || (movilSinConversacion && tresAFavor)
    return when {
        !avisa -> NivelAviso.NINGUNO
        puntuacion > UmbralesAviso.ROJO_DESDE_MAS_DE && puedeSerRojo -> NivelAviso.ROJO
        else -> NivelAviso.AMARILLO
    }
}

/** Los únicos números que se puntúan por su relación con los 400: móviles y fijos. */
internal fun sePuntua(tipo: TipoNumero) = tipo == TipoNumero.MOVIL || tipo == TipoNumero.GEOGRAFICO
