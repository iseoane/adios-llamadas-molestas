// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoSaliente
import io.github.iseoane.adiosllamadas.historial.Actuacion
import io.github.iseoane.adiosllamadas.historial.Calendario
import io.github.iseoane.adiosllamadas.historial.Pregunta
import io.github.iseoane.adiosllamadas.historial.Timbre
import io.github.iseoane.adiosllamadas.historial.actuacion
import io.github.iseoane.adiosllamadas.historial.desenlace
import io.github.iseoane.adiosllamadas.historial.motivosDelAviso
import io.github.iseoane.adiosllamadas.historial.numeroSilenciable
import io.github.iseoane.adiosllamadas.historial.timbre
import io.github.iseoane.adiosllamadas.ui.componentes.BotonContorno
import io.github.iseoane.adiosllamadas.ui.componentes.BotonVolver
import io.github.iseoane.adiosllamadas.ui.componentes.TextoDeFallo
import io.github.iseoane.adiosllamadas.ui.componentes.conPausa
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/** Lo que se puede hacer desde el detalle. */
class AccionesDetalle(
    val volver: () -> Unit,
    /** Recibe el número y si hay que silenciarlo. */
    val cambiarSilencio: (String, Boolean) -> Unit,
    val responder: (Respuesta) -> Unit,
    val noEraPublicidad: () -> Unit,
    /** Recibe lo que pasó al devolver la llamada; nulo para quitarlo. */
    val anotarDevolucion: (ResultadoSaliente?) -> Unit,
)

/** Lo último que se pidió y no se pudo guardar: el silencio, lo que dijo de la llamada o la devolución. */
data class FallosDetalle(
    val silencio: Boolean = false,
    val respuesta: FalloRespuesta? = null,
    val devolucion: Boolean = false,
)

/** El detalle de una llamada. Con [estado] nulo, porque aún se está leyendo, solo sale «Volver». */
@Composable
fun PantallaDetalle(
    estado: EstadoDetalle?,
    fallos: FallosDetalle,
    acciones: AccionesDetalle,
) {
    // Con «Cambiar respuesta» vuelven las opciones; la anterior sigue guardada hasta elegir otra.
    var cambiando by rememberSaveable { mutableStateOf(false) }
    // «¿Qué pasó?» abierto, para responder o para cambiar lo respondido.
    var contandoDevolucion by rememberSaveable { mutableStateOf(false) }
    val cargado = estado as? EstadoDetalle.Cargado
    // Al responder o al pedir cambiar la respuesta, los botones de debajo se mueven.
    val devuelta = cargado?.detalle?.llamada?.datos?.resultadoSaliente
    val atender =
        conPausa(listOf(cargado?.pregunta, cargado?.silenciado, cambiando, devuelta, contandoDevolucion))
    Surface(Modifier.fillMaxSize(), color = Tema.colores.fondo, contentColor = Tema.colores.tinta) {
        LazyColumn(Modifier.safeDrawingPadding(), contentPadding = PaddingValues(20.dp)) {
            item(key = "volver") { BotonVolver(acciones.volver) }
            if (estado == EstadoDetalle.NoSePuedeLeer) item(key = "fallo") { AvisoFalloLectura() }
            if (estado !is EstadoDetalle.Cargado) return@LazyColumn
            val datos = estado.detalle.llamada.datos
            val pregunta = estado.pregunta
            item(key = "cabecera") { Cabecera(datos.categoria) }
            if (pregunta is Pregunta.QuienEra) item(key = "llamada") { QuienLlamo(estado.calendario, datos) }
            item(key = "actuacion") { TextoActuacion(datos.actuacion) }
            datos.nivel.aspecto?.let { item(key = "sospecha") { PorQueEsSospechosa(it, datos.motivosDelAviso) } }
            preguntaODatos(
                estado,
                VistaRespuesta(datos, estado.silenciado, cambiando, fallos.respuesta),
                AccionesRespuesta(
                    cambiar = { atender { cambiando = true } },
                    responder = {
                        atender {
                            cambiando = false
                            acciones.responder(it)
                        }
                    },
                ),
            )
            if (estado.admiteDevolucion) {
                item(key = "devolucion") {
                    Devolucion(
                        VistaDevolucion(datos.resultadoSaliente, contandoDevolucion, fallos.devolucion),
                        accionesDevolucion(atender, { contandoDevolucion = it }, acciones.anotarDevolucion),
                    )
                }
            }
            datos.numeroSilenciable?.let { numero ->
                item(key = "silencio") {
                    Silencio(estado.silenciado, fallos.silencio) { atender { acciones.cambiarSilencio(numero, it) } }
                }
            }
            if (pregunta is Pregunta.QuienEra) {
                if (datos.timbre != Timbre.NoSono) item(key = "timbre") { CuantoSono(datos) }
            }
            otrasLlamadas(estado.calendario, estado.detalle.otras)
            if (pregunta is Pregunta.Publicidad) {
                item(key = "no-era-publicidad") {
                    NoEraPublicidad(pregunta.avisado, estado.modo400, fallos.respuesta, acciones.noEraPublicidad)
                }
            }
        }
    }
}

/** «¿Quién era?» o, en las llamadas que no la llevan, los datos. */
private fun LazyListScope.preguntaODatos(
    estado: EstadoDetalle.Cargado,
    vista: VistaRespuesta,
    acciones: AccionesRespuesta,
) {
    val pregunta = estado.pregunta
    if (pregunta is Pregunta.QuienEra) {
        item(key = "pregunta") { QuienEra(estado.calendario, pregunta, vista, acciones) }
    } else {
        item(key = "datos") { Datos(estado.calendario, vista.datos) }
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
            Actuacion.SILENCIO_MARCADO_PUBLICIDAD -> R.string.detalle_silencio_marcado_publicidad
            Actuacion.SILENCIO_MARCADO_ESTAFA -> R.string.detalle_silencio_marcado_estafa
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
