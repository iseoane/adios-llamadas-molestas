// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.bienvenida

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.ui.componentes.BotonContorno
import io.github.iseoane.adiosllamadas.ui.componentes.BotonPrincipal
import io.github.iseoane.adiosllamadas.ui.componentes.EstilosBoton
import io.github.iseoane.adiosllamadas.ui.componentes.TextoBloqueos
import io.github.iseoane.adiosllamadas.ui.componentes.conPausa
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/** Un paso cada vez: los permisos que faltan y, al final, los bloqueos ajenos a la app. */
@Composable
fun PantallaBienvenida(
    estado: EstadoBienvenida,
    alPulsar: (Paso) -> Unit,
    alContinuar: () -> Unit,
) {
    // Desde dónde se busca el paso: avanza con «Ahora no» y retrocede con «Atrás».
    var posicion by rememberSaveable { mutableIntStateOf(0) }
    val indice = estado.pasoEnPantalla(posicion)
    val anterior = estado.pasoAnterior(indice)
    BackHandler(enabled = anterior != null) { posicion = checkNotNull(anterior) }
    val atender = conPausa(indice)
    Surface(Modifier.fillMaxSize(), color = Tema.colores.fondo, contentColor = Tema.colores.tinta) {
        // Cada paso empieza arriba.
        key(indice) {
            val paso = Paso.entries.getOrNull(indice)
            if (paso == null) {
                Pagina(indice, botones = {
                    BotonPrincipal(
                        stringResource(R.string.empezar),
                        { atender(alContinuar) },
                        estilo = EstilosBoton.final,
                    )
                }) { Bloqueos() }
            } else {
                Pagina(indice, botones = {
                    BotonesPaso(
                        paso,
                        estado[paso],
                        alConceder = { atender { alPulsar(paso) } },
                        alDejarlo = { atender { posicion = indice + 1 } },
                    )
                }) { Permiso(paso, estado[paso]) }
            }
        }
    }
}

/** El progreso arriba, el [contenido] en medio y los [botones] abajo; se desplaza si no cabe. */
@Composable
private fun Pagina(
    indice: Int,
    botones: @Composable () -> Unit,
    contenido: @Composable () -> Unit,
) {
    BoxWithConstraints(Modifier.safeDrawingPadding()) {
        Column(
            modifier =
            Modifier
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
                .heightIn(min = maxHeight)
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Progreso(indice)
            Column(
                Modifier.fillMaxWidth().padding(vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) { contenido() }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { botones() }
        }
    }
}

// Los pasos que faltan van además más finos, para no depender solo del color.
@Composable
private fun Progreso(indice: Int) {
    val total = PASO_FINAL + 1
    val descripcion = stringResource(R.string.bienvenida_progreso, indice + 1, total)
    Row(
        Modifier.fillMaxWidth().height(8.dp).clearAndSetSemantics { contentDescription = descripcion },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(total) {
            val alcanzado = it <= indice
            Box(
                Modifier
                    .weight(1f)
                    .height(if (alcanzado) 8.dp else 4.dp)
                    .background(if (alcanzado) Tema.colores.bien else Tema.colores.neutro, CircleShape),
            )
        }
    }
}

@Composable
private fun Permiso(
    paso: Paso,
    estado: EstadoPaso,
) {
    val textos = textos(paso)
    Box(
        Modifier.size(96.dp).background(Tema.colores.bienFondo, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(textos.dibujo),
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = Tema.colores.bienTinta,
        )
    }
    Titulo(stringResource(textos.encabezado), TextAlign.Center)
    Text(
        stringResource(textos.frase),
        color = Tema.colores.texto,
        textAlign = TextAlign.Center,
        style = Letra.entrada,
    )
    val aviso =
        when (estado) {
            EstadoPaso.EN_AJUSTES -> R.string.bienvenida_en_ajustes
            EstadoPaso.NO_DISPONIBLE -> R.string.bienvenida_sin_filtrado
            EstadoPaso.PENDIENTE, EstadoPaso.HECHO -> null
        }
    if (aviso != null) Text(stringResource(aviso), textAlign = TextAlign.Center, style = Letra.cuerpo)
}

/** El botón del permiso y, salvo en el paso obligatorio, «Ahora no». */
@Composable
private fun BotonesPaso(
    paso: Paso,
    estado: EstadoPaso,
    alConceder: () -> Unit,
    alDejarlo: () -> Unit,
) {
    when (estado) {
        EstadoPaso.PENDIENTE -> BotonPrincipal(stringResource(textos(paso).accion), alConceder)
        EstadoPaso.EN_AJUSTES -> BotonPrincipal(stringResource(R.string.abrir_ajustes), alConceder)
        EstadoPaso.HECHO, EstadoPaso.NO_DISPONIBLE -> Unit
    }
    if (paso != Paso.FILTRAR) {
        BotonContorno(stringResource(R.string.ahora_no), icono = null, alDejarlo, Modifier.fillMaxWidth())
    }
}

@Composable
private fun Bloqueos() {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Titulo(stringResource(R.string.bienvenida_bloqueos_titulo), TextAlign.Start)
        TextoBloqueos()
    }
}

/** El título del paso, que recibe el foco al llegar para que TalkBack empiece por él. */
@Composable
private fun Titulo(
    texto: String,
    alineacion: TextAlign,
) {
    val foco = remember { FocusRequester() }
    // Al girar o recrear la pantalla no se repite: movería lo que se está leyendo.
    var enfocado by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!enfocado) foco.requestFocus()
        enfocado = true
    }
    Text(
        texto,
        Modifier.semantics { heading() }.focusRequester(foco).focusable(),
        textAlign = alineacion,
        style = Letra.tituloPantalla,
    )
}

internal class TextosPaso(
    /** El nombre del permiso y su botón, como salen en Ajustes. */
    @get:StringRes val titulo: Int,
    @get:StringRes val boton: Int,
    /** Lo que dice su paso de la bienvenida. */
    @get:StringRes val encabezado: Int,
    @get:StringRes val frase: Int,
    @get:StringRes val accion: Int,
    @get:DrawableRes val dibujo: Int,
)

internal fun textos(paso: Paso) = when (paso) {
    Paso.FILTRAR ->
        TextosPaso(
            R.string.paso_filtrar_titulo,
            R.string.activar,
            R.string.bienvenida_filtrar_titulo,
            R.string.bienvenida_filtrar_frase,
            R.string.activar,
            R.drawable.ic_proteccion,
        )

    Paso.CONTACTOS ->
        TextosPaso(
            R.string.paso_contactos_titulo,
            R.string.permitir,
            R.string.bienvenida_contactos_titulo,
            R.string.bienvenida_contactos_frase,
            R.string.bienvenida_contactos_boton,
            R.drawable.ic_persona,
        )

    Paso.AVISOS ->
        TextosPaso(
            R.string.paso_avisos_titulo,
            R.string.permitir,
            R.string.bienvenida_avisos_titulo,
            R.string.bienvenida_avisos_frase,
            R.string.bienvenida_avisos_boton,
            R.drawable.ic_publicidad,
        )

    Paso.LLAMADAS ->
        TextosPaso(
            R.string.paso_llamadas_titulo,
            R.string.permitir,
            R.string.bienvenida_llamadas_titulo,
            R.string.bienvenida_llamadas_frase,
            R.string.bienvenida_llamadas_boton,
            R.drawable.ic_telefono,
        )
}
