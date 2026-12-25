// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.datos.OrigenSilencio
import io.github.iseoane.adiosllamadas.ui.componentes.BotonContorno
import io.github.iseoane.adiosllamadas.ui.componentes.Tarjeta
import io.github.iseoane.adiosllamadas.ui.componentes.TextoDeFallo
import io.github.iseoane.adiosllamadas.ui.llamadas.Lectura
import io.github.iseoane.adiosllamadas.ui.llamadas.numeroEnPantalla
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/** «Números que silencias», cada uno con la forma de deshacerlo. */
@Composable
internal fun Silenciados(
    estado: EstadoSilenciados,
    alDejar: (String) -> Unit,
) {
    val lista = estado.lista ?: return
    Text(
        stringResource(R.string.silenciados_titulo),
        Modifier.padding(start = 4.dp, top = 8.dp, end = 4.dp).semantics { heading() },
        style = Letra.tituloTarjeta,
    )
    when (lista) {
        Lectura.Fallida -> Text(stringResource(R.string.silenciados_fallo_al_leer), style = Letra.dato)

        is Lectura.Hecha -> {
            if (lista.valor.isEmpty()) {
                Tarjeta { Text(stringResource(R.string.silenciados_ninguno), style = Letra.cuerpo) }
            }
            lista.valor.forEach { (numero, origen) ->
                // Cada tarjeta sigue a su número cuando otro sale de la lista.
                key(numero) {
                    Silenciado(numero, origen, numero in estado.sinGuardar) { alDejar(numero) }
                }
            }
        }
    }
}

@Composable
private fun Silenciado(
    numero: String,
    origen: OrigenSilencio,
    sinGuardar: Boolean,
    alDejar: () -> Unit,
) {
    val escrito = numeroEnPantalla(numero)
    // Los botones dicen lo mismo a la vista: a TalkBack se le añade el número.
    val descripcion = stringResource(R.string.dejar_de_silenciar_numero, escrito)
    Tarjeta {
        Column(Modifier.semantics(mergeDescendants = true) {}) {
            Text(escrito, style = Letra.numeroDetalle)
            Text(stringResource(porQue(origen)), color = Tema.colores.secundario, style = Letra.cuerpo)
        }
        BotonContorno(
            stringResource(R.string.dejar_de_silenciar),
            icono = null,
            alDejar,
            Modifier.semantics { contentDescription = descripcion },
        )
        if (sinGuardar) TextoDeFallo(stringResource(R.string.fallo_al_guardar))
    }
}

@StringRes
private fun porQue(origen: OrigenSilencio): Int = when (origen) {
    OrigenSilencio.MANUAL -> R.string.silenciado_a_mano
    OrigenSilencio.MARCADO -> R.string.silenciado_marcado
}
