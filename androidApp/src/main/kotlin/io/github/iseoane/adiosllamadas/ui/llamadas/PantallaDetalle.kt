// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.historial.Actuacion
import io.github.iseoane.adiosllamadas.historial.Calendario
import io.github.iseoane.adiosllamadas.historial.Timbre
import io.github.iseoane.adiosllamadas.historial.actuacion
import io.github.iseoane.adiosllamadas.historial.desenlace
import io.github.iseoane.adiosllamadas.historial.numeroSilenciable
import io.github.iseoane.adiosllamadas.historial.timbre
import io.github.iseoane.adiosllamadas.ui.componentes.BotonContorno
import io.github.iseoane.adiosllamadas.ui.componentes.BotonVolver
import io.github.iseoane.adiosllamadas.ui.componentes.TextoDeFallo
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

private val ESQUINA = 20.dp

/**
 * El detalle de una llamada. Con [estado] nulo, porque aún se está leyendo, solo sale «Volver».
 * [alCambiarSilencio] recibe el número y si hay que silenciarlo; [sinGuardar] dice que el último cambio
 * no se pudo guardar.
 */
@Composable
fun PantallaDetalle(
    estado: EstadoDetalle?,
    sinGuardar: Boolean,
    alVolver: () -> Unit,
    alCambiarSilencio: (String, Boolean) -> Unit,
) {
    Surface(Modifier.fillMaxSize(), color = Tema.colores.fondo, contentColor = Tema.colores.tinta) {
        LazyColumn(Modifier.safeDrawingPadding(), contentPadding = PaddingValues(20.dp)) {
            item(key = "volver") { BotonVolver(alVolver) }
            if (estado == EstadoDetalle.NoSePuedeLeer) item(key = "fallo") { AvisoFalloLectura() }
            if (estado !is EstadoDetalle.Cargado) return@LazyColumn
            val (calendario, detalle, silenciado) = estado
            val datos = detalle.llamada.datos
            item(key = "cabecera") { Cabecera(datos.categoria) }
            item(key = "actuacion") { TextoActuacion(datos.actuacion) }
            item(key = "datos") { Datos(calendario, datos) }
            datos.numeroSilenciable?.let { numero ->
                item(key = "silencio") { Silencio(silenciado, sinGuardar) { alCambiarSilencio(numero, it) } }
            }
            otrasLlamadas(calendario, detalle.otras)
        }
    }
}

@Composable
private fun Cabecera(categoria: Categoria) {
    val titulo: @Composable () -> Unit = {
        Text(
            stringResource(textoDeCategoria(categoria)),
            Modifier.semantics { heading() },
            style = Letra.tituloHistorial,
        )
    }
    val margen = Modifier.padding(start = 4.dp, top = 12.dp, end = 4.dp)
    if (letraMuyGrande()) {
        Column(margen, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            IconoCategoria(categoria, 60.dp)
            titulo()
        }
    } else {
        Row(margen, Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
            IconoCategoria(categoria, 60.dp)
            titulo()
        }
    }
}

@Composable
private fun TextoActuacion(actuacion: Actuacion) {
    val texto =
        when (actuacion) {
            Actuacion.SILENCIO -> R.string.detalle_silencio
            Actuacion.SILENCIO_POR_TI -> R.string.detalle_silencio_por_ti
            Actuacion.COLGO -> R.string.detalle_colgo
            Actuacion.AVISO -> R.string.detalle_aviso
            Actuacion.NO_PUDO_FRENAR -> R.string.detalle_no_pudo_frenar
            Actuacion.DEJO_SONAR -> R.string.detalle_dejo_sonar
        }
    Text(
        AnnotatedString.fromHtml(stringResource(texto)),
        Modifier.padding(horizontal = 4.dp, vertical = 12.dp),
        color = Tema.colores.texto,
        style = Letra.entrada,
    )
}

/** «Silenciar este número», o que ya está silenciado, con la forma de deshacerlo. */
@Composable
private fun Silencio(
    silenciado: Boolean,
    sinGuardar: Boolean,
    alCambiar: (Boolean) -> Unit,
) {
    Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Sigue en la pantalla al cambiar lo de dentro, y por eso TalkBack lee lo nuevo.
        Box(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
            if (silenciado) {
                Silenciado(alDejar = { alCambiar(false) })
            } else {
                BotonContorno(
                    stringResource(R.string.silenciar_numero),
                    R.drawable.ic_silenciar,
                    { alCambiar(true) },
                )
            }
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

private data class Apartado(
    val rotulo: Int,
    val valor: String,
    val estilo: TextStyle,
)

@Composable
private fun Datos(
    calendario: Calendario,
    datos: DatosEvento,
) {
    val apartados =
        buildList {
            val numero = numeroEnPantalla(datos.numeroNacional, datos.numeroOriginal)
            add(Apartado(R.string.detalle_numero, numero, Letra.numeroDetalle))
            add(Apartado(R.string.detalle_cuando, cuandoCompleto(calendario, datos.instanteMs), Letra.dato))
            textoDeTimbre(datos.timbre)?.let { add(Apartado(R.string.detalle_cuanto_sono, it, Letra.dato)) }
            if (datos.categoria == Categoria.COMERCIAL) {
                val porQue = stringResource(R.string.detalle_por_que_400)
                add(Apartado(R.string.detalle_por_que, porQue, Letra.entrada))
            }
        }
    Bloque {
        apartados.forEachIndexed { posicion, apartado ->
            if (posicion > 0) HorizontalDivider(color = Tema.colores.separador)
            // TalkBack lee el rótulo y el valor de una vez.
            Column(
                Modifier.fillMaxWidth().padding(vertical = 14.dp).semantics(mergeDescendants = true) {},
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(stringResource(apartado.rotulo), color = Tema.colores.secundario, style = Letra.cuerpo)
                Text(apartado.valor, style = apartado.estilo)
            }
        }
    }
}

@Composable
private fun textoDeTimbre(timbre: Timbre): String? = when (timbre) {
    Timbre.NoSono -> null

    Timbre.SinMedir -> stringResource(R.string.no_disponible)

    is Timbre.Medido -> {
        val segundos = timbre.segundos.toInt()
        pluralStringResource(R.plurals.detalle_segundos, segundos, segundos)
    }
}

private fun LazyListScope.otrasLlamadas(
    calendario: Calendario,
    otras: List<EventoLlamada>,
) {
    item(key = "titulo-otras") {
        val titulo =
            if (otras.isEmpty()) {
                stringResource(R.string.detalle_sin_otras)
            } else {
                pluralStringResource(R.plurals.detalle_veces, otras.size + 1, otras.size + 1)
            }
        Text(
            titulo,
            Modifier.padding(start = 4.dp, top = 20.dp, end = 4.dp, bottom = 12.dp).semantics { heading() },
            style = Letra.tituloTarjeta,
        )
    }
    // Las filas forman una sola tarjeta, redondeada en la primera y en la última.
    itemsIndexed(otras, key = { _, llamada -> llamada.id }) { posicion, llamada ->
        val arriba = if (posicion == 0) ESQUINA else 0.dp
        val abajo = if (posicion == otras.lastIndex) ESQUINA else 0.dp
        Bloque(RoundedCornerShape(arriba, arriba, abajo, abajo)) {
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

@Composable
private fun Bloque(
    forma: RoundedCornerShape = RoundedCornerShape(ESQUINA),
    contenido: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().background(Tema.colores.superficie, forma).padding(horizontal = 20.dp),
        content = contenido,
    )
}
