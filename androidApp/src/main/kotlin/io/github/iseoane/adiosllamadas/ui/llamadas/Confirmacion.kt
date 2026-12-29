// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import io.github.iseoane.adiosllamadas.ui.componentes.aLaVista
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

@Composable
internal fun Titulo(
    @StringRes texto: Int,
    modifier: Modifier = Modifier,
) {
    Text(stringResource(texto), modifier, style = Letra.destacado)
}

/**
 * Lo que sale en el sitio de los botones, en una o dos frases. Solo promete lo que ya es cierto: que no
 * sonará si el número ha quedado silenciado.
 */
@Composable
internal fun Confirmacion(
    respuesta: Respuesta,
    tipoNumero: TipoNumero,
    silenciado: Boolean,
    pendiente: Boolean,
    alMostrar: () -> Unit,
) {
    val titulo =
        when (respuesta) {
            Respuesta.PUBLICIDAD, Respuesta.ESTAFA -> R.string.gracias
            Respuesta.CONOCIDO -> R.string.entendido
            Respuesta.NO_LO_SE -> R.string.de_acuerdo
        }
    val frases =
        when (respuesta) {
            Respuesta.PUBLICIDAD ->
                listOfNotNull(
                    R.string.ya_no_sonara.takeIf { silenciado },
                    // La norma que se cita habla de los móviles: con cualquier otro número no se dice nada de ella.
                    R.string.no_permitido_texto.takeIf { tipoNumero == TipoNumero.MOVIL },
                )

            Respuesta.ESTAFA -> listOfNotNull(R.string.ya_no_sonara.takeIf { silenciado }, R.string.estafa_texto)

            // Silenciado a mano después, la app sí avisa de sus llamadas.
            Respuesta.CONOCIDO -> listOfNotNull(R.string.conocido_texto.takeUnless { silenciado })

            Respuesta.NO_LO_SE ->
                listOf(if (silenciado) R.string.sigue_silenciado else R.string.no_lo_se_texto)
        }
    TarjetaDeConfirmacion(stringResource(titulo), pendiente, alMostrar) {
        frases.forEach {
            // La frase de la estafa lleva el 017 en negrita.
            TextoSobre(Tema.colores.bienTinta, AnnotatedString.fromHtml(stringResource(it)))
        }
    }
}

/** La tarjeta verde que confirma algo, que TalkBack lee de una vez. Con [pendiente], su título queda a la vista. */
@Composable
internal fun TarjetaDeConfirmacion(
    titulo: String,
    pendiente: Boolean,
    alMostrar: () -> Unit,
    contenido: @Composable ColumnScope.() -> Unit,
) {
    Tarjeta(color = Tema.colores.bienFondo) {
        Column(
            Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                Modifier.aLaVista(pendiente, alMostrar),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painterResource(R.drawable.ic_hecho),
                    contentDescription = null,
                    Modifier.size(28.dp),
                    tint = Tema.colores.bienTinta,
                )
                Text(titulo, color = Tema.colores.bienTinta, style = Letra.destacado)
            }
            contenido()
        }
    }
}

@Composable
internal fun TextoSobre(
    color: Color,
    texto: AnnotatedString,
) {
    Text(texto, color = color, style = Letra.entrada)
}

/** «No era publicidad» en un 400 y, después, lo que cambia según [modo]. */
@Composable
internal fun NoEraPublicidad(
    avisado: Boolean,
    modo: Modo400,
    fallo: FalloRespuesta?,
    confirmacion: ConfirmacionPendiente,
    alAvisar: () -> Unit,
) {
    Column(
        Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (avisado) {
            val efecto =
                when (modo) {
                    Modo400.SILENCIAR -> R.string.avisado_al_silenciar
                    Modo400.RECHAZAR -> R.string.avisado_al_colgar
                    Modo400.AVISAR -> R.string.avisado_al_avisar
                }
            TarjetaDeConfirmacion(stringResource(R.string.gracias), confirmacion.pendiente, confirmacion.mostrada) {
                TextoSobre(Tema.colores.bienTinta, AnnotatedString(stringResource(efecto)))
            }
        } else {
            BotonContorno(stringResource(R.string.no_era_publicidad), icono = null, alAvisar)
        }
        if (fallo != null) TextoDeFallo(stringResource(R.string.fallo_al_guardar))
    }
}

/** Si la confirmación de algo recién pulsado falta por enseñar, y con qué se anota que ya se enseñó. */
internal class ConfirmacionPendiente(
    val pendiente: Boolean,
    val mostrada: () -> Unit,
)
