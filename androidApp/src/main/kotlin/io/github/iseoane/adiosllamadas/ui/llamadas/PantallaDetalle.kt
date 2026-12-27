// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoSaliente
import io.github.iseoane.adiosllamadas.historial.Actuacion
import io.github.iseoane.adiosllamadas.historial.Calendario
import io.github.iseoane.adiosllamadas.historial.Conversacion
import io.github.iseoane.adiosllamadas.historial.Pregunta
import io.github.iseoane.adiosllamadas.historial.actuacion
import io.github.iseoane.adiosllamadas.historial.conversacion
import io.github.iseoane.adiosllamadas.historial.frena
import io.github.iseoane.adiosllamadas.historial.motivosDelAviso
import io.github.iseoane.adiosllamadas.historial.numeroSilenciable
import io.github.iseoane.adiosllamadas.ui.componentes.BotonVolver
import io.github.iseoane.adiosllamadas.ui.componentes.CabeceraDesplegable
import io.github.iseoane.adiosllamadas.ui.componentes.aLaVista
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
    Surface(Modifier.fillMaxSize(), color = Tema.colores.fondo, contentColor = Tema.colores.tinta) {
        Column(
            Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BotonVolver(acciones.volver)
            when (estado) {
                EstadoDetalle.NoSePuedeLeer -> AvisoFalloLectura()
                is EstadoDetalle.Cargado -> Llamada(estado, fallos, acciones)
                EstadoDetalle.NoExiste, null -> Unit
            }
        }
    }
}

/** Lo primero, el número, cuándo llamó y la pregunta; lo demás, plegado. */
@Composable
private fun Llamada(
    estado: EstadoDetalle.Cargado,
    fallos: FallosDetalle,
    acciones: AccionesDetalle,
) {
    val datos = estado.detalle.llamada.datos
    // Con «Cambiar respuesta» vuelven las opciones; la anterior sigue guardada hasta elegir otra.
    val cambiando = rememberSaveable { mutableStateOf(false) }
    // «¿Qué pasó?» abierto, para responder o para cambiar lo respondido.
    val contandoDevolucion = rememberSaveable { mutableStateOf(false) }
    var porQueAbierto by rememberSaveable { mutableStateOf(false) }
    var masAbierto by rememberSaveable { mutableStateOf(false) }
    // Silenciado, o lo ha estado mientras se mira: entonces se ve sin abrir «Más opciones», y al dejar de
    // silenciarlo «Silenciar este número» queda en el mismo sitio.
    var estuvoSilenciado by rememberSaveable { mutableStateOf(estado.silenciado) }
    if (estado.silenciado) estuvoSilenciado = true
    // Recién pedido desde «Más opciones»: lo que lo confirma sale más arriba, quizá fuera de la vista.
    var silencioPedido by remember { mutableStateOf(false) }
    LaunchedEffect(fallos.silencio) { if (fallos.silencio) silencioPedido = false }
    // Al responder o al pedir cambiar la respuesta, los botones de debajo se mueven.
    val atender =
        conPausa(
            listOf(
                estado.pregunta,
                estado.silenciado,
                cambiando.value,
                datos.resultadoSaliente,
                contandoDevolucion.value,
            ),
        )

    Cabecera(estado.calendario, datos, estado.pregunta)
    val pregunta = estado.pregunta
    if (pregunta is Pregunta.QuienEra) {
        PreguntaQuienEra(estado, fallos.respuesta, cambiando, atender, acciones.responder)
    }
    PorQue(datos, porQueAbierto) { porQueAbierto = it }
    if (pregunta is Pregunta.Publicidad) {
        AvisoNoEraPublicidad(estado, pregunta, fallos.respuesta, acciones.noEraPublicidad)
    }
    val silencio: @Composable () -> Unit = {
        datos.numeroSilenciable?.let { numero ->
            Silencio(estado.silenciado, fallos.silencio) {
                atender {
                    silencioPedido = it
                    acciones.cambiarSilencio(numero, it)
                }
            }
        }
    }
    // Juntos, para que sin nada que decir del silencio no quede un hueco doble.
    Column {
        SilencioSinPlegar(
            seVe = estuvoSilenciado,
            pendiente = silencioPedido && estado.silenciado,
            alMostrar = { silencioPedido = false },
            silencio,
        )
        CabeceraDesplegable(stringResource(R.string.mas_opciones), masAbierto, { masAbierto = it })
    }
    if (masAbierto) {
        MasOpciones(estado) {
            if (!estuvoSilenciado) silencio()
            if (estado.admiteDevolucion) {
                DevolucionDeLaLlamada(estado, fallos.devolucion, contandoDevolucion, atender, acciones.anotarDevolucion)
            }
        }
    }
}

/** Por qué es sospechosa o publicidad, si lo es. */
@Composable
private fun PorQue(
    datos: DatosEvento,
    abierto: Boolean,
    alCambiar: (Boolean) -> Unit,
) {
    datos.nivel.aspecto?.let { PorQueEsSospechosa(it, datos.motivosDelAviso, abierto, alCambiar) }
    if (datos.categoria == Categoria.COMERCIAL) PorQueEsPublicidad(abierto, alCambiar)
}

