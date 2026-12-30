// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.avisar

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.envio.DatoCompartido
import io.github.iseoane.adiosllamadas.ui.componentes.BotonContorno
import io.github.iseoane.adiosllamadas.ui.componentes.BotonPrincipal
import io.github.iseoane.adiosllamadas.ui.componentes.EstilosBoton
import io.github.iseoane.adiosllamadas.ui.componentes.Pagina
import io.github.iseoane.adiosllamadas.ui.componentes.PantallaConVolver
import io.github.iseoane.adiosllamadas.ui.componentes.Tarjeta
import io.github.iseoane.adiosllamadas.ui.componentes.TituloDePaso
import io.github.iseoane.adiosllamadas.ui.componentes.anunciado
import io.github.iseoane.adiosllamadas.ui.componentes.conPausa
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/** La pregunta, «Qué se comparte», el código y las gracias. */
@Composable
fun PantallaAvisar(
    modelo: ModeloAvisar,
    marco: MarcoAvisar,
) {
    val paso = modelo.paso
    val pausa = conPausa(paso)
    val pulsar = { accion: () -> Unit -> marco.atender { pausa(accion) } }
    val atras = {
        if (!modelo.atras()) {
            if (paso == PasoAvisar.GRACIAS) marco.alTerminar() else marco.alAtras()
        }
    }
    BackHandler(onBack = atras)
    if (modelo.conseguido) LaunchedEffect(Unit) { marco.alTerminar() }
    val ahoraNo = {
        pulsar {
            modelo.ahoraNo()
            marco.alTerminar()
        }
    }
    Surface(Modifier.fillMaxSize(), color = Tema.colores.fondo, contentColor = Tema.colores.tinta) {
        // Cada pantalla empieza arriba y con el foco en su título.
        key(paso) {
            when (paso) {
                PasoAvisar.PREGUNTA -> Pregunta(modelo, marco.arriba, pulsar, ahoraNo)

                PasoAvisar.DETALLE -> QueSeComparte(alVolver = atras)

                PasoAvisar.CODIGO -> Codigo(modelo, marco.arriba, pulsar, ahoraNo)

                PasoAvisar.GRACIAS ->
                    Pagina(marco.arriba, botones = {
                        BotonPrincipal(
                            stringResource(marco.textoFinal),
                            { pulsar(marco.alTerminar) },
                            estilo = EstilosBoton.final,
                        )
                    }) {
                        Dibujo(R.drawable.ic_hecho)
                        TituloDePaso(stringResource(R.string.avisar_gracias), TextAlign.Center)
                        Frase(R.string.avisar_dejarlo)
                    }
            }
        }
    }
}

@Composable
private fun Pregunta(
    modelo: ModeloAvisar,
    arriba: @Composable () -> Unit,
    pulsar: (() -> Unit) -> Unit,
    ahoraNo: () -> Unit,
) {
    // Los dos botones son iguales: ninguna respuesta viene elegida.
    Pagina(arriba, botones = {
        Fallo(modelo)
        BotonContorno(
            stringResource(if (modelo.esperando) R.string.un_momento else R.string.avisar_si),
            icono = null,
            { pulsar(modelo::avisar) },
            Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
            activado = !modelo.esperando,
        )
        BotonContorno(stringResource(R.string.ahora_no), icono = null, ahoraNo, Modifier.fillMaxWidth())
    }) {
        Dibujo(R.drawable.ic_personas)
        TituloDePaso(stringResource(R.string.avisar_pregunta), TextAlign.Center)
        Frase(R.string.avisar_frase)
        EnlaceQueSeComparte { pulsar(modelo::verDetalle) }
    }
}

@Composable
internal fun EnlaceQueSeComparte(alPulsar: () -> Unit) {
    TextButton(alPulsar, Modifier.heightIn(min = 56.dp)) {
        Text(
            stringResource(R.string.que_se_comparte),
            color = Tema.colores.acentoTexto,
            textDecoration = TextDecoration.Underline,
            style = Letra.boton,
        )
    }
}

