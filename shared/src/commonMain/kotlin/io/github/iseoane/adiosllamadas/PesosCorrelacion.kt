// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/** Pesos y márgenes iniciales del motor de puntuación; se recalibrarán en la fase 4. */
object PesosCorrelacion {
    /** Por un 400 recién recibido; se reduce a la mitad cada [VIDA_MEDIA_CERCANIA]. */
    const val CERCANIA_400 = 30.0
    val VIDA_MEDIA_CERCANIA = 24.hours

    const val MISMA_FRANJA = 15.0

    /** Diferencia máxima de hora del día para que dos llamadas estén en la misma franja. */
    val MARGEN_FRANJA = 45.minutes

    const val HORARIO_LABORAL = 10.0

    const val MISMO_TIMBRE = 15.0

    /** Diferencia máxima entre dos timbres iguales. */
    val MARGEN_TIMBRE = 3.seconds

    const val EL_400_PARA = 10.0

    /** Llamadas 400 que hacen falta para decir que han parado. */
    const val COMERCIALES_PARA_PARAR = 2

    const val POR_OTRO_NUMERO = 7.5
    const val MAXIMO_VARIOS_NUMEROS = 15.0

    const val INTERVALOS_REGULARES = 10.0

    /** Quien insiste a los pocos minutos suele tener prisa: un repartidor, un médico. */
    val INTERVALO_MINIMO = 30.minutes

    /** Cuánto pueden diferir dos intervalos parecidos, como parte del más largo. */
    const val TOLERANCIA_INTERVALOS = 0.15

    /** Y como máximo, para que llamar cada semana, más o menos, no parezca regular. */
    val TOLERANCIA_MAXIMA = 4.hours

    const val DEVOLUCION_SIN_TONO = 10.0
    const val DEVOLUCION_SIN_RESPUESTA = 5.0

    const val CONVERSACION_REAL = -40.0
    const val NOCHE_O_FIN_DE_SEMANA = -10.0
}
