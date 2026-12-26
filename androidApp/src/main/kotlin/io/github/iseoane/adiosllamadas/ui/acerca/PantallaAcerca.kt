// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.acerca

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.ui.componentes.BotonPrincipal
import io.github.iseoane.adiosllamadas.ui.componentes.BotonVolver
import io.github.iseoane.adiosllamadas.ui.componentes.Tarjeta
import io.github.iseoane.adiosllamadas.ui.componentes.TextoDeFallo
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/** «Acerca de la app». [alVerCodigo] dice si el enlace se ha podido abrir. */
@Composable
fun PantallaAcerca(
    version: String,
    avisos: List<AvisoLegal>,
    alVerCodigo: () -> Boolean,
    alVolver: () -> Unit,
) {
    var sinNavegador by rememberSaveable { mutableStateOf(false) }
    Surface(Modifier.fillMaxSize(), color = Tema.colores.fondo, contentColor = Tema.colores.tinta) {
        // Los avisos legales son muy largos: solo se dibuja lo que se ve.
        LazyColumn(
            modifier = Modifier.safeDrawingPadding(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { BotonVolver(alVolver) }
            item { Titulo(stringResource(R.string.acerca_titulo), Letra.tituloHistorial) }
            item { EstaApp(version, sinNavegador, alVerCodigo = { sinNavegador = !alVerCodigo() }) }
            avisos.forEach { aviso ->
                item { Titulo(aviso.titulo, Letra.tituloTarjeta) }
                item { Text(aviso.entrada, Modifier.padding(horizontal = 4.dp), style = Letra.cuerpo) }
                items(parrafos(aviso.licencia)) { parrafo ->
                    Text(
                        parrafo,
                        Modifier.padding(horizontal = 4.dp),
                        color = Tema.colores.secundario,
                        style = Letra.cuerpo,
                    )
                }
            }
        }
    }
}

@Composable
private fun EstaApp(
    version: String,
    sinNavegador: Boolean,
    alVerCodigo: () -> Unit,
) {
    Tarjeta {
        Text(stringResource(R.string.app_name), style = Letra.tituloTarjeta)
        Text(stringResource(R.string.acerca_version, version), style = Letra.cuerpo)
        Text(stringResource(R.string.acerca_licencia), style = Letra.cuerpo)
        Text(stringResource(R.string.acerca_repositorio), style = Letra.cuerpo)
        BotonPrincipal(
            stringResource(R.string.acerca_ver_codigo),
            alPulsar = alVerCodigo,
            modifier = Modifier.padding(top = 4.dp),
        )
        if (sinNavegador) TextoDeFallo(stringResource(R.string.acerca_sin_navegador))
    }
}

@Composable
private fun Titulo(
    texto: String,
    estilo: TextStyle,
) {
    Text(texto, Modifier.padding(horizontal = 4.dp).semantics { heading() }, style = estilo)
}

// Los saltos de línea del fichero cortarían los renglones a destiempo en una pantalla estrecha.
private fun parrafos(licencia: String): List<String> = licencia
    .split(Regex("\\n\\s*\\n"))
    .map { parrafo -> parrafo.lines().joinToString(" ") { it.trim() }.trim() }
    .filter { it.isNotEmpty() }