@Composable
private fun Codigo(
    modelo: ModeloAvisar,
    arriba: @Composable () -> Unit,
    pulsar: (() -> Unit) -> Unit,
    ahoraNo: () -> Unit,
) {
    val seguir = { pulsar(modelo::seguir) }
    Pagina(arriba, botones = {
        BotonPrincipal(
            stringResource(if (modelo.esperando) R.string.un_momento else R.string.seguir),
            seguir,
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            activado = !modelo.esperando,
        )
        BotonContorno(stringResource(R.string.ahora_no), icono = null, ahoraNo, Modifier.fillMaxWidth())
    }) {
        Dibujo(R.drawable.ic_personas)
        val titulo = stringResource(R.string.codigo_titulo)
        TituloDePaso(titulo, TextAlign.Center)
        val colores = Tema.colores
        OutlinedTextField(
            value = modelo.codigo,
            onValueChange = { modelo.codigo = it },
            // Vacío, TalkBack dice qué hay que escribir; con algo escrito, lo lee.
            modifier =
            Modifier.fillMaxWidth().semantics {
                if (modelo.codigo.isEmpty()) contentDescription = titulo
            },
            readOnly = modelo.esperando,
            textStyle = Letra.dato.copy(letterSpacing = 4.sp),
            isError = modelo.fallo == FalloAvisar.CODIGO_NO_VALE,
            singleLine = true,
            keyboardOptions =
            KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Ascii,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { seguir() }),
            shape = RoundedCornerShape(16.dp),
            colors =
            OutlinedTextFieldDefaults.colors(
                focusedTextColor = colores.tinta,
                unfocusedTextColor = colores.tinta,
                errorTextColor = colores.tinta,
                focusedContainerColor = colores.superficie,
                unfocusedContainerColor = colores.superficie,
                errorContainerColor = colores.superficie,
                cursorColor = colores.acento,
                errorCursorColor = colores.publicidadTinta,
                focusedBorderColor = colores.acento,
                unfocusedBorderColor = colores.borde,
                errorBorderColor = colores.publicidadTinta,
            ),
        )
        Fallo(modelo)
    }
}

/** Lo que no se ha podido hacer, con su icono. Se lee en cuanto sale. */
@Composable
private fun Fallo(modelo: ModeloAvisar) {
    val fallo = modelo.fallo ?: return
    val texto =
        stringResource(
            when (fallo) {
                FalloAvisar.CODIGO_NO_VALE -> R.string.codigo_no_vale
                FalloAvisar.MAS_TARDE -> R.string.avisar_mas_tarde
            },
        )
    key(modelo.fallos) {
        Row(
            Modifier
                .anunciado(texto)
                .fillMaxWidth()
                .background(Tema.colores.publicidadFondo, RoundedCornerShape(16.dp))
                .padding(16.dp)
                .semantics(mergeDescendants = true) {},
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(R.drawable.ic_cerrar), null, Modifier.size(24.dp), Tema.colores.publicidadTinta)
            Text(texto, color = Tema.colores.publicidadTinta, style = Letra.cuerpo)
        }
    }
}

@Composable
private fun Dibujo(
    @DrawableRes dibujo: Int,
) {
    Box(
        Modifier.size(96.dp).background(Tema.colores.bienFondo, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(dibujo), null, Modifier.size(48.dp), Tema.colores.bienTinta)
    }
}

@Composable
private fun Frase(
    @StringRes frase: Int,
) {
    Text(stringResource(frase), color = Tema.colores.texto, textAlign = TextAlign.Center, style = Letra.entrada)
}

@Composable
internal fun QueSeComparte(alVolver: () -> Unit) {
    PantallaConVolver(stringResource(R.string.que_se_comparte), alVolver, conFoco = true) {
        val datos = DatoCompartido.entries.map { textoDe(it) }
        Lista(R.string.se_comparte, datos, R.drawable.ic_hecho, nunca = false)
        val nunca = listOf(R.string.nunca_tu_nombre, R.string.nunca_contactos)
        Lista(R.string.nunca, nunca, R.drawable.ic_cerrar, nunca = true)
    }
}

@StringRes
private fun textoDe(dato: DatoCompartido) = when (dato) {
    DatoCompartido.NUMERO_Y_HORA -> R.string.se_comparte_numero
    DatoCompartido.COMO_FUE -> R.string.se_comparte_llamada
    DatoCompartido.SOSPECHA -> R.string.se_comparte_sospecha
}

@Composable
private fun Lista(
    @StringRes titulo: Int,
    lineas: List<Int>,
    @DrawableRes icono: Int,
    nunca: Boolean,
) {
    val tinta = if (nunca) Tema.colores.publicidadTinta else Tema.colores.bienTinta
    Tarjeta {
        Text(stringResource(titulo), Modifier.semantics { heading() }, style = Letra.tituloTarjeta)
        lineas.forEach {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(painterResource(icono), contentDescription = null, Modifier.size(24.dp), tinta)
                Text(stringResource(it), color = Tema.colores.texto, style = Letra.cuerpo)
            }
        }
    }
}
