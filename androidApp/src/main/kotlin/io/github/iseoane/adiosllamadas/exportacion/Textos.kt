// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.exportacion

import android.content.res.Resources
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.TipoNumero
import io.github.iseoane.adiosllamadas.datos.ModoAplicado
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.historial.Desenlace
import io.github.iseoane.adiosllamadas.ui.llamadas.CASTELLANO
import io.github.iseoane.adiosllamadas.ui.llamadas.textoDeDesenlace
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toJavaLocalDateTime
import java.time.format.DateTimeFormatter

/** «26 de diciembre de 2026», siempre con el año, porque el fichero se puede leer mucho después. */
internal fun Resources.formatoDeFecha(): (LocalDateTime) -> String = formato(R.string.formato_dia_de_otro_anio)

/** La hora como la escribe el historial. */
internal fun Resources.formatoDeHora(): (LocalDateTime) -> String = formato(R.string.formato_hora)

private fun Resources.formato(patron: Int): (LocalDateTime) -> String {
    val formato = DateTimeFormatter.ofPattern(getString(patron), CASTELLANO)
    return { formato.format(it.toJavaLocalDateTime()) }
}

/** Las palabras del fichero, las mismas que usa la app donde ya las tiene. */
fun textosDeExportacion(recursos: Resources) = TextosExportacion(
    columnas =
    listOf(
        R.string.columna_fecha,
        R.string.columna_hora,
        R.string.columna_numero,
        R.string.columna_tipo,
        R.string.columna_resultado,
        R.string.columna_modo,
        R.string.columna_respuesta,
    ).map(recursos::getString),
    tipos = TipoNumero.entries.associateWith { recursos.getString(textoDeTipo(it)) },
    desenlaces = Desenlace.entries.associateWith { recursos.getString(textoDeDesenlace(it)) },
    modos = ModoAplicado.entries.associateWith { recursos.getString(textoDeModo(it)) },
    respuestas = Respuesta.entries.associateWith { recursos.getString(textoDeRespuesta(it)) },
    noEraPublicidad = recursos.getString(R.string.respuesta_no_era_publicidad),
    fecha = recursos.formatoDeFecha(),
    hora = recursos.formatoDeHora(),
)

private fun textoDeTipo(tipo: TipoNumero) = when (tipo) {
    TipoNumero.COMERCIAL_400 -> R.string.tipo_comercial
    TipoNumero.MOVIL -> R.string.tipo_movil
    TipoNumero.GEOGRAFICO -> R.string.tipo_fijo
    TipoNumero.GRATUITO -> R.string.tipo_gratuito
    TipoNumero.TARIFA_ESPECIAL -> R.string.tipo_tarifa_especial
    TipoNumero.INTERNACIONAL -> R.string.tipo_extranjero
    TipoNumero.OCULTO -> R.string.tipo_oculto
    TipoNumero.DESCONOCIDO -> R.string.tipo_sin_identificar
}

private fun textoDeModo(modo: ModoAplicado) = when (modo) {
    ModoAplicado.SILENCIAR -> R.string.modo_aplicado_silenciar
    ModoAplicado.RECHAZAR -> R.string.modo_aplicado_rechazar
    ModoAplicado.AVISAR -> R.string.modo_aplicado_avisar
    ModoAplicado.NINGUNO -> R.string.modo_aplicado_ninguno
}

private fun textoDeRespuesta(respuesta: Respuesta) = when (respuesta) {
    Respuesta.PUBLICIDAD -> R.string.respuesta_publicidad
    Respuesta.ESTAFA -> R.string.respuesta_estafa
    Respuesta.CONOCIDO -> R.string.respuesta_conocido
    Respuesta.NO_LO_SE -> R.string.respuesta_no_lo_se
}
