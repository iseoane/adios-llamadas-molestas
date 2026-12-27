// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ayuda

import androidx.annotation.ArrayRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.MarcaMovil
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.ui.componentes.BotonContorno
import io.github.iseoane.adiosllamadas.ui.componentes.BotonPrincipal
import io.github.iseoane.adiosllamadas.ui.componentes.CirculoNumero
import io.github.iseoane.adiosllamadas.ui.componentes.PantallaConVolver
import io.github.iseoane.adiosllamadas.ui.componentes.Tarjeta
import io.github.iseoane.adiosllamadas.ui.componentes.TextoDeFallo
import io.github.iseoane.adiosllamadas.ui.llamadas.letraMuyGrande
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/**
 * Los pasos de [marca] para que el móvil no pare la app. Con [enBienvenida] se sale dejándola para otro
 * momento; desde Ajustes, volviendo.
 */
@Composable
fun PantallaAyuda(
    marca: MarcaMovil,
    sinAjustes: Boolean,
    alAbrirAjustes: () -> Unit,
    enBienvenida: Boolean,
    alSalir: () -> Unit,
) {
    val colores = Tema.colores
    PantallaConVolver(
        stringResource(R.string.ayuda_marca_titulo),
        alVolver = alSalir.takeUnless { enBienvenida },
    ) {
        Text(
            stringResource(R.string.ayuda_marca_para_que),
            Modifier.padding(horizontal = 4.dp),
            color = colores.texto,
            style = Letra.entrada,
        )
        stringArrayResource(pasosDe(marca)).forEachIndexed { indice, paso -> Paso(indice + 1, paso) }
        Text(
            stringResource(R.string.ayuda_marca_nombres),
            Modifier.padding(horizontal = 4.dp),
            color = colores.secundario,
            style = Letra.cuerpo,
        )
        if (sinAjustes) TextoDeFallo(stringResource(R.string.ayuda_marca_sin_ajustes))
        BotonPrincipal(stringResource(R.string.ayuda_marca_abrir), alAbrirAjustes)
        if (enBienvenida) {
            BotonContorno(stringResource(R.string.ahora_no), icono = null, alSalir, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun Paso(
    numero: Int,
    texto: String,
) {
    Tarjeta {
        // TalkBack lee el número y el paso de una vez.
        val juntos = Modifier.semantics(mergeDescendants = true) {}
        if (letraMuyGrande()) {
            // Al lado del número, las palabras largas no caben enteras.
            Column(juntos, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CirculoNumero(numero)
                Text(texto, style = Letra.cuerpo)
            }
        } else {
            Row(juntos) {
                CirculoNumero(numero)
                Text(texto, Modifier.padding(start = 12.dp), style = Letra.cuerpo)
            }
        }
    }
}

@ArrayRes
private fun pasosDe(marca: MarcaMovil) = when (marca) {
    MarcaMovil.SAMSUNG -> R.array.ayuda_pasos_samsung
    MarcaMovil.XIAOMI -> R.array.ayuda_pasos_xiaomi
    MarcaMovil.OPPO -> R.array.ayuda_pasos_oppo
    MarcaMovil.MOTOROLA -> R.array.ayuda_pasos_motorola
    MarcaMovil.HONOR -> R.array.ayuda_pasos_honor
    MarcaMovil.OTRA -> R.array.ayuda_pasos_generales
}
