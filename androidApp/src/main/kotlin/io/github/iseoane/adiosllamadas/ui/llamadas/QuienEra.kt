// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.historial.Calendario
import io.github.iseoane.adiosllamadas.historial.Cercania
import io.github.iseoane.adiosllamadas.historial.Conversacion
import io.github.iseoane.adiosllamadas.historial.Pregunta
import io.github.iseoane.adiosllamadas.historial.conversacion
import io.github.iseoane.adiosllamadas.ui.componentes.BotonContorno
import io.github.iseoane.adiosllamadas.ui.componentes.Tarjeta
import io.github.iseoane.adiosllamadas.ui.componentes.TextoDeFallo
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus
import kotlinx.datetime.toJavaLocalDate
import kotlin.math.roundToInt

private const val SEGUNDOS_POR_MINUTO = 60

/** «612 345 678 te llamó hoy a las 10:41. Hablaste 1 minuto.», sin decir si habló cuando no se sabe. */
@Composable
internal fun QuienLlamo(
    calendario: Calendario,
    datos: DatosEvento,
) {
    val numero = numeroEnPantalla(datos.numeroNacional, datos.numeroOriginal)
    val llamo = stringResource(R.string.detalle_te_llamo, cuandoEnFrase(calendario, datos.instanteMs))
    val hablado = textoDeConversacion(datos.conversacion)
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = Tema.colores.tinta, fontWeight = FontWeight.Bold)) { append(numero) }
            append(" ")
            append(llamo)
            if (hablado != null) append(" $hablado")
        },
        Modifier.padding(start = 4.dp, top = 12.dp, end = 4.dp),
        color = Tema.colores.texto,
        style = Letra.entrada,
    )
}

@Composable
private fun textoDeConversacion(conversacion: Conversacion): String? = when (conversacion) {
    is Conversacion.Hablada -> {
        val segundos = conversacion.segundos.toInt()
        if (segundos < SEGUNDOS_POR_MINUTO) {
            pluralStringResource(R.plurals.hablaste_segundos, segundos, segundos)
        } else {
            val minutos = (segundos / SEGUNDOS_POR_MINUTO.toFloat()).roundToInt()
            pluralStringResource(R.plurals.hablaste_minutos, minutos, minutos)
        }
    }

    Conversacion.SinContestar -> stringResource(R.string.no_contestaste)

    Conversacion.SinSaber -> null
}

/**
 * Lo que, además de la pregunta, cambia lo que se ve. Con [cambiando] vuelven las opciones aunque ya haya
 * una respuesta guardada.
 */
internal data class VistaRespuesta(
    val datos: DatosEvento,
    val silenciado: Boolean,
    val cambiando: Boolean,
    val fallo: FalloRespuesta?,
)

internal class AccionesRespuesta(
    val cambiar: () -> Unit,
    val responder: (Respuesta) -> Unit,
)

/** La pregunta «¿Quién era?», su respuesta o que ya no se puede responder. */
@Composable
internal fun QuienEra(
    calendario: Calendario,
    pregunta: Pregunta.QuienEra,
    vista: VistaRespuesta,
    acciones: AccionesRespuesta,
) {
    val sePuede = pregunta.opciones.isNotEmpty()
    val respuesta = pregunta.respuesta
    // Sigue en la pantalla al cambiar lo de dentro, y por eso TalkBack lee lo nuevo.
    Column(
        Modifier.padding(top = 12.dp).semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when {
            sePuede && (respuesta == null || vista.cambiando) -> {
                Opciones(calendario, pregunta, vista.datos.conversacion, acciones.responder)
            }

            respuesta == null -> Caducada(vista.silenciado)

            else -> {
                Confirmacion(respuesta, vista.silenciado)
                BloqueDeRespuesta(respuesta, vista.datos.tipoNumero)
                if (sePuede) BotonContorno(stringResource(R.string.cambiar_respuesta), icono = null, acciones.cambiar)
            }
        }
        when (vista.fallo) {
            FalloRespuesta.NO_SE_PUDO_GUARDAR -> TextoDeFallo(stringResource(R.string.fallo_al_guardar))
            FalloRespuesta.FUERA_DE_PLAZO -> TextoDeFallo(stringResource(R.string.respuesta_fuera_de_plazo))
            null -> Unit
        }
    }
}

