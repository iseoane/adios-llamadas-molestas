// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.datos.ResultadoSaliente
import io.github.iseoane.adiosllamadas.ui.componentes.BotonContorno
import io.github.iseoane.adiosllamadas.ui.componentes.Tarjeta
import io.github.iseoane.adiosllamadas.ui.componentes.TextoDeFallo
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/** Lo guardado de la devolución está en [estado]; con [contando] salen las respuestas. */
internal data class VistaDevolucion(
    val estado: EstadoDetalle.Cargado,
    val contando: Boolean,
    val sinGuardar: Boolean,
    /** Lo recién pulsado cuya confirmación falta por enseñar. */
    val pendiente: ResultadoSaliente?,
)

internal class AccionesDevolucion(
    val abrir: () -> Unit,
    val cerrar: () -> Unit,
    val anotar: (ResultadoSaliente?) -> Unit,
    val mostrada: () -> Unit,
)

/** Las acciones de la pantalla, sin atender una segunda pulsación seguida: los botones cambian de sitio. */
internal fun accionesDevolucion(
    atender: (() -> Unit) -> Unit,
    contar: (Boolean) -> Unit,
    anotar: (ResultadoSaliente?) -> Unit,
    mostrada: () -> Unit,
) = AccionesDevolucion(
    abrir = { atender { contar(true) } },
    cerrar = { atender { contar(false) } },
    anotar = {
        atender {
            contar(false)
            anotar(it)
        }
    },
    mostrada = mostrada,
)

/** «Le devolví la llamada», la pregunta de qué pasó o lo que se respondió. */
@Composable
internal fun Devolucion(
    vista: VistaDevolucion,
    acciones: AccionesDevolucion,
) {
    // Sigue en la pantalla al cambiar lo de dentro, y por eso TalkBack lee lo nuevo.
    Column(
        Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val resultado = vista.estado.detalle.llamada.datos.resultadoSaliente
        // Hasta que lo pulsado está guardado sigue la pregunta: lo anterior no se enseña ni se lee.
        val guardando = vista.pendiente != null && vista.pendiente != resultado && !vista.sinGuardar
        when {
            vista.contando || guardando -> QuePaso(resultado != null, acciones)

            resultado == null ->
                BotonContorno(stringResource(R.string.devolvi_la_llamada), icono = null, acciones.abrir)

            else -> Anotada(resultado, vista.estado.devolucionCuenta, vista.pendiente == resultado, acciones)
        }
        if (vista.sinGuardar) TextoDeFallo(stringResource(R.string.fallo_al_guardar))
    }
}

@Composable
private fun QuePaso(
    cambiando: Boolean,
    acciones: AccionesDevolucion,
) {
    Tarjeta {
        Titulo(R.string.devolucion_que_paso, Modifier.semantics { heading() })
        // En el orden en que se declaran los resultados.
        ResultadoSaliente.entries.forEach { resultado ->
            Opcion(textoDeDevolucion(resultado)) { acciones.anotar(resultado) }
        }
        val cerrar = if (cambiando) R.string.devolucion_cerrar_sin_cambiar else R.string.devolucion_cerrar
        BotonContorno(stringResource(cerrar), icono = null, acciones.cerrar)
    }
}

@Composable
private fun Anotada(
    resultado: ResultadoSaliente,
    cuenta: Boolean,
    pendiente: Boolean,
    acciones: AccionesDevolucion,
) {
    TarjetaDeConfirmacion(stringResource(R.string.devolucion_anotada), pendiente, acciones.mostrada) {
        val tinta = Tema.colores.bienTinta
        val dijo = stringResource(R.string.devolucion_dijiste, stringResource(textoDeDevolucion(resultado)))
        val efecto = if (cuenta) R.string.devolucion_en_cuenta else R.string.devolucion_sin_efecto
        TextoSobre(tinta, AnnotatedString(dijo))
        TextoSobre(tinta, AnnotatedString(stringResource(efecto)))
    }
    BotonContorno(stringResource(R.string.devolucion_cambiar), icono = null, acciones.abrir)
    BotonContorno(stringResource(R.string.devolucion_quitar), icono = null, { acciones.anotar(null) })
}

@StringRes
private fun textoDeDevolucion(resultado: ResultadoSaliente): Int = when (resultado) {
    ResultadoSaliente.CONVERSACION -> R.string.devolucion_conversacion
    ResultadoSaliente.DESCONOCIDO -> R.string.devolucion_poco
    ResultadoSaliente.SIN_RESPUESTA -> R.string.devolucion_sin_respuesta
    ResultadoSaliente.SIN_TONO -> R.string.devolucion_sin_tono
}
