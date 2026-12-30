// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.ui.bienvenida.EstadoBienvenida
import io.github.iseoane.adiosllamadas.ui.bienvenida.EstadoPaso
import io.github.iseoane.adiosllamadas.ui.componentes.TarjetaInterruptor
import io.github.iseoane.adiosllamadas.ui.llamadas.Lectura

/** Si se avisa de los números que no están en los contactos. */
@Composable
fun PantallaDesconocidos(
    ajustes: Lectura<Ajustes>?,
    permisos: EstadoBienvenida,
    sinGuardar: Boolean,
    alCambiar: (Boolean) -> Unit,
    alVolver: () -> Unit,
) {
    ApartadoDeAjuste(stringResource(R.string.apartado_desconocidos), ajustes, sinGuardar, alVolver) {
        Desconocidos(it.avisarDesconocidos, permisos, alCambiar)
    }
}

@Composable
private fun Desconocidos(
    avisar: Boolean,
    permisos: EstadoBienvenida,
    alCambiar: (Boolean) -> Unit,
) {
    TarjetaInterruptor(
        stringResource(R.string.ajustes_desconocidos_interruptor),
        avisar,
        faltaParaAvisarDeDesconocidos(permisos)?.let { stringResource(it) },
        alCambiar,
    )
}

@StringRes
private fun faltaParaAvisarDeDesconocidos(permisos: EstadoBienvenida): Int? {
    val contactos = permisos.contactos != EstadoPaso.HECHO
    val avisos = !permisos.seAvisaDeDesconocidos
    return when {
        contactos && avisos -> R.string.desconocidos_sin_nada
        contactos -> R.string.desconocidos_sin_contactos
        avisos -> R.string.desconocidos_sin_avisos
        else -> null
    }
}