@Composable
private fun Opciones(
    calendario: Calendario,
    pregunta: Pregunta.QuienEra,
    conversacion: Conversacion,
    alResponder: (Respuesta) -> Unit,
) {
    Tarjeta {
        Titulo(R.string.quien_era, Modifier.semantics { heading() })
        val explicacion =
            when {
                pregunta.contestada -> R.string.quien_era_contestada
                conversacion is Conversacion.Hablada -> R.string.quien_era_muy_corta
                conversacion == Conversacion.SinContestar -> R.string.quien_era_sin_contestar
                else -> R.string.quien_era_sin_saber
            }
        Text(stringResource(explicacion), color = Tema.colores.secundario, style = Letra.cuerpo)
        // En el orden en que se declaran las respuestas.
        Respuesta.entries.filter { it in pregunta.opciones }.forEach { opcion ->
            Opcion(textoDeRespuesta(opcion)) { alResponder(opcion) }
        }
        Text(
            stringResource(R.string.puedes_responder, cuandoEnFrase(calendario, pregunta.hastaMs)),
            color = Tema.colores.secundario,
            style = Letra.cuerpo,
        )
    }
}

@StringRes
private fun textoDeRespuesta(respuesta: Respuesta): Int = when (respuesta) {
    Respuesta.PUBLICIDAD -> R.string.respuesta_publicidad
    Respuesta.ESTAFA -> R.string.respuesta_estafa
    Respuesta.CONOCIDO -> R.string.respuesta_conocido
    Respuesta.NO_LO_SE -> R.string.respuesta_no_lo_se
}

@Composable
private fun Opcion(
    @StringRes texto: Int,
    alPulsar: () -> Unit,
) {
    OutlinedButton(
        onClick = alPulsar,
        modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, Tema.colores.borde),
        colors =
        ButtonDefaults.outlinedButtonColors(
            containerColor = Tema.colores.fondo,
            contentColor = Tema.colores.tinta,
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
    ) {
        Text(stringResource(texto), Modifier.weight(1f).padding(end = 8.dp), style = Letra.dato)
        Icon(painterResource(R.drawable.ic_siguiente), contentDescription = null, Modifier.size(22.dp))
    }
}

@Composable
private fun Caducada(silenciado: Boolean) {
    Tarjeta {
        Titulo(R.string.caducada_titulo, Modifier.semantics { heading() })
        val texto = if (silenciado) R.string.caducada_texto_silenciado else R.string.caducada_texto
        Text(stringResource(texto), color = Tema.colores.texto, style = Letra.entrada)
    }
}

/** El momento dentro de una frase: «hoy a las 10:41», «mañana a la 1:05» o «el viernes a las 10:20». */
@Composable
fun cuandoEnFrase(
    calendario: Calendario,
    instanteMs: Long,
): String {
    val momento = calendario.momento(instanteMs)
    val fecha = momento.date
    val dia =
        when {
            fecha == calendario.hoy.plus(1, DateTimeUnit.DAY) -> stringResource(R.string.frase_manana)

            calendario.cercania(fecha) == Cercania.HOY -> stringResource(R.string.frase_hoy)

            calendario.cercania(fecha) == Cercania.AYER -> stringResource(R.string.frase_ayer)

            calendario.cercania(fecha) == Cercania.ESTA_SEMANA ->
                stringResource(R.string.frase_el_dia, formatear(fecha.toJavaLocalDate(), R.string.formato_dia_semana))

            else -> stringResource(R.string.frase_el_dia, diaDelMes(calendario, fecha))
        }
    val union = if (momento.hour == 1) R.string.frase_a_la else R.string.frase_a_las
    return stringResource(union, dia, hora(calendario, instanteMs))
}
