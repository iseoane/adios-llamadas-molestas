// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.datos.MarcaNumero
import io.github.iseoane.adiosllamadas.datos.Modo400
import io.github.iseoane.adiosllamadas.envio.EstadoCompartir
import io.github.iseoane.adiosllamadas.ui.bienvenida.EstadoBienvenida
import io.github.iseoane.adiosllamadas.ui.bienvenida.Paso
import io.github.iseoane.adiosllamadas.ui.componentes.PantallaConVolver
import io.github.iseoane.adiosllamadas.ui.llamadas.ALTO_DE_FILA
import io.github.iseoane.adiosllamadas.ui.llamadas.DIAMETRO_DE_ICONO
import io.github.iseoane.adiosllamadas.ui.llamadas.DisposicionDeFila
import io.github.iseoane.adiosllamadas.ui.llamadas.IconoEnCirculo
import io.github.iseoane.adiosllamadas.ui.llamadas.Lectura
import io.github.iseoane.adiosllamadas.ui.llamadas.MARGEN_DE_FILA
import io.github.iseoane.adiosllamadas.ui.llamadas.marcoDeFila
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/**
 * La lista de apartados, cada uno con su valor actual, y arriba lo que falta para proteger. Un valor que
 * todavía no se ha leído, o que no se puede leer, no sale. [compartido] es nulo si la app no lleva la
 * dirección del servidor: entonces no sale «Avisar a otros usuarios».
 */
@Composable
fun PantallaAjustes(
    ajustes: Lectura<Ajustes>?,
    silenciados: Lectura<Map<String, MarcaNumero>>?,
    permisos: EstadoBienvenida,
    acciones: AccionesAjustes,
    compartido: AvisarAOtros? = null,
) {
    PantallaConVolver(stringResource(R.string.ajustes), acciones.volver) {
        // Arriba: a Ajustes se llega desde «Mis llamadas» cuando falta algo.
        Proteccion(permisos, acciones.pedirPermiso)
        // Con una fila más, solo caben en 360 × 640 dp si van más juntas.
        val juntas = compartido != null
        val apartados = Apartado.entries.filter { juntas || it != Apartado.AVISAR_A_OTROS }
        Column(verticalArrangement = Arrangement.spacedBy(if (juntas) 4.dp else 8.dp)) {
            apartados.forEach { apartado ->
                val valor =
                    if (apartado == Apartado.AVISAR_A_OTROS) {
                        siSeComparte(compartido)
                    } else {
                        valorDe(apartado, ajustes, silenciados)
                    }
                Fila(apartado, valor, juntas) { acciones.abrir(apartado) }
            }
        }
    }
}

/** Lo que se sabe de compartir, si la app puede; [estado] es nulo mientras no se ha leído. */
class AvisarAOtros(
    val estado: Lectura<EstadoCompartir>?,
)

@Composable
private fun siSeComparte(compartido: AvisarAOtros?): String? {
    val leido = (compartido?.estado as? Lectura.Hecha)?.valor ?: return null
    return stringResource(if (leido.compartiendo) R.string.valor_si else R.string.valor_no)
}

@Composable
private fun valorDe(
    apartado: Apartado,
    ajustes: Lectura<Ajustes>?,
    silenciados: Lectura<Map<String, MarcaNumero>>?,
): String? {
    val leidos = (ajustes as? Lectura.Hecha)?.valor
    return when (apartado) {
        Apartado.PUBLICIDAD -> leidos?.let { stringResource(valorDe(it.modo400)) }

        Apartado.DESCONOCIDOS ->
            leidos?.let {
                val valor = if (it.avisarDesconocidos) R.string.valor_avisarme else R.string.valor_no_avisarme
                stringResource(valor)
            }

        Apartado.SILENCIADOS -> (silenciados as? Lectura.Hecha)?.let { cuantos(it.valor.size) }

        Apartado.AVISAR_A_OTROS, Apartado.NO_TE_AVISA, Apartado.MAS -> null
    }
}

@StringRes
private fun valorDe(modo: Modo400): Int = when (modo) {
    Modo400.SILENCIAR -> R.string.valor_silenciarla
    Modo400.RECHAZAR -> R.string.valor_colgarla
    Modo400.AVISAR -> R.string.modo_avisar_titulo
}

@Composable
private fun cuantos(numeros: Int): String = if (numeros == 0) {
    stringResource(R.string.valor_ningun_numero)
} else {
    pluralStringResource(R.plurals.valor_numeros, numeros, numeros)
}

@Composable
private fun Fila(
    apartado: Apartado,
    valor: String?,
    junta: Boolean,
    alPulsar: () -> Unit,
) {
    val colores = Tema.colores
    DisposicionDeFila(
        Modifier
            .marcoDeFila(
                colores.superficie,
                alPulsar,
                alto = if (junta) 56.dp else ALTO_DE_FILA,
                margen = if (junta) 6.dp else MARGEN_DE_FILA,
            ).semantics(mergeDescendants = true) {},
        icono = { IconoEnCirculo(apartado.icono, colores.neutro, colores.secundario, DIAMETRO_DE_ICONO) },
        alFinal = {
            Icon(painterResource(R.drawable.ic_siguiente), contentDescription = null, Modifier.size(24.dp))
        },
    ) { modifier ->
        Column(modifier) {
            Text(stringResource(apartado.titulo), style = Letra.tituloTarjeta)
            valor?.let { Text(it, color = colores.secundario, style = Letra.cuerpo) }
        }
    }
}
