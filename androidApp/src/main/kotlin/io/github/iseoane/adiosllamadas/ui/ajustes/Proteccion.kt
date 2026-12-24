// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.ui.bienvenida.EstadoBienvenida
import io.github.iseoane.adiosllamadas.ui.bienvenida.EstadoPaso
import io.github.iseoane.adiosllamadas.ui.bienvenida.Paso
import io.github.iseoane.adiosllamadas.ui.bienvenida.textos
import io.github.iseoane.adiosllamadas.ui.componentes.BotonPrincipal
import io.github.iseoane.adiosllamadas.ui.componentes.Tarjeta
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/** Si la app protege y, si no, qué falta y cómo concederlo. */
@Composable
internal fun Proteccion(
    permisos: EstadoBienvenida,
    todoLeido: Boolean,
    alPedir: (Paso) -> Unit,
) {
    val sinRol = permisos.filtrar != EstadoPaso.HECHO
    val faltan = Paso.entries.filter { it != Paso.FILTRAR && permisos[it] != EstadoPaso.HECHO }
    if (sinRol) SinRol(permisos.filtrar, alPedir = { alPedir(Paso.FILTRAR) })
    if (faltan.isNotEmpty()) PermisosQueFaltan(faltan, permisos, alPedir)
    if (!sinRol && faltan.isEmpty() && todoLeido) Protegido()
}

@Composable
private fun SinRol(
    estado: EstadoPaso,
    alPedir: () -> Unit,
) {
    val colores = Tema.colores
    Tarjeta(color = colores.publicidadFondo) {
        Column(Modifier.semantics(mergeDescendants = true) { heading() }) {
            Text(
                stringResource(R.string.proteccion_desactivada),
                color = colores.publicidadTinta,
                style = Letra.tituloTarjeta,
            )
            Text(
                stringResource(R.string.proteccion_desactivada_explicacion),
                color = colores.publicidadTinta,
                style = Letra.cuerpo,
            )
        }
        Conceder(estado, R.string.activar, alPedir, colorTexto = colores.publicidadTinta)
    }
}

@Composable
private fun PermisosQueFaltan(
    faltan: List<Paso>,
    permisos: EstadoBienvenida,
    alPedir: (Paso) -> Unit,
) {
    Tarjeta {
        Text(
            stringResource(R.string.falta_permiso),
            Modifier.semantics { heading() },
            style = Letra.tituloTarjeta,
        )
        faltan.forEach { paso ->
            val textos = textos(paso)
            Column(
                Modifier.padding(top = 8.dp).semantics(mergeDescendants = true) {},
            ) {
                Text(stringResource(textos.titulo), style = Letra.dato)
                Text(stringResource(efectoDeFaltar(paso)), color = Tema.colores.secundario, style = Letra.cuerpo)
            }
            Conceder(permisos[paso], textos.boton, alPedir = { alPedir(paso) })
        }
    }
}

/** El botón que concede lo que falta, o lo que hay que saber antes de pulsarlo. */
@Composable
private fun Conceder(
    estado: EstadoPaso,
    @StringRes boton: Int,
    alPedir: () -> Unit,
    colorTexto: Color = Tema.colores.tinta,
) {
    when (estado) {
        EstadoPaso.HECHO -> Unit

        EstadoPaso.PENDIENTE -> BotonPrincipal(stringResource(boton), alPedir)

        EstadoPaso.EN_AJUSTES -> {
            Text(stringResource(R.string.bienvenida_en_ajustes), color = colorTexto, style = Letra.cuerpo)
            BotonPrincipal(stringResource(R.string.abrir_ajustes), alPedir)
        }

        EstadoPaso.NO_DISPONIBLE ->
            Text(stringResource(R.string.bienvenida_sin_filtrado), color = colorTexto, style = Letra.cuerpo)
    }
}

@StringRes
private fun efectoDeFaltar(paso: Paso): Int = when (paso) {
    Paso.CONTACTOS -> R.string.sin_contactos_efecto
    Paso.AVISOS -> R.string.sin_avisos_efecto
    Paso.LLAMADAS -> R.string.sin_llamadas_efecto
    Paso.FILTRAR -> R.string.proteccion_desactivada_explicacion
}

@Composable
private fun Protegido() {
    val colores = Tema.colores
    Row(
        modifier =
        Modifier
            .fillMaxWidth()
            .background(colores.bienFondo, RoundedCornerShape(20.dp))
            .padding(16.dp)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(R.drawable.ic_proteccion),
            contentDescription = null,
            modifier = Modifier.size(32.dp),
            tint = colores.bienTinta,
        )
        Column {
            Text(stringResource(R.string.proteccion_activada), color = colores.bienTinta, style = Letra.tituloTarjeta)
            Text(
                stringResource(R.string.proteccion_activada_explicacion),
                color = colores.bienTinta,
                style = Letra.cuerpo,
            )
        }
    }
}
