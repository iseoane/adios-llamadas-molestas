// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.bienvenida

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.ui.componentes.BotonPrincipal
import io.github.iseoane.adiosllamadas.ui.componentes.EstilosBoton
import io.github.iseoane.adiosllamadas.ui.componentes.Tarjeta
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

@Composable
fun PantallaBienvenida(
    estado: EstadoBienvenida,
    alPulsar: (Paso) -> Unit,
    alContinuar: () -> Unit,
) {
    val colores = Tema.colores
    Surface(Modifier.fillMaxSize(), color = colores.fondo, contentColor = colores.tinta) {
        Column(
            modifier =
            Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, top = 32.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                stringResource(R.string.bienvenida_titulo),
                Modifier.semantics { heading() },
                style = Letra.tituloPantalla,
            )
            Text(
                stringResource(R.string.bienvenida_entrada),
                Modifier.padding(bottom = 12.dp),
                color = colores.texto,
                style = Letra.entrada,
            )
            Paso.entries.forEach { paso ->
                TarjetaPaso(paso, estado[paso], alPulsar = { alPulsar(paso) })
            }
            Text(stringResource(R.string.bienvenida_obligatorio), color = colores.texto, style = Letra.cuerpo)
            Tarjeta(color = colores.publicidadFondo) {
                Text(
                    stringResource(R.string.bienvenida_aviso_bloqueo),
                    color = colores.publicidadTinta,
                    style = Letra.cuerpo,
                )
            }
            BotonPrincipal(
                texto = stringResource(R.string.continuar),
                alPulsar = alContinuar,
                modifier = Modifier.padding(top = 12.dp),
                activado = estado.puedeContinuar,
                estilo = EstilosBoton.final,
            )
            Text(
                stringResource(R.string.nada_sale_del_movil),
                Modifier.fillMaxWidth(),
                color = colores.secundario,
                textAlign = TextAlign.Center,
                style = Letra.cuerpo,
            )
        }
    }
}

@Composable
private fun TarjetaPaso(
    paso: Paso,
    estado: EstadoPaso,
    alPulsar: () -> Unit,
) {
    val textos = textos(paso)
    Tarjeta {
        CabeceraPaso(paso.ordinal + 1, stringResource(textos.titulo), estado)
        Text(stringResource(textos.explicacion), color = Tema.colores.secundario, style = Letra.cuerpo)
        val conMargen = Modifier.padding(top = 4.dp)
        when (estado) {
            EstadoPaso.HECHO -> Hecho(conMargen)

            EstadoPaso.PENDIENTE -> BotonPrincipal(stringResource(textos.boton), alPulsar, conMargen)

            EstadoPaso.EN_AJUSTES -> {
                Text(stringResource(R.string.bienvenida_en_ajustes), style = Letra.cuerpo)
                BotonPrincipal(stringResource(R.string.abrir_ajustes), alPulsar, conMargen)
            }

            EstadoPaso.NO_DISPONIBLE ->
                Text(stringResource(R.string.bienvenida_sin_filtrado), style = Letra.cuerpo)
        }
    }
}

@Composable
private fun CabeceraPaso(
    numero: Int,
    titulo: String,
    estado: EstadoPaso,
) {
    val descripcion =
        stringResource(
            when (estado) {
                EstadoPaso.HECHO -> R.string.hecho
                EstadoPaso.PENDIENTE, EstadoPaso.EN_AJUSTES -> R.string.pendiente
                EstadoPaso.NO_DISPONIBLE -> R.string.no_disponible
            },
        )
    // TalkBack lee el número, el título y el estado de una vez.
    Row(
        modifier =
        Modifier.semantics(mergeDescendants = true) {
            heading()
            stateDescription = descripcion
        },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // El círculo crece con la letra para que el número no se corte.
        val diametro = with(LocalDensity.current) { 32.sp.toDp() }
        Box(
            modifier = Modifier.size(diametro).background(Tema.colores.neutro, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(numero.toString(), style = Letra.numero)
        }
        Text(titulo, Modifier.padding(start = 12.dp), style = Letra.tituloTarjeta)
    }
}

@Composable
private fun Hecho(modifier: Modifier) {
    Row(
        modifier = modifier.heightIn(min = 56.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(R.drawable.ic_hecho),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = Tema.colores.bien,
        )
        Text(stringResource(R.string.hecho), color = Tema.colores.bien, style = Letra.boton)
    }
}

internal class TextosPaso(
    @get:StringRes val titulo: Int,
    @get:StringRes val explicacion: Int,
    @get:StringRes val boton: Int,
)

internal fun textos(paso: Paso) = when (paso) {
    Paso.FILTRAR ->
        TextosPaso(R.string.paso_filtrar_titulo, R.string.paso_filtrar_explicacion, R.string.activar)

    Paso.CONTACTOS ->
        TextosPaso(R.string.paso_contactos_titulo, R.string.paso_contactos_explicacion, R.string.permitir)

    Paso.AVISOS ->
        TextosPaso(R.string.paso_avisos_titulo, R.string.paso_avisos_explicacion, R.string.permitir)

    Paso.LLAMADAS ->
        TextosPaso(R.string.paso_llamadas_titulo, R.string.paso_llamadas_explicacion, R.string.permitir)
}
