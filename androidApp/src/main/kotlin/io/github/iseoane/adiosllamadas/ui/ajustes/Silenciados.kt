// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.datos.MarcaNumero
import io.github.iseoane.adiosllamadas.ui.componentes.BotonContorno
import io.github.iseoane.adiosllamadas.ui.componentes.PantallaConVolver
import io.github.iseoane.adiosllamadas.ui.componentes.Tarjeta
import io.github.iseoane.adiosllamadas.ui.componentes.TextoDeFallo
import io.github.iseoane.adiosllamadas.ui.componentes.anunciado
import io.github.iseoane.adiosllamadas.ui.componentes.conPausa
import io.github.iseoane.adiosllamadas.ui.llamadas.Lectura
import io.github.iseoane.adiosllamadas.ui.llamadas.numeroEnPantalla
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/** Los números que se silencian, cada uno con la forma de deshacerlo. */
@Composable
fun PantallaSilenciados(
    estado: EstadoSilenciados,
    alDejar: (String) -> Unit,
    alVolver: () -> Unit,
) {
    PantallaConVolver(stringResource(R.string.apartado_silenciados), alVolver) {
        Silenciados(estado, alDejar)
    }
}

@Composable
private fun Silenciados(
    estado: EstadoSilenciados,
    alDejar: (String) -> Unit,
) {
    val lista = estado.lista ?: return
    when (lista) {
        Lectura.Fallida -> Text(stringResource(R.string.silenciados_fallo_al_leer), style = Letra.dato)

        is Lectura.Hecha -> {
            val numeros = lista.valor.keys
            // El último que se ha pedido dejar de silenciar.
            var dejado by rememberSaveable { mutableStateOf<String?>(null) }
            // El sitio que ocupaba en la lista: ahí se dice que volverá a sonar, donde se acaba de pulsar.
            var sitio by rememberSaveable { mutableIntStateOf(0) }
            val atender = conPausa(numeros)

            // Al salir un número, otro ocupa su sitio.
            fun dejar(numero: String) = atender {
                dejado = numero
                sitio = numeros.indexOf(numero)
                alDejar(numero)
            }

            val quitado = dejado?.takeIf { it !in numeros }
            lista.valor.entries.forEachIndexed { lugar, (numero, origen) ->
                if (lugar == sitio && quitado != null) VolveraASonar(quitado)
                // Cada tarjeta sigue a su número cuando otro sale de la lista.
                key(numero) {
                    Silenciado(numero, origen, numero in estado.sinGuardar) { dejar(numero) }
                }
            }
            // Era el último de la lista.
            if (quitado != null && sitio >= numeros.size) VolveraASonar(quitado)
            if (numeros.isEmpty()) {
                Tarjeta { Text(stringResource(R.string.silenciados_ninguno), style = Letra.cuerpo) }
            }
        }
    }
}

@Composable
private fun VolveraASonar(numero: String) {
    val texto = stringResource(R.string.volvera_a_sonar, numeroEnPantalla(numero))
    Text(texto, Modifier.anunciado(texto).padding(horizontal = 4.dp), style = Letra.dato)
}

@Composable
private fun Silenciado(
    numero: String,
    origen: MarcaNumero,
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
private fun porQue(origen: MarcaNumero): Int = when (origen) {
    // Los 400 que no son publicidad no están silenciados y no llegan a esta lista.
    MarcaNumero.SILENCIADO_A_MANO, MarcaNumero.NO_ES_PUBLICIDAD -> R.string.silenciado_a_mano

    MarcaNumero.PUBLICIDAD -> R.string.silenciado_publicidad

    MarcaNumero.ESTAFA -> R.string.silenciado_estafa
}
