// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.bienvenida

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import io.github.iseoane.adiosllamadas.AplicacionAdiosLlamadas
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.ui.avisar.RutaAvisar

/** Une la pantalla de bienvenida con el rol, los permisos y los ajustes del sistema. */
@Composable
fun RutaBienvenida(
    preferencias: PreferenciasBienvenida,
    alContinuar: () -> Unit,
) {
    val permisos = recordarPeticionPermisos(preferencias)
    val aplicacion = LocalContext.current.applicationContext as AplicacionAdiosLlamadas
    // Se decide al entrar: responder no quita el paso que se está viendo.
    val preguntar = rememberSaveable { aplicacion.dependencias.compartir != null && !preferencias.avisarDecidido }
    val terminar = {
        preferencias.terminar()
        alContinuar()
    }
    PantallaBienvenida(
        estado = permisos.estado,
        alPulsar = permisos.pedir,
        alContinuar = terminar,
        avisar =
        if (preguntar) {
            { paso ->
                RutaAvisar(
                    preferencias,
                    textoFinal = R.string.empezar,
                    alTerminar = terminar,
                    alAtras = paso.alAtras,
                    arriba = paso.progreso,
                    atender = paso.atender,
                )
            }
        } else {
            null
        },
    )
}
