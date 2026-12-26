// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

/** Criterio que [MotorReglas] aplica a una llamada entrante. */
interface Regla {
    val id: String

    /** Devuelve nulo si la regla no tiene nada que decir de la llamada. */
    fun evaluar(
        llamada: LlamadaEntrante,
        contexto: ContextoRegla,
    ): ResultadoRegla?
}

data class ResultadoRegla(
    val puntuacion: Int,
    val motivos: List<String>,
    val categoria: Categoria,
    /** El número queda descartado: no cuenta lo que digan las demás reglas. */
    val descarta: Boolean = false,
    /** Las señales que han contado en la puntuación. */
    val senales: Set<Senal> = emptySet(),
    /** Sale de lo que el usuario dijo del número: el nivel no pide nada más. */
    val delUsuario: Boolean = false,
)

/** Señales del motor de puntuación. Las que no son [aFavor] restan. */
enum class Senal(
    val aFavor: Boolean = true,
) {
    CERCANIA_400,
    MISMA_FRANJA,
    HORARIO_LABORAL,
    MISMO_TIMBRE,
    EL_400_PARA,
    VARIOS_MOVILES,
    INTERVALOS_REGULARES,
    DEVOLUCION_SIN_EXITO,
    CONVERSACION_REAL(aFavor = false),
    NOCHE_O_FIN_DE_SEMANA(aFavor = false),
}

enum class Categoria {
    /** Solo de los números 400. */
    COMERCIAL,
    SOSPECHOSA,

    /** Solo sale de una respuesta del usuario. */
    ESTAFA,
    NINGUNA,
}