/** El [silencio] de un número silenciado, fuera de «Más opciones». [pendiente]: recién pedido y sin enseñar. */
@Composable
private fun SilencioSinPlegar(
    seVe: Boolean,
    pendiente: Boolean,
    alMostrar: () -> Unit,
    silencio: @Composable () -> Unit,
) {
    // Sigue en la pantalla aunque no tenga nada dentro, y por eso TalkBack lee lo que aparece.
    Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        if (seVe) {
            Box(Modifier.aLaVista(pendiente, alMostrar)) { silencio() }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun PreguntaQuienEra(
    estado: EstadoDetalle.Cargado,
    fallo: FalloRespuesta?,
    cambiando: MutableState<Boolean>,
    atender: (() -> Unit) -> Unit,
    responder: (Respuesta) -> Unit,
) {
    val datos = estado.detalle.llamada.datos
    val pregunta = estado.pregunta as? Pregunta.QuienEra ?: return
    // Lo recién pulsado. No se guarda: al recrear la pantalla no hay nada que enseñar.
    var respondido by remember { mutableStateOf<Respuesta?>(null) }
    QuienEra(
        estado.calendario,
        pregunta,
        datos.conversacion,
        VistaRespuesta(datos, estado.silenciado, cambiando.value, fallo, respondido),
        AccionesRespuesta(
            cambiar = { atender { cambiando.value = true } },
            responder = {
                atender {
                    cambiando.value = false
                    respondido = it
                    responder(it)
                }
            },
            mostrada = { respondido = null },
        ),
    )
}

@Composable
private fun AvisoNoEraPublicidad(
    estado: EstadoDetalle.Cargado,
    pregunta: Pregunta.Publicidad,
    fallo: FalloRespuesta?,
    noEraPublicidad: () -> Unit,
) {
    var avisado by remember { mutableStateOf(false) }
    val confirmacion = ConfirmacionPendiente(avisado && pregunta.avisado) { avisado = false }
    NoEraPublicidad(pregunta.avisado, estado.modo400, fallo, confirmacion) {
        avisado = true
        noEraPublicidad()
    }
}

@Composable
private fun DevolucionDeLaLlamada(
    estado: EstadoDetalle.Cargado,
    sinGuardar: Boolean,
    contando: MutableState<Boolean>,
    atender: (() -> Unit) -> Unit,
    anotar: (ResultadoSaliente?) -> Unit,
) {
    var anotado by remember { mutableStateOf<ResultadoSaliente?>(null) }
    Devolucion(
        VistaDevolucion(estado, contando.value, sinGuardar, anotado),
        accionesDevolucion(
            atender,
            { contando.value = it },
            {
                anotado = it
                anotar(it)
            },
            { anotado = null },
        ),
    )
}

/** El número, cuándo llamó, cuánto se habló y, si hizo algo más que dejarla sonar, qué hizo la app. */
@Composable
private fun Cabecera(
    calendario: Calendario,
    datos: DatosEvento,
    pregunta: Pregunta,
) {
    Column(Modifier.padding(horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (datos.categoria == Categoria.COMERCIAL || datos.categoria == Categoria.ESTAFA) {
            val colores = Tema.colores
            Etiqueta(
                stringResource(textoDeCategoria(datos.categoria)),
                if (datos.categoria == Categoria.COMERCIAL) R.drawable.ic_publicidad else R.drawable.ic_sospechosa,
                fondo = colores.publicidadFondo,
                tinta = colores.publicidadTinta,
            )
        }
        Text(numeroDeFila(datos), Modifier.semantics { heading() }, style = Letra.tituloHistorial)
        val cuando =
            stringResource(R.string.detalle_cuando_llamo, cuandoEnFrase(calendario, datos.instanteMs))
                .replaceFirstChar { it.titlecase(CASTELLANO) }
        // Una silenciada se puede coger. Si no se cogió, sobra decirlo: el móvil no sonó.
        val conversacion =
            datos.conversacion.takeIf {
                pregunta is Pregunta.QuienEra && (it is Conversacion.Hablada || !datos.modoAplicado.frena)
            }
        val hablado = conversacion?.let { textoDeConversacion(it) }
        Text(
            listOfNotNull(cuando, hablado).joinToString(" "),
            color = Tema.colores.texto,
            style = Letra.entrada,
        )
        if (datos.actuacion != Actuacion.DEJO_SONAR) TextoActuacion(datos.actuacion)
    }
}

@Composable
internal fun TextoActuacion(actuacion: Actuacion) {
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
        color = Tema.colores.texto,
        style = Letra.entrada,
    )
}

@Composable
private fun PorQueEsPublicidad(
    abierto: Boolean,
    alCambiar: (Boolean) -> Unit,
) {
    CabeceraDesplegable(stringResource(R.string.detalle_por_que), abierto, alCambiar)
    if (abierto) {
        Bloque {
            Text(
                stringResource(R.string.detalle_por_que_400),
                Modifier.padding(vertical = 14.dp),
                style = Letra.entrada,
            )
        }
    }
}
