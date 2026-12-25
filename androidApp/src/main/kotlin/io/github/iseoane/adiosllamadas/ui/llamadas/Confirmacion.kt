// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.TipoNumero
import io.github.iseoane.adiosllamadas.datos.Modo400
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.ui.componentes.BotonContorno
import io.github.iseoane.adiosllamadas.ui.componentes.Tarjeta
import io.github.iseoane.adiosllamadas.ui.componentes.TextoDeFallo
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

@Composable
internal fun Titulo(
    @StringRes texto: Int,
    modifier: Modifier = Modifier,
) {
    Text(stringResource(texto), modifier, style = Letra.destacado)
}

/** Solo promete lo que ya es cierto: que no sonará si el número ha quedado silenciado. */
@Composable
internal fun Confirmacion(
    respuesta: Respuesta,
    silenciado: Boolean,
) {
    val acusacion = respuesta == Respuesta.PUBLICIDAD || respuesta == Respuesta.ESTAFA
    val titulo =
        when (respuesta) {
            Respuesta.PUBLICIDAD, Respuesta.ESTAFA -> R.string.gracias
            Respuesta.CONOCIDO -> R.string.entendido
            Respuesta.NO_LO_SE -> R.string.de_acuerdo
        }
    val texto =
        when {
            acusacion -> R.string.lo_hemos_silenciado.takeIf { silenciado }

            // Silenciado a mano después, la app sí avisa de sus llamadas.
            respuesta == Respuesta.CONOCIDO -> R.string.conocido_texto.takeUnless { silenciado }

            silenciado -> R.string.sigue_silenciado

            else -> R.string.no_lo_se_texto
        }
    Tarjeta(color = Tema.colores.bienFondo) {
        Column(
            Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painterResource(R.drawable.ic_hecho),
                    contentDescription = null,
                    Modifier.size(28.dp),
                    tint = Tema.colores.bienTinta,
                )
                TextoSobre(Tema.colores.bienTinta, stringResource(titulo), destacado = true)
            }
            texto?.let { TextoSobre(Tema.colores.bienTinta, stringResource(it)) }
            TextoSobre(Tema.colores.bienTinta, stringResource(R.string.respuesta_en_el_movil))
        }
    }
}

@Composable
internal fun BloqueDeRespuesta(
    respuesta: Respuesta,
    tipoNumero: TipoNumero,
) {
    // La norma que se cita habla de los móviles: con cualquier otro número no se dice nada de ella.
    if (respuesta == Respuesta.PUBLICIDAD && tipoNumero == TipoNumero.MOVIL) {
        Tarjeta {
            Titulo(R.string.no_permitido_titulo)
            Text(stringResource(R.string.no_permitido_texto), color = Tema.colores.texto, style = Letra.entrada)
        }
    }
    if (respuesta == Respuesta.ESTAFA) {
        Tarjeta(color = Tema.colores.publicidadFondo) {
            TextoSobre(Tema.colores.publicidadTinta, stringResource(R.string.estafa_titulo), destacado = true)
            Text(
                AnnotatedString.fromHtml(stringResource(R.string.estafa_texto)),
                color = Tema.colores.publicidadTinta,
                style = Letra.entrada,
            )
        }
    }
}

@Composable
private fun TextoSobre(
    color: Color,
    texto: String,
    destacado: Boolean = false,
) {
    Text(texto, color = color, style = if (destacado) Letra.destacado else Letra.entrada)
}

/** «¿No era publicidad? Avísanos» en un 400 y, después, lo que cambia según [modo]. */
@Composable
internal fun NoEraPublicidad(
    avisado: Boolean,
    modo: Modo400,
    fallo: FalloRespuesta?,
    alAvisar: () -> Unit,
) {
    Column(
        Modifier.padding(top = 20.dp).semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (avisado) {
            val gracias =
                when (modo) {
                    Modo400.SILENCIAR -> R.string.avisado_al_silenciar
                    Modo400.RECHAZAR -> R.string.avisado_al_colgar
                    Modo400.AVISAR -> R.string.avisado_al_avisar
                }
            Tarjeta(color = Tema.colores.bienFondo) {
                TextoSobre(Tema.colores.bienTinta, stringResource(gracias))
            }
        } else {
            BotonContorno(stringResource(R.string.no_era_publicidad), icono = null, alAvisar)
        }
        if (fallo != null) TextoDeFallo(stringResource(R.string.fallo_al_guardar))
    }
}
