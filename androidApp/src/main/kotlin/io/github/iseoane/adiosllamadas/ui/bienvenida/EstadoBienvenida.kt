// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.bienvenida

/** Los pasos de la bienvenida, en el orden en que se muestran. Solo [FILTRAR] es obligatorio. */
enum class Paso { FILTRAR, CONTACTOS, AVISOS, LLAMADAS }

enum class EstadoPaso {
    PENDIENTE,

    /** Android ya no deja preguntar: solo se puede conceder en los ajustes del móvil. */
    EN_AJUSTES,
    HECHO,

    /** El móvil no ofrece el rol de filtrado. */
    NO_DISPONIBLE,
}

data class EstadoBienvenida(
    val filtrar: EstadoPaso,
    val contactos: EstadoPaso,
    val avisos: EstadoPaso,
    val llamadas: EstadoPaso,
    /** El aviso de un número desconocido se ve; puede verse aunque a [avisos] le falte algo. */
    val seAvisaDeDesconocidos: Boolean = avisos == EstadoPaso.HECHO,
) {
    val puedeContinuar get() = filtrar == EstadoPaso.HECHO

    /** Si están concedidos el rol y todos los permisos. */
    val completa get() = Paso.entries.all { this[it] == EstadoPaso.HECHO }

    operator fun get(paso: Paso) = when (paso) {
        Paso.FILTRAR -> filtrar
        Paso.CONTACTOS -> contactos
        Paso.AVISOS -> avisos
        Paso.LLAMADAS -> llamadas
    }
}

/** El índice del paso que cierra la bienvenida, el de los bloqueos ajenos, detrás de los permisos. */
val PASO_FINAL = Paso.entries.size

/** El índice del paso que pregunta si avisar a otros usuarios, cuando se pregunta. */
val PASO_AVISAR = PASO_FINAL + 1

/**
 * El paso que se ve: el primero sin conceder desde [posicion], o [PASO_FINAL] si no queda ninguno. Sin el
 * rol se ve siempre el primero, que es obligatorio.
 */
fun EstadoBienvenida.pasoEnPantalla(posicion: Int) = if (!puedeContinuar) {
    Paso.FILTRAR.ordinal
} else {
    (posicion until PASO_FINAL).firstOrNull { this[Paso.entries[it]] != EstadoPaso.HECHO } ?: PASO_FINAL
}

/**
 * El paso al que lleva «Atrás» desde [indice]: el anterior sin conceder, o nulo si no hay ninguno. Desde
 * [PASO_AVISAR], siempre [PASO_FINAL].
 */
fun EstadoBienvenida.pasoAnterior(indice: Int): Int? {
    if (indice == PASO_AVISAR) return PASO_FINAL
    val anteriores = indice - 1 downTo 0
    return anteriores.firstOrNull { this[Paso.entries[it]] != EstadoPaso.HECHO }
}

// Android no dice si volverá a mostrar un diálogo. Tras dos negativas seguidas se va a los ajustes: con el
// rol, desde la segunda se puede marcar «No volver a preguntar»; con un permiso, dos cierres seguidos
// sin contestar pueden ser en realidad un bloqueo que no se ha notado.
private const val NEGATIVAS_PARA_AJUSTES = 2

// Por debajo de este tiempo la petición se da por devuelta sin diálogo. El del rol tarda en frío cerca de
// un segundo y pide leer y elegir; el de un permiso sale antes y se puede cerrar enseguida. Equivocarse
// solo lleva antes a los ajustes.
private const val MINIMO_DIALOGO_ROL_MS = 2_000L
private const val MINIMO_DIALOGO_PERMISO_MS = 500L

fun negativasTrasCancelarRol(
    negativas: Int,
    esperaMs: Long,
) = if (esperaMs < MINIMO_DIALOGO_ROL_MS) NEGATIVAS_PARA_AJUSTES else negativas + 1

/**
 * Las negativas que constan de un permiso después de otra más. [explicaba] y [explica] dicen si Android
 * pedía explicar el permiso antes y después: lo pide tras un rechazo mientras aún deja preguntar, y no
 * cuenta como rechazo cerrar el diálogo sin contestar.
 */
fun negativasTrasNegarPermiso(
    negativas: Int,
    explicaba: Boolean,
    explica: Boolean,
    esperaMs: Long,
) = when {
    explica -> 0
    explicaba || esperaMs < MINIMO_DIALOGO_PERMISO_MS -> NEGATIVAS_PARA_AJUSTES
    else -> negativas + 1
}

fun estadoPaso(
    concedido: Boolean,
    negativas: Int,
) = when {
    concedido -> EstadoPaso.HECHO
    negativas >= NEGATIVAS_PARA_AJUSTES -> EstadoPaso.EN_AJUSTES
    else -> EstadoPaso.PENDIENTE
}

/** Un paso que en esta versión de Android solo se cambia en los ajustes. */
fun estadoSoloEnAjustes(concedido: Boolean) = if (concedido) EstadoPaso.HECHO else EstadoPaso.EN_AJUSTES
