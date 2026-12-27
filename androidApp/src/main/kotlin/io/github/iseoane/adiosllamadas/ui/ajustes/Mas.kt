// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.ui.componentes.BotonContorno
import io.github.iseoane.adiosllamadas.ui.componentes.PantallaConVolver
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/** Guardar o compartir las llamadas y «Acerca de la app». */
@Composable
fun PantallaMas(
    alExportar: () -> Unit,
    alVerAcerca: () -> Unit,
    alVolver: () -> Unit,
) {
    PantallaConVolver(stringResource(R.string.apartado_mas), alVolver) {
        BotonContorno(
            stringResource(R.string.exportar_titulo),
            icono = null,
            alExportar,
            Modifier.fillMaxWidth(),
        )
        BotonContorno(
            stringResource(R.string.acerca_titulo),
            R.drawable.ic_informacion,
            alVerAcerca,
            Modifier.fillMaxWidth(),
        )
        Text(
            stringResource(R.string.no_envia_nada),
            Modifier.padding(horizontal = 4.dp),
            color = Tema.colores.secundario,
            style = Letra.cuerpo,
        )
    }
}
