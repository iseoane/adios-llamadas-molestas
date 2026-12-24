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
) {
    val puedeContinuar get() = filtrar == EstadoPaso.HECHO

    operator fun get(paso: Paso) = when (paso) {
        Paso.FILTRAR -> filtrar
        Paso.CONTACTOS -> contactos
        Paso.AVISOS -> avisos
        Paso.LLAMADAS -> llamadas
    }
}

fun estadoPermiso(
    concedido: Boolean,
    bloqueado: Boolean,
) = when {
    concedido -> EstadoPaso.HECHO
    bloqueado -> EstadoPaso.EN_AJUSTES
    else -> EstadoPaso.PENDIENTE
}

// Android no dice si volverá a mostrar el diálogo del rol. Desde el segundo ofrece «No volver a
// preguntar», así que tras dos rechazos la petición puede volver sin mostrar nada.
private const val RECHAZOS_DEL_ROL = 2

// Una petición cancelada antes de este tiempo se toma como vuelta sin diálogo: en frío tarda cerca de un
// segundo, y leerlo y contestarlo, más. Cubre los rechazos que la app no tiene contados (datos borrados,
// o rol concedido en los ajustes y retirado después). Equivocarse solo lleva antes a los ajustes.
private const val MINIMO_PARA_CONTESTAR_MS = 2_000L

fun rechazosTrasCancelar(
    rechazos: Int,
    esperaMs: Long,
) = if (esperaMs < MINIMO_PARA_CONTESTAR_MS) RECHAZOS_DEL_ROL else rechazos + 1

fun estadoRol(
    disponible: Boolean,
    concedido: Boolean,
    rechazos: Int,
) = if (disponible) estadoPermiso(concedido, rechazos >= RECHAZOS_DEL_ROL) else EstadoPaso.NO_DISPONIBLE
