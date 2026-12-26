// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.datos.ResultadoSaliente
import io.github.iseoane.adiosllamadas.ui.componentes.BotonContorno
import io.github.iseoane.adiosllamadas.ui.componentes.Tarjeta
import io.github.iseoane.adiosllamadas.ui.componentes.TextoDeFallo
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/** [resultado] es lo guardado; con [contando] salen las respuestas. */
internal data class VistaDevolucion(
    val resultado: ResultadoSaliente?,
    val contando: Boolean,
    val sinGuardar: Boolean,
)

internal class AccionesDevolucion(
    val abrir: () -> Unit,
    val cerrar: () -> Unit,
    val anotar: (ResultadoSaliente?) -> Unit,
)

/** Las acciones de la pantalla, sin atender una segunda pulsación seguida: los botones cambian de sitio. */
internal fun accionesDevolucion(
    atender: (() -> Unit) -> Unit,
    contar: (Boolean) -> Unit,
    anotar: (ResultadoSaliente?) -> Unit,
) = AccionesDevolucion(
    abrir = { atender { contar(true) } },
    cerrar = { atender { contar(false) } },
    anotar = {
        atender {
            contar(false)
            anotar(it)
        }
    },
)

/** «Le devolví la llamada», la pregunta de qué pasó o lo que se respondió. */
@Composable
internal fun Devolucion(
    vista: VistaDevolucion,
    acciones: AccionesDevolucion,
) {
    // Sigue en la pantalla al cambiar lo de dentro, y por eso TalkBack lee lo nuevo.
    Column(
        Modifier.padding(top = 12.dp).semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when {
            vista.contando -> QuePaso(vista.resultado != null, acciones)

            vista.resultado == null ->
                BotonContorno(stringResource(R.string.devolvi_la_llamada), icono = null, acciones.abrir)

            else -> Anotada(vista.resultado, acciones)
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
    acciones: AccionesDevolucion,
) {
    Tarjeta(color = Tema.colores.bienFondo) {
        Column(
            Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val tinta = Tema.colores.bienTinta
            val dijo = stringResource(R.string.devolucion_dijiste, stringResource(textoDeDevolucion(resultado)))
            // De una conversación corta no se promete nada: no cambia la puntuación.
            val efecto =
                if (resultado == ResultadoSaliente.DESCONOCIDO) {
                    R.string.devolucion_sin_efecto
                } else {
                    R.string.devolucion_en_cuenta
                }
            Text(stringResource(R.string.devolucion_anotada), color = tinta, style = Letra.destacado)
            Text(dijo, color = tinta, style = Letra.entrada)
            Text(stringResource(efecto), color = tinta, style = Letra.entrada)
        }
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
