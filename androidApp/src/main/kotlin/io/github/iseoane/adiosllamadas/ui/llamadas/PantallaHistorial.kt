// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.historial.Calendario
import io.github.iseoane.adiosllamadas.historial.Historial
import io.github.iseoane.adiosllamadas.historial.desenlace
import io.github.iseoane.adiosllamadas.ui.bienvenida.EstadoBienvenida
import io.github.iseoane.adiosllamadas.ui.componentes.BotonContorno
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/** La pantalla «Mis llamadas». Con [historial] nulo, porque aún se está leyendo, solo sale el título. */
@Composable
fun PantallaHistorial(
    historial: Lectura<Historial>?,
    permisos: EstadoBienvenida,
    alAbrir: (Long) -> Unit,
    alLlegarAlFinal: () -> Unit,
    alAjustes: () -> Unit,
    oferta: OfertaDeAvisar? = null,
) {
    Surface(Modifier.fillMaxSize(), color = Tema.colores.fondo, contentColor = Tema.colores.tinta) {
        Column(Modifier.safeDrawingPadding()) {
            Cabecera(alAjustes)
            // La lista se crea ya con datos: vacía, perdería la posición guardada.
            when (historial) {
                is Lectura.Hecha -> Lista(historial.valor, permisos, alAbrir, alLlegarAlFinal, alAjustes, oferta)

                Lectura.Fallida -> {
                    Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 12.dp)) {
                        // Sin leer las llamadas no se dice que la app protege; lo que falta, sí.
                        if (!permisos.completa) TarjetaEstado(permisos, resumen = null, alAjustes)
                        AvisoFalloLectura(Modifier.padding(horizontal = 8.dp))
                    }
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
        modifier = Modifier.fillMaxWidth().padding(start = 24.dp, top = 16.dp, end = 12.dp, bottom = 8.dp),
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
    permisos: EstadoBienvenida,
    alAbrir: (Long) -> Unit,
    alLlegarAlFinal: () -> Unit,
    alAjustes: () -> Unit,
    oferta: OfertaDeAvisar?,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, top = 4.dp, end = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "estado") { TarjetaEstado(permisos, historial.resumen, alAjustes) }
        oferta?.let { item(key = "avisar") { TarjetaAvisar(it) } }
        historial.pendiente?.let { llamada ->
            item(key = "pendiente") { AccesoPregunta(llamada, alPulsar = { alAbrir(llamada.id) }) }
        }
        if (historial.dias.isEmpty()) {
            item(key = "vacio") { Vacio() }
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
        }
    }
}

@Composable
private fun Vacio() {
    Column(
        Modifier.padding(horizontal = 12.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.historial_vacio), style = Letra.dato)
        Text(stringResource(R.string.historial_contactos), color = Tema.colores.secundario, style = Letra.cuerpo)
    }
}

@Composable
private fun Fila(
    calendario: Calendario,
    llamada: EventoLlamada,
    alPulsar: () -> Unit,
) {
    val datos = llamada.datos
    val categoria = stringResource(textoDeCategoria(datos.categoria))
    val numero = numeroDeFila(datos)
    val desenlace = stringResource(textoDeDesenlace(datos.desenlace))
    val hora = hora(calendario, datos.instanteMs)
    val nivel = datos.nivel.aspecto
    val frase =
        if (nivel == null) {
            stringResource(R.string.fila_frase, categoria, numero, desenlace, hora)
        } else {
            val palabras = stringResource(nivel.texto)
            stringResource(R.string.fila_frase_con_nivel, categoria, numero, desenlace, hora, palabras)
        }
    val resumida =
        when {
            nivel != null -> stringResource(nivel.palabra)

            datos.categoria == Categoria.COMERCIAL ->
                stringResource(R.string.fila_subtitulo, categoria, desenlace)

            else -> desenlace
        }
    // TalkBack lee la fila como una sola frase, que dice también lo que no se ve.
    val marco =
        Modifier
            .marcoDeFila(Tema.colores.superficie, alPulsar)
            .semantics(mergeDescendants = true) { contentDescription = frase }
    DisposicionDeFila(marco, icono = { IconoDeFila(datos.categoria, nivel) }) { modifier ->
        Column(modifier.clearAndSetSemantics {}, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(numero, style = Letra.tituloTarjeta)
            Text(
                stringResource(R.string.fila_subtitulo, hora, resumida),
                color = Tema.colores.secundario,
                style = Letra.cuerpo,
            )
        }
    }
}

@Composable
private fun IconoDeFila(
    categoria: Categoria,
    nivel: AspectoNivel?,
) {
    val colores = Tema.colores
    if (nivel == null) {
        IconoCategoria(categoria, DIAMETRO_DE_ICONO)
    } else {
        val rojo = nivel == AspectoNivel.ROJO
        IconoEnCirculo(
            nivel.icono,
            fondo = if (rojo) colores.publicidadFondo else colores.neutro,
            tinta = if (rojo) colores.publicidadTinta else colores.secundario,
            diametro = DIAMETRO_DE_ICONO,
        )
    }
}
