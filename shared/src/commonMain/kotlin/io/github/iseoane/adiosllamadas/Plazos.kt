// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/** Los plazos de la app, juntos para poder ajustarlos. */
object Plazos {
    /** Una llamada conectada al menos este tiempo cuenta como contestada. */
    val CONTESTADA_MINIMO = 5.seconds

    /** A partir de este tiempo, la conversación resta en el motor de puntuación. */
    val CONVERSACION_REAL = 60.seconds

    /** Lo que dura el aviso «¿Quién te ha llamado?». */
    val NOTIFICACION_PREGUNTA = 30.minutes

    /** Lo que dura el «Gracias» tras responder desde el aviso. */
    val NOTIFICACION_GRACIAS = 4.seconds

    /** Lo que dura el aviso de una llamada silenciada, y el de las colgadas y las que suenan. */
    val NOTIFICACION_SILENCIADA = 2.hours

    /** Para responder o cambiar la respuesta. */
    val RESPUESTA = 24.hours

    /** Antigüedad máxima de un 400 para relacionarlo con otra llamada. */
    val VENTANA_CORRELACION = 72.hours

    /** Las llamadas más antiguas que esto no cuentan para la puntuación. */
    val HISTORIAL_PUNTUACION = 30.days

    /** Lo que se conserva el último fichero exportado, que otra app puede estar leyendo. */
    val CONSERVAR_EXPORTACION = 1.hours

    /** Lo que se intenta enviar una llamada compartida desde que se puede; después se descarta. */
    val ENVIO_REINTENTOS = 7.days

    /** Lo que dura el identificador de quien comparte antes de cambiarlo por otro. */
    val RENOVAR_IDENTIFICADOR = 90.days

    /** Lo que el servidor conserva una llamada. */
    val CONSERVA_EL_SERVIDOR = 90.days

    /** Desde que se bajó bien por última vez, lo que la lista de números marcados sigue contando. */
    val LISTA_VIGENTE = 14.days

    /** Cada cuánto se envía y se baja la lista. */
    val SINCRONIZAR = 12.hours
}
