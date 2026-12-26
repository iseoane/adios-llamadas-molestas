// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.historial.Calendario
import io.github.iseoane.adiosllamadas.historial.Historial
import io.github.iseoane.adiosllamadas.historial.ResumenSemanal
import io.github.iseoane.adiosllamadas.historial.desenlace
import io.github.iseoane.adiosllamadas.ui.componentes.BotonContorno
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/** La pantalla «Mis llamadas». Con [historial] nulo, porque aún se está leyendo, solo sale el título. */
@Composable
fun PantallaHistorial(
    historial: Lectura<Historial>?,
    alAbrir: (Long) -> Unit,
    alLlegarAlFinal: () -> Unit,
    alAjustes: () -> Unit,
) {
    Surface(Modifier.fillMaxSize(), color = Tema.colores.fondo, contentColor = Tema.colores.tinta) {
        Column(Modifier.safeDrawingPadding()) {
            Cabecera(alAjustes)
            // La lista se crea ya con datos: vacía, perdería la posición guardada.
            when (historial) {
                is Lectura.Hecha -> Lista(historial.valor, alAbrir, alLlegarAlFinal)

                Lectura.Fallida -> {
                    AvisoFalloLectura(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp))
                }

                null -> Unit
            }
        }
    }
}

// El botón pasa debajo del título cuando no caben juntos.
@Composable
private fun Cabecera(alAjustes: () -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(start = 24.dp, top = 24.dp, end = 12.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.historial_titulo),
            Modifier.semantics { heading() },
            style = Letra.tituloHistorial,
        )
        BotonContorno(stringResource(R.string.ajustes), R.drawable.ic_ajustes, alAjustes)
    }
}

@Composable
private fun Lista(
    historial: Historial,
    alAbrir: (Long) -> Unit,
    alLlegarAlFinal: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, top = 4.dp, end = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (historial.dias.isEmpty()) {
            item(key = "vacio") { Vacio() }
        } else {
            item(key = "resumen") { TarjetaResumen(historial.resumen) }
        }
        historial.dias.forEach { dia ->
            item(key = "dia-${dia.fecha}") {
                Text(
                    tituloDeDia(historial.calendario, dia.fecha),
                    Modifier.padding(start = 12.dp, top = 8.dp, end = 12.dp).semantics { heading() },
                    style = Letra.tituloTarjeta,
                )
            }
            items(dia.llamadas, key = { it.id }) { llamada ->
                Fila(historial.calendario, llamada, alPulsar = { alAbrir(llamada.id) })
            }
        }
        if (historial.hayMas) {
            // Al asomar el final se piden las siguientes.
            item(key = "mas") { LaunchedEffect(historial.cargadas) { alLlegarAlFinal() } }
        } else {
            item(key = "pie") { Pie() }
        }
    }
}

@Composable
private fun Vacio() {
    Text(
        stringResource(R.string.historial_vacio),
        Modifier.padding(horizontal = 12.dp, vertical = 16.dp),
        style = Letra.dato,
    )
}

@Composable
private fun TarjetaResumen(resumen: ResumenSemanal) {
    val colores = Tema.colores
    Column(
        modifier =
        Modifier
            .padding(horizontal = 4.dp)
            .fillMaxWidth()
            .background(colores.resumenFondo, RoundedCornerShape(24.dp))
            .padding(20.dp)
            .semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(stringResource(R.string.resumen_titulo), color = colores.resumenTinta, style = Letra.entrada)
        Text(titular(resumen), color = colores.resumenTinta, style = Letra.destacado)
        segundaLinea(resumen)?.let { Text(it, color = colores.resumenTinta, style = Letra.cuerpo) }
    }
}

@Composable
private fun titular(resumen: ResumenSemanal): String = when {
    resumen.frenadas > 0 -> pluralStringResource(R.plurals.resumen_frenadas, resumen.frenadas, resumen.frenadas)
    resumen.sonaron > 0 -> stringResource(R.string.resumen_ninguna_frenada)
    else -> stringResource(R.string.resumen_sin_publicidad)
}

@Composable
private fun segundaLinea(resumen: ResumenSemanal): String? = when {
    resumen.sonaron > 0 -> pluralStringResource(R.plurals.resumen_sonaron, resumen.sonaron, resumen.sonaron)
    resumen.frenadas > 0 -> stringResource(R.string.resumen_no_sono_ninguna)
    else -> null
}

@Composable
private fun Fila(
    calendario: Calendario,
    llamada: EventoLlamada,
    alPulsar: () -> Unit,
) {
    val categoria = llamada.datos.categoria
    val nombre = stringResource(textoDeCategoria(categoria))
    val numero = numeroEnPantalla(llamada.datos.numeroNacional, llamada.datos.numeroOriginal)
    val desenlace = stringResource(textoDeDesenlace(llamada.datos.desenlace))
    val hora = hora(calendario, llamada.datos.instanteMs)
    val nivel = llamada.datos.nivel.aspecto
    val frase =
        if (nivel == null) {
            stringResource(R.string.fila_frase, nombre, numero, desenlace, hora)
        } else {
            stringResource(R.string.fila_frase_con_nivel, nombre, numero, desenlace, hora, stringResource(nivel.texto))
        }
    val marco =
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Tema.colores.superficie)
            .clickable(role = Role.Button, onClick = alPulsar)
            // TalkBack lee la fila como una sola frase.
            .semantics(mergeDescendants = true) { contentDescription = frase }
            .heightIn(min = 64.dp)
            .padding(16.dp)
    val textos: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier.clearAndSetSemantics {}, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(nombre, style = Letra.tituloTarjeta)
            Text(
                stringResource(R.string.fila_subtitulo, numero, desenlace),
                color = Tema.colores.secundario,
                style = Letra.cuerpo,
            )
            nivel?.let { EtiquetaNivel(it) }
        }
    }
    val textoHora: @Composable (Modifier) -> Unit = { modifier ->
        Text(hora, modifier.clearAndSetSemantics {}, color = Tema.colores.secundario, style = Letra.cuerpo)
    }

    if (letraMuyGrande()) {
        Column(marco, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconoCategoria(categoria, 52.dp)
                textoHora(Modifier)
            }
            textos(Modifier)
        }
    } else {
        Row(marco, Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
            IconoCategoria(categoria, 52.dp)
            textos(Modifier.weight(1f))
            textoHora(Modifier.align(Alignment.Top).padding(top = 4.dp))
        }
    }
}

@Composable
private fun Pie() {
    Text(
        stringResource(R.string.historial_pie),
        Modifier.fillMaxWidth().padding(16.dp),
        color = Tema.colores.secundario,
        textAlign = TextAlign.Center,
        style = Letra.cuerpo,
    )
}
