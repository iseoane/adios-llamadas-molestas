// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.bienvenida

import androidx.compose.runtime.Composable

/** Une la pantalla de bienvenida con el rol, los permisos y los ajustes del sistema. */
@Composable
fun RutaBienvenida(
    preferencias: PreferenciasBienvenida,
    alContinuar: () -> Unit,
) {
    val permisos = recordarPeticionPermisos(preferencias)
    PantallaBienvenida(
        estado = permisos.estado,
        alPulsar = permisos.pedir,
        alContinuar = {
            preferencias.terminada = true
            alContinuar()
        },
    )
}
