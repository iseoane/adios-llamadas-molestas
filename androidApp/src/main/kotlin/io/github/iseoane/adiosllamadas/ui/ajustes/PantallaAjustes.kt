// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.datos.Modo400
import io.github.iseoane.adiosllamadas.ui.bienvenida.EstadoBienvenida
import io.github.iseoane.adiosllamadas.ui.componentes.BotonContorno
import io.github.iseoane.adiosllamadas.ui.componentes.ExplicacionBloqueos
import io.github.iseoane.adiosllamadas.ui.componentes.Opcion
import io.github.iseoane.adiosllamadas.ui.componentes.PantallaConVolver
import io.github.iseoane.adiosllamadas.ui.componentes.TextoDeFallo
import io.github.iseoane.adiosllamadas.ui.llamadas.Lectura
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/** La pantalla de ajustes. Con [ajustes] nulo, porque aún se están leyendo, no sale ningún modo. */
@Composable
fun PantallaAjustes(
    ajustes: Lectura<Ajustes>?,
    sinGuardar: Set<Ajuste>,
    permisos: EstadoBienvenida,
    silenciados: EstadoSilenciados,
    acciones: AccionesAjustes,
) {
    PantallaConVolver(stringResource(R.string.ajustes), acciones.volver) {
        when (ajustes) {
            is Lectura.Hecha -> {
                Modos(ajustes.valor.modo400, acciones.elegirModo)
                if (Ajuste.MODO_400 in sinGuardar) FalloAlGuardar()
                Desconocidos(ajustes.valor.avisarDesconocidos, permisos, acciones.avisarDeDesconocidos)
                if (Ajuste.AVISAR_DESCONOCIDOS in sinGuardar) FalloAlGuardar()
            }

            Lectura.Fallida -> Text(stringResource(R.string.ajustes_fallo_al_leer), style = Letra.dato)

            null -> Unit
        }
        // Sin poder leer los ajustes las llamadas suenan: no se dice que la app protege.
        Proteccion(permisos, todoLeido = ajustes is Lectura.Hecha, acciones.pedirPermiso)
        BotonContorno(
            stringResource(R.string.ayuda_marca_titulo),
            icono = null,
            acciones.verAyuda,
            Modifier.fillMaxWidth(),
        )
        BotonContorno(
            stringResource(R.string.exportar_titulo),
            icono = null,
            acciones.exportar,
            Modifier.fillMaxWidth(),
        )
        // Debajo de los ajustes: una lista larga no los empuja fuera de la vista.
        Silenciados(silenciados, acciones.dejarDeSilenciar)
        ExplicacionBloqueos()
        Text(
            stringResource(R.string.no_envia_nada),
            Modifier.padding(horizontal = 4.dp),
            color = Tema.colores.secundario,
            style = Letra.cuerpo,
        )
        BotonContorno(
            stringResource(R.string.acerca_titulo),
            R.drawable.ic_informacion,
            acciones.verAcerca,
            Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun FalloAlGuardar() {
    TextoDeFallo(stringResource(R.string.fallo_al_guardar))
}

@Composable
private fun Modos(
    elegido: Modo400,
    alElegir: (Modo400) -> Unit,
) {
    Text(
        stringResource(R.string.ajustes_pregunta),
        Modifier.padding(horizontal = 4.dp).semantics { heading() },
        style = Letra.tituloTarjeta,
    )
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Modo400.entries.forEach { modo ->
            val (titulo, explicacion) = textosDe(modo)
            Opcion(
                stringResource(titulo),
                elegida = modo == elegido,
                alElegir = { alElegir(modo) },
                explicacion = stringResource(explicacion),
            )
        }
    }
}

private fun textosDe(modo: Modo400): Pair<Int, Int> = when (modo) {
    Modo400.SILENCIAR -> R.string.modo_silenciar_titulo to R.string.modo_silenciar_explicacion
    Modo400.RECHAZAR -> R.string.modo_rechazar_titulo to R.string.modo_rechazar_explicacion
    Modo400.AVISAR -> R.string.modo_avisar_titulo to R.string.modo_avisar_explicacion
}
