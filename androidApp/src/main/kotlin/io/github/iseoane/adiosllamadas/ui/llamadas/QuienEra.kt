// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.annotation.DrawableRes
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
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.historial.Calendario
import io.github.iseoane.adiosllamadas.historial.Cercania
import io.github.iseoane.adiosllamadas.historial.Conversacion
import io.github.iseoane.adiosllamadas.historial.Pregunta
import io.github.iseoane.adiosllamadas.ui.componentes.BotonContorno
import io.github.iseoane.adiosllamadas.ui.componentes.Tarjeta
import io.github.iseoane.adiosllamadas.ui.componentes.TextoDeFallo
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus
import kotlinx.datetime.toJavaLocalDate

/** Cuánto se habló, sin decir nada cuando no se sabe. */
@Composable
internal fun textoDeConversacion(conversacion: Conversacion): String? = when (conversacion) {
    is Conversacion.Hablada -> {
        val minutos = conversacion.minutos?.toInt()
        if (minutos == null) {
            val segundos = conversacion.segundos.toInt()
            pluralStringResource(R.plurals.hablaste_segundos, segundos, segundos)
        } else {
            pluralStringResource(R.plurals.hablaste_minutos, minutos, minutos)
        }
    }

    Conversacion.SinContestar -> stringResource(R.string.no_contestaste)

    Conversacion.SinSaber -> null
}

/**
 * Lo que, además de la pregunta, cambia lo que se ve. Con [cambiando] vuelven las opciones aunque ya haya
 * una respuesta guardada. [pendiente] es la respuesta recién pulsada cuya confirmación falta por enseñar.
 */
internal data class VistaRespuesta(
    val datos: DatosEvento,
    val silenciado: Boolean,
    val cambiando: Boolean,
    val fallo: FalloRespuesta?,
    val pendiente: Respuesta?,
)

internal class AccionesRespuesta(
    val cambiar: () -> Unit,
    val responder: (Respuesta) -> Unit,
    val mostrada: () -> Unit,
)

/** La pregunta «¿Quién era?», su respuesta o que ya no se puede responder. */
@Composable
internal fun QuienEra(
    calendario: Calendario,
    pregunta: Pregunta.QuienEra,
    conversacion: Conversacion,
    vista: VistaRespuesta,
    acciones: AccionesRespuesta,
) {
    val sePuede = pregunta.opciones.isNotEmpty()
    val respuesta = pregunta.respuesta
    // Hasta que lo pulsado está guardado siguen las opciones: la respuesta anterior no se enseña ni se lee.
    val guardando = vista.pendiente != null && vista.pendiente != respuesta && vista.fallo == null
    // Sigue en la pantalla al cambiar lo de dentro, y por eso TalkBack lee lo nuevo.
    Column(
        Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        when {
            sePuede && (respuesta == null || vista.cambiando || guardando) ->
                Opciones(calendario, pregunta, conversacion, acciones.responder)

            respuesta == null -> Caducada(vista.silenciado)

            else -> {
                Confirmacion(
                    respuesta,
                    vista.datos.tipoNumero,
                    vista.silenciado,
                    pendiente = vista.pendiente == respuesta,
                    alMostrar = acciones.mostrada,
                )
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
    Titulo(R.string.quien_era, Modifier.padding(horizontal = 4.dp).semantics { heading() })
    // En el orden en que se declaran las respuestas.
    Respuesta.entries.filter { it in pregunta.opciones }.forEach { opcion ->
        Opcion(textoDeBoton(opcion), iconoDeRespuesta(opcion)) { alResponder(opcion) }
    }
    if (pregunta.opciones.size < Respuesta.entries.size) {
        val motivo =
            when {
                conversacion is Conversacion.Hablada -> R.string.quien_era_muy_corta
                conversacion == Conversacion.SinContestar -> R.string.quien_era_sin_contestar
                else -> R.string.quien_era_sin_saber
            }
        Aclaracion(stringResource(motivo))
    }
    Aclaracion(stringResource(R.string.puedes_responder, cuandoEnFrase(calendario, pregunta.hastaMs)))
}

@Composable
private fun Aclaracion(texto: String) {
    Text(texto, Modifier.padding(horizontal = 4.dp), color = Tema.colores.secundario, style = Letra.cuerpo)
}

/** Como se escribe la respuesta en el fichero que se exporta. */
@StringRes
internal fun textoDeRespuesta(respuesta: Respuesta): Int = when (respuesta) {
    Respuesta.PUBLICIDAD -> R.string.respuesta_publicidad
    Respuesta.ESTAFA -> R.string.respuesta_estafa
    Respuesta.CONOCIDO -> R.string.respuesta_conocido
    Respuesta.NO_LO_SE -> R.string.respuesta_no_lo_se
}

/** Más corto que [textoDeRespuesta], para el botón. */
@StringRes
private fun textoDeBoton(respuesta: Respuesta): Int = when (respuesta) {
    Respuesta.PUBLICIDAD -> R.string.respuesta_publicidad
    Respuesta.ESTAFA -> R.string.boton_estafa
    Respuesta.CONOCIDO -> R.string.boton_conocido
    Respuesta.NO_LO_SE -> R.string.respuesta_no_lo_se
}

@DrawableRes
private fun iconoDeRespuesta(respuesta: Respuesta): Int = when (respuesta) {
    Respuesta.PUBLICIDAD -> R.drawable.ic_publicidad
    Respuesta.ESTAFA -> R.drawable.ic_sospechosa
    Respuesta.CONOCIDO -> R.drawable.ic_persona
    Respuesta.NO_LO_SE -> R.drawable.ic_pregunta
}

/** Un botón grande de una pregunta, con su [icono] si lo tiene. */
@Composable
internal fun Opcion(
    @StringRes texto: Int,
    @DrawableRes icono: Int? = null,
    alPulsar: () -> Unit,
) {
    OutlinedButton(
        onClick = alPulsar,
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, Tema.colores.borde),
        colors =
        ButtonDefaults.outlinedButtonColors(
            containerColor = Tema.colores.superficie,
            contentColor = Tema.colores.tinta,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    ) {
        icono?.let { Icon(painterResource(it), contentDescription = null, Modifier.padding(end = 12.dp).size(28.dp)) }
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
