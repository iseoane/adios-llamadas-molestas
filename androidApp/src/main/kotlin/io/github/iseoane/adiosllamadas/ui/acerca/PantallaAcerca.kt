// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.acerca

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.ui.componentes.BotonPrincipal
import io.github.iseoane.adiosllamadas.ui.componentes.PantallaConVolver
import io.github.iseoane.adiosllamadas.ui.componentes.Tarjeta
import io.github.iseoane.adiosllamadas.ui.tema.Letra

/**
 * «Acerca de la app». Los avisos legales llegan tal como están en sus ficheros. [alVerCodigo] dice si el
 * enlace se ha podido abrir.
 */
@Composable
fun PantallaAcerca(
    version: String,
    avisoFluentEmoji: String,
    licenciaApache: String,
    alVerCodigo: () -> Boolean,
    alVolver: () -> Unit,
) {
    var sinNavegador by remember { mutableStateOf(false) }
    PantallaConVolver(stringResource(R.string.acerca_titulo), alVolver) {
        Tarjeta {
            Text(stringResource(R.string.app_name), style = Letra.tituloTarjeta)
            Text(stringResource(R.string.acerca_version, version), style = Letra.cuerpo)
            Text(stringResource(R.string.acerca_licencia), style = Letra.cuerpo)
            Text(stringResource(R.string.acerca_repositorio), style = Letra.cuerpo)
            BotonPrincipal(
                stringResource(R.string.acerca_ver_codigo),
                alPulsar = { sinNavegador = !alVerCodigo() },
                modifier = Modifier.padding(top = 4.dp),
            )
            if (sinNavegador) Text(stringResource(R.string.acerca_sin_navegador), style = Letra.cuerpo)
        }
        Apartado(
            titulo = stringResource(R.string.acerca_icono_titulo),
            entrada = stringResource(R.string.acerca_icono),
            licencia = avisoFluentEmoji,
        )
        Apartado(
            titulo = stringResource(R.string.acerca_bibliotecas_titulo),
            entrada = stringResource(R.string.acerca_bibliotecas),
            licencia = licenciaApache,
        )
    }
}

@Composable
private fun Apartado(
    titulo: String,
    entrada: String,
    licencia: String,
) {
    Text(
        titulo,
        Modifier.fillMaxWidth().padding(horizontal = 4.dp).semantics { heading() },
        style = Letra.tituloTarjeta,
    )
    Text(entrada, Modifier.padding(horizontal = 4.dp), style = Letra.cuerpo)
    Tarjeta {
        parrafos(licencia).forEach { Text(it, style = Letra.cuerpo) }
    }
}

// Los saltos de línea del fichero cortarían los renglones a destiempo en una pantalla estrecha.
private fun parrafos(licencia: String): List<String> = licencia
    .split(Regex("\\n\\s*\\n"))
    .map { parrafo -> parrafo.lines().joinToString(" ") { it.trim() }.trim() }
    .filter { it.isNotEmpty() }
