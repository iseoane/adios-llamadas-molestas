// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.historial.Calendario
import io.github.iseoane.adiosllamadas.historial.Timbre
import io.github.iseoane.adiosllamadas.historial.timbre
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

internal val ESQUINA = 20.dp

private data class Apartado(
    val rotulo: Int,
    val valor: String,
    val estilo: TextStyle,
)

@Composable
internal fun Datos(
    calendario: Calendario,
    datos: DatosEvento,
) {
    val apartados =
        buildList {
            val numero = numeroEnPantalla(datos.numeroNacional, datos.numeroOriginal)
            add(Apartado(R.string.detalle_numero, numero, Letra.numeroDetalle))
            add(Apartado(R.string.detalle_cuando, cuandoCompleto(calendario, datos.instanteMs), Letra.dato))
            textoDeTimbre(datos)?.let { add(Apartado(R.string.detalle_cuanto_sono, it, Letra.dato)) }
            if (datos.categoria == Categoria.COMERCIAL) {
                val porQue = stringResource(R.string.detalle_por_que_400)
                add(Apartado(R.string.detalle_por_que, porQue, Letra.entrada))
            }
        }
    Bloque {
        apartados.forEachIndexed { posicion, apartado ->
            if (posicion > 0) HorizontalDivider(color = Tema.colores.separador)
            FilaDeDato(apartado)
        }
    }
}

/** Con la pregunta, el número y el momento ya van en la frase de arriba: solo queda lo que sonó. */
@Composable
internal fun CuantoSono(datos: DatosEvento) {
    val texto = textoDeTimbre(datos) ?: return
    Column(Modifier.padding(top = 12.dp)) {
        Bloque { FilaDeDato(Apartado(R.string.detalle_cuanto_sono, texto, Letra.dato)) }
    }
}

@Composable
private fun FilaDeDato(apartado: Apartado) {
    // TalkBack lee el rótulo y el valor de una vez.
    Column(
        Modifier.fillMaxWidth().padding(vertical = 14.dp).semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(stringResource(apartado.rotulo), color = Tema.colores.secundario, style = Letra.cuerpo)
        Text(apartado.valor, style = apartado.estilo)
    }
}

@Composable
private fun textoDeTimbre(datos: DatosEvento): String? = when (val timbre = datos.timbre) {
    Timbre.NoSono -> null

    Timbre.SinMedir -> stringResource(R.string.no_disponible)

    is Timbre.Medido -> {
        val segundos = timbre.segundos.toInt()
        pluralStringResource(R.plurals.detalle_segundos, segundos, segundos)
    }
}

@Composable
internal fun Bloque(
    forma: RoundedCornerShape = RoundedCornerShape(ESQUINA),
    contenido: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().background(Tema.colores.superficie, forma).padding(horizontal = 20.dp),
        content = contenido,
    )
}
