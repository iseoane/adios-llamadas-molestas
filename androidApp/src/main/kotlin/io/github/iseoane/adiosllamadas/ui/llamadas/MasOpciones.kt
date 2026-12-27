// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.historial.Actuacion
import io.github.iseoane.adiosllamadas.historial.Calendario
import io.github.iseoane.adiosllamadas.historial.actuacion
import io.github.iseoane.adiosllamadas.historial.desenlace
import io.github.iseoane.adiosllamadas.ui.componentes.BotonContorno
import io.github.iseoane.adiosllamadas.ui.componentes.TextoDeFallo
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/** Lo que casi nunca hace falta: silenciar, devolver la llamada, cuánto sonó y las otras llamadas. */
@Composable
internal fun MasOpciones(
    estado: EstadoDetalle.Cargado,
    acciones: @Composable () -> Unit,
) {
    val datos = estado.detalle.llamada.datos
    acciones()
    CuantoSono(datos)
    if (datos.actuacion == Actuacion.DEJO_SONAR) {
        Column(Modifier.padding(horizontal = 4.dp)) { TextoActuacion(datos.actuacion) }
    }
    OtrasLlamadas(estado.calendario, estado.detalle.otras)
}

/** «Silenciar este número», o que ya está silenciado, con la forma de deshacerlo. */
@Composable
internal fun Silencio(
    silenciado: Boolean,
    sinGuardar: Boolean,
    alCambiar: (Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (silenciado) {
            Silenciado(alDejar = { alCambiar(false) })
        } else {
            BotonContorno(
                stringResource(R.string.silenciar_numero),
                R.drawable.ic_silenciar,
                { alCambiar(true) },
            )
        }
        if (sinGuardar) TextoDeFallo(stringResource(R.string.fallo_al_guardar))
    }
}

@Composable
private fun Silenciado(alDejar: () -> Unit) {
    // Con la letra grande el botón pasa debajo.
    FlowRow(
        Modifier
            .fillMaxWidth()
            .background(Tema.colores.superficie, RoundedCornerShape(ESQUINA))
            .padding(start = 18.dp, top = 8.dp, end = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            stringResource(R.string.silenciado),
            Modifier.align(Alignment.CenterVertically).padding(end = 12.dp),
            style = Letra.entrada.copy(fontWeight = FontWeight.Bold),
        )
        BotonContorno(stringResource(R.string.dejar_de_silenciar), icono = null, alDejar)
    }
}

@Composable
private fun OtrasLlamadas(
    calendario: Calendario,
    otras: List<EventoLlamada>,
) {
    val titulo =
        if (otras.isEmpty()) {
            stringResource(R.string.detalle_sin_otras)
        } else {
            pluralStringResource(R.plurals.detalle_veces, otras.size + 1, otras.size + 1)
        }
    Text(titulo, Modifier.padding(horizontal = 4.dp).semantics { heading() }, style = Letra.tituloTarjeta)
    if (otras.isEmpty()) return
    Bloque {
        otras.forEachIndexed { posicion, llamada ->
            if (posicion > 0) HorizontalDivider(color = Tema.colores.separador)
            // Si las dos partes no caben en una línea, el resultado baja.
            FlowRow(
                Modifier.fillMaxWidth().padding(vertical = 14.dp).semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    cuandoBreve(calendario, llamada.datos.instanteMs),
                    Modifier.padding(end = 12.dp),
                    style = Letra.entrada,
                )
                Text(
                    stringResource(textoDeDesenlace(llamada.datos.desenlace)),
                    color = Tema.colores.secundario,
                    style = Letra.entrada,
                )
            }
        }
    }
}
