// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.componentes

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/**
 * El botón que abre y cierra lo que va debajo de él. TalkBack lee si está abierto. Delante del [titulo] puede
 * llevar un [icono].
 */
@Composable
internal fun CabeceraDesplegable(
    titulo: String,
    abierto: Boolean,
    alCambiar: (Boolean) -> Unit,
    @DrawableRes icono: Int? = null,
) {
    val estado = stringResource(if (abierto) R.string.desplegado else R.string.plegado)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Tema.colores.superficie)
            .clickable(role = Role.Button) { alCambiar(!abierto) }
            .semantics {
                stateDescription = estado
                if (abierto) {
                    collapse {
                        alCambiar(false)
                        true
                    }
                } else {
                    expand {
                        alCambiar(true)
                        true
                    }
                }
            }.heightIn(min = 60.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icono?.let { Icon(painterResource(it), contentDescription = null, Modifier.size(24.dp)) }
        Text(titulo, Modifier.weight(1f), style = Letra.boton)
        Icon(
            painterResource(R.drawable.ic_siguiente),
            contentDescription = null,
            Modifier.size(22.dp).rotate(if (abierto) GIRO_ABIERTO else 0f),
        )
    }
}

private const val GIRO_ABIERTO = 90f
