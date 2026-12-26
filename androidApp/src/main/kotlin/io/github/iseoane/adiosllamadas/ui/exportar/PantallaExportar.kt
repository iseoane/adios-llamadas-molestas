// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.exportar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.exportacion.FormatoExportacion
import io.github.iseoane.adiosllamadas.exportacion.PeriodoExportacion
import io.github.iseoane.adiosllamadas.exportacion.nombreDe
import io.github.iseoane.adiosllamadas.ui.componentes.BotonPrincipal
import io.github.iseoane.adiosllamadas.ui.componentes.Opcion
import io.github.iseoane.adiosllamadas.ui.componentes.PantallaConVolver
import io.github.iseoane.adiosllamadas.ui.componentes.TextoDeFallo
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

@Composable
fun PantallaExportar(
    periodo: PeriodoExportacion,
    formato: FormatoExportacion,
    fase: Fase,
    acciones: AccionesExportar,
) {
    PantallaConVolver(stringResource(R.string.exportar_titulo), acciones.volver) {
        Grupo(stringResource(R.string.exportar_periodo)) {
            PeriodoExportacion.entries.forEach {
                Opcion(stringResource(nombreDe(it)), it == periodo, alElegir = { acciones.elegirPeriodo(it) })
            }
        }
        Grupo(stringResource(R.string.exportar_formato)) {
            FormatoExportacion.entries.forEach {
                Opcion(stringResource(usoDe(it)), it == formato, alElegir = { acciones.elegirFormato(it) })
            }
        }
        // Lo que sale y lo que pasa al compartirlo, antes del botón.
        Parrafo(stringResource(R.string.exportar_contenido))
        Parrafo(stringResource(R.string.exportar_aviso))
        Compartir(fase, acciones.compartir)
    }
}

// Cómo va, encima del botón, y los dos a la vista: con la letra grande el aviso saldría cortado.
@Composable
private fun Compartir(
    fase: Fase,
    alCompartir: () -> Unit,
) {
    val vista = remember { BringIntoViewRequester() }
    Column(Modifier.bringIntoViewRequester(vista), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Resultado(fase)
        val preparando = fase == Fase.Preparando
        BotonPrincipal(
            stringResource(if (preparando) R.string.exportar_preparando else R.string.exportar_compartir),
            alCompartir,
            // TalkBack lee que se está preparando sin tener que volver al botón.
            Modifier.semantics { if (preparando) liveRegion = LiveRegionMode.Polite },
            activado = !preparando,
        )
    }
    LaunchedEffect(fase) {
        if (fase == Fase.SinLlamadas || fase == Fase.Fallida) vista.bringIntoView()
    }
}

@Composable
private fun Grupo(
    titulo: String,
    opciones: @Composable () -> Unit,
) {
    Text(titulo, Modifier.padding(horizontal = 4.dp).semantics { heading() }, style = Letra.tituloTarjeta)
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) { opciones() }
}

@Composable
private fun Parrafo(texto: String) {
    Text(texto, Modifier.padding(horizontal = 4.dp), color = Tema.colores.texto, style = Letra.cuerpo)
}

@Composable
private fun Resultado(fase: Fase) {
    val texto =
        when (fase) {
            Fase.SinLlamadas -> R.string.exportar_sin_llamadas
            Fase.Fallida -> return TextoDeFallo(stringResource(R.string.exportar_fallo))
            Fase.Elegir, Fase.Preparando, is Fase.PorCompartir -> return
        }
    Text(stringResource(texto), Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = Letra.dato)
}

private fun usoDe(formato: FormatoExportacion) = when (formato) {
    FormatoExportacion.PDF -> R.string.exportar_pdf
    FormatoExportacion.CSV -> R.string.exportar_csv
}
