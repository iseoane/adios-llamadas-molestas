// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/** Qué pasa si el móvil, la operadora u otra app bloquean llamadas antes de que lleguen. */
@Composable
fun ExplicacionBloqueos() {
    Tarjeta {
        Text(stringResource(R.string.bloqueo_titulo), Modifier.semantics { heading() }, style = Letra.tituloTarjeta)
        // Siempre a la vista y juntos: nadie desactiva un bloqueo sin saber que otras llamadas pueden sonar.
        // El espacio crece con la letra, para que se vea dónde empieza cada párrafo.
        val espacio = with(LocalDensity.current) { 12.sp.toDp() }
        Column(verticalArrangement = Arrangement.spacedBy(espacio)) {
            listOf(
                R.string.bloqueo_quien,
                R.string.bloqueo_llamadas_400,
                R.string.bloqueo_revisar,
                R.string.bloqueo_desactivar,
            ).forEach { Text(stringResource(it), color = Tema.colores.texto, style = Letra.cuerpo) }
        }
    }
}
