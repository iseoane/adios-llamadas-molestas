// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.formatearNumero
import io.github.iseoane.adiosllamadas.historial.Calendario
import io.github.iseoane.adiosllamadas.historial.Cercania
import io.github.iseoane.adiosllamadas.historial.Desenlace
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toJavaLocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAccessor
import java.util.Locale

// Las fechas y las horas van en castellano aunque el móvil esté en otro idioma.
private val CASTELLANO = Locale.forLanguageTag("es-ES")

private const val ESPACIO_DE_NO_SEPARACION = '\u00A0'

/** El número con sus grupos unidos, para que un salto de línea no parta uno español. */
fun numeroEnPantalla(
    numeroNacional: String?,
    numeroOriginal: String? = null,
): String {
    val numero = formatearNumero(numeroOriginal, numeroNacional).orEmpty()
    return numero.replace(' ', ESPACIO_DE_NO_SEPARACION)
}

@Composable
fun hora(
    calendario: Calendario,
    instanteMs: Long,
): String = formatear(calendario.momento(instanteMs).toJavaLocalDateTime(), R.string.formato_hora)

/** El encabezado de un grupo del historial: «Hoy», «Ayer» o «Viernes, 18 de diciembre». */
@Composable
fun tituloDeDia(
    calendario: Calendario,
    fecha: LocalDate,
): String = when (calendario.cercania(fecha)) {
    Cercania.HOY -> stringResource(R.string.dia_hoy)

    Cercania.AYER -> stringResource(R.string.dia_ayer)

    Cercania.ESTA_SEMANA, Cercania.OTRA -> {
        val esteAnio = fecha.year == calendario.hoy.year
        val patron =
            if (esteAnio) R.string.formato_dia_con_semana else R.string.formato_dia_con_semana_de_otro_anio
        formatear(fecha.toJavaLocalDate(), patron).conInicialMayuscula()
    }
}

/** «Hoy, 20 de diciembre, a las 10:14»; más atrás, con el día de la semana en vez de «Hoy» o «Ayer». */
@Composable
fun cuandoCompleto(
    calendario: Calendario,
    instanteMs: Long,
): String {
    val momento = calendario.momento(instanteMs)
    val dia =
        when (calendario.cercania(momento.date)) {
            Cercania.HOY, Cercania.AYER ->
                stringResource(
                    R.string.dia_y_hora,
                    tituloDeDia(calendario, momento.date),
                    diaDelMes(calendario, momento.date),
                )

            Cercania.ESTA_SEMANA, Cercania.OTRA -> tituloDeDia(calendario, momento.date)
        }
    // En castellano la una va en singular.
    val union = if (momento.hour == 1) R.string.cuando_a_la else R.string.cuando_a_las
    return stringResource(union, dia, hora(calendario, instanteMs))
}

/** La forma corta de las filas del detalle: «Ayer, 17:02», «Viernes, 10:20» o «3 de diciembre, 10:20». */
@Composable
fun cuandoBreve(
    calendario: Calendario,
    instanteMs: Long,
): String {
    val fecha = calendario.momento(instanteMs).date
    val dia =
        when (calendario.cercania(fecha)) {
            Cercania.HOY, Cercania.AYER -> tituloDeDia(calendario, fecha)

            Cercania.ESTA_SEMANA ->
                formatear(fecha.toJavaLocalDate(), R.string.formato_dia_semana).conInicialMayuscula()

            Cercania.OTRA -> diaDelMes(calendario, fecha)
        }
    return stringResource(R.string.dia_y_hora, dia, hora(calendario, instanteMs))
}

@StringRes
fun textoDeDesenlace(desenlace: Desenlace): Int = when (desenlace) {
    Desenlace.NO_SONO -> R.string.desenlace_no_sono
    Desenlace.COLGADA -> R.string.desenlace_colgada
    Desenlace.CONTESTADA -> R.string.desenlace_contestada
    Desenlace.NO_CONTESTADA -> R.string.desenlace_no_contestada
    Desenlace.SONO -> R.string.desenlace_sono
}

@StringRes
fun textoDeCategoria(categoria: Categoria): Int = when (categoria) {
    Categoria.COMERCIAL -> R.string.categoria_publicidad
    Categoria.ESTAFA -> R.string.categoria_estafa
    Categoria.SOSPECHOSA, Categoria.NINGUNA -> R.string.categoria_desconocido
}

@Composable
private fun diaDelMes(
    calendario: Calendario,
    fecha: LocalDate,
): String {
    val patron =
        if (fecha.year == calendario.hoy.year) R.string.formato_dia else R.string.formato_dia_de_otro_anio
    return formatear(fecha.toJavaLocalDate(), patron)
}

@Composable
private fun formatear(
    valor: TemporalAccessor,
    @StringRes patron: Int,
): String = DateTimeFormatter.ofPattern(stringResource(patron), CASTELLANO).format(valor)

private fun String.conInicialMayuscula() = replaceFirstChar { it.titlecase(CASTELLANO) }
