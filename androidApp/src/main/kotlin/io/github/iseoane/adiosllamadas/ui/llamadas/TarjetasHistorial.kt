// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.historial.ResumenSemanal
import io.github.iseoane.adiosllamadas.ui.bienvenida.EstadoBienvenida
import io.github.iseoane.adiosllamadas.ui.bienvenida.EstadoPaso
import io.github.iseoane.adiosllamadas.ui.componentes.BotonContorno
import io.github.iseoane.adiosllamadas.ui.componentes.BotonPrincipal
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

internal val DIAMETRO_DE_ICONO = 44.dp

internal val ALTO_DE_FILA = 72.dp
internal val MARGEN_DE_FILA = 12.dp

private val FORMA_DE_FILA = RoundedCornerShape(18.dp)

/** El fondo y la zona táctil de una fila del historial; sin [alPulsar], no se puede pulsar. */
internal fun Modifier.marcoDeFila(
    color: Color,
    alPulsar: (() -> Unit)?,
    contorno: BorderStroke? = null,
    alto: Dp = ALTO_DE_FILA,
    margen: Dp = MARGEN_DE_FILA,
): Modifier = fillMaxWidth()
    .clip(FORMA_DE_FILA)
    .background(color)
    .then(if (contorno == null) Modifier else Modifier.border(contorno, FORMA_DE_FILA))
    .then(if (alPulsar == null) Modifier else Modifier.clickable(role = Role.Button, onClick = alPulsar))
    .heightIn(min = alto)
    .padding(horizontal = 14.dp, vertical = margen)

/** El icono a la izquierda del texto; con la letra muy grande, encima, para que el número no se parta. */
@Composable
internal fun DisposicionDeFila(
    modifier: Modifier,
    icono: @Composable () -> Unit,
    alFinal: @Composable () -> Unit = {},
    textos: @Composable (Modifier) -> Unit,
) {
    if (letraMuyGrande()) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                icono()
                alFinal()
            }
            textos(Modifier)
        }
    } else {
        Row(modifier, Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            icono()
            textos(Modifier.weight(1f))
            alFinal()
        }
    }
}

@Composable
private fun Siguiente() {
    Icon(painterResource(R.drawable.ic_siguiente), contentDescription = null, Modifier.size(24.dp))
}

/**
 * Si la app protege y cuánto ha frenado esta semana. Sin el rol o sin algún permiso lo dice y lleva a
 * Ajustes. Con [resumen] nulo, porque no se han podido leer las llamadas, no cuenta nada.
 */
@Composable
internal fun TarjetaEstado(
    permisos: EstadoBienvenida,
    resumen: ResumenSemanal?,
    alAjustes: () -> Unit,
) {
    val colores = Tema.colores
    val sinRol = permisos.filtrar != EstadoPaso.HECHO
    val completa = permisos.completa
    val tinta = if (completa) colores.bienTinta else colores.publicidadTinta
    val titulo =
        when {
            sinRol -> R.string.proteccion_desactivada
            completa -> R.string.proteccion_activada
            else -> R.string.falta_permiso
        }
    val marco =
        Modifier
            .marcoDeFila(
                if (completa) colores.bienFondo else colores.publicidadFondo,
                alPulsar = alAjustes.takeUnless { completa },
            ).semantics(mergeDescendants = true) {}
    DisposicionDeFila(
        marco,
        icono = {
            val dibujo = if (completa) R.drawable.ic_proteccion else R.drawable.ic_sospechosa
            Icon(painterResource(dibujo), contentDescription = null, Modifier.size(32.dp), tint = tinta)
        },
    ) { modifier ->
        Column(modifier) {
            Text(stringResource(titulo), color = tinta, style = Letra.tituloTarjeta)
            if (sinRol) {
                Text(stringResource(R.string.toca_activar), color = tinta, style = Letra.cuerpo)
            } else {
                resumen?.let { Recuento(it, tinta) }
                if (!completa) Text(stringResource(R.string.toca_revisar), color = tinta, style = Letra.cuerpo)
            }
        }
    }
}

@Composable
private fun Recuento(
    resumen: ResumenSemanal,
    tinta: Color,
) {
    val frenadas =
        if (resumen.frenadas > 0) {
            pluralStringResource(R.plurals.resumen_frenadas, resumen.frenadas, resumen.frenadas)
        } else {
            stringResource(R.string.resumen_ninguna_frenada)
        }
    Text(frenadas, color = tinta, style = Letra.cuerpo)
    if (resumen.sonaron > 0) {
        val sonaron = pluralStringResource(R.plurals.resumen_sonaron, resumen.sonaron, resumen.sonaron)
        Text(sonaron, color = tinta, style = Letra.cuerpo)
    }
}

/** Lo que se puede hacer en «Mis llamadas». */
class AccionesHistorial(
    val abrir: (Long) -> Unit,
    val llegarAlFinal: () -> Unit,
    val ajustes: () -> Unit,
)

/** Lo que se puede hacer con la tarjeta que ofrece avisar a otros usuarios. */
class OfertaDeAvisar(
    val alVer: () -> Unit,
    val alDejarlo: () -> Unit,
)

@Composable
internal fun TarjetaAvisar(oferta: OfertaDeAvisar) {
    val colores = Tema.colores
    Column(
        Modifier.marcoDeFila(colores.superficie, alPulsar = null, BorderStroke(2.5.dp, colores.acento)),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DisposicionDeFila(
            Modifier.fillMaxWidth(),
            icono = { IconoEnCirculo(R.drawable.ic_personas, colores.bienFondo, colores.bienTinta, DIAMETRO_DE_ICONO) },
        ) { modifier -> Text(stringResource(R.string.avisar_pregunta), modifier, style = Letra.tituloTarjeta) }
        // Con la letra muy grande, uno debajo de otro, para que no se partan las palabras.
        if (letraMuyGrande()) {
            BotonPrincipal(stringResource(R.string.ver), oferta.alVer)
            BotonContorno(stringResource(R.string.ahora_no), icono = null, oferta.alDejarlo, Modifier.fillMaxWidth())
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                BotonPrincipal(stringResource(R.string.ver), oferta.alVer, Modifier.weight(1f))
                BotonContorno(stringResource(R.string.ahora_no), icono = null, oferta.alDejarlo, Modifier.weight(1f))
            }
        }
    }
}

/** «¿Quién era?» sobre [llamada]: lleva a su detalle, donde se responde. */
@Composable
internal fun AccesoPregunta(
    llamada: EventoLlamada,
    alPulsar: () -> Unit,
) {
    val colores = Tema.colores
    val marco =
        Modifier
            .marcoDeFila(colores.superficie, alPulsar, BorderStroke(2.5.dp, colores.acento))
            .semantics(mergeDescendants = true) {}
    DisposicionDeFila(
        marco,
        icono = { IconoEnCirculo(R.drawable.ic_pregunta, colores.neutro, colores.secundario, DIAMETRO_DE_ICONO) },
        alFinal = { Siguiente() },
    ) { modifier ->
        Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.quien_era), style = Letra.tituloTarjeta)
            Text(numeroDeFila(llamada.datos), color = colores.secundario, style = Letra.cuerpo)
        }
    }
}

/** El número de una llamada como se ve en el historial; de uno oculto, que lo es. */
@Composable
internal fun numeroDeFila(datos: DatosEvento): String {
    val numero = numeroEnPantalla(datos.numeroNacional, datos.numeroOriginal)
    return numero.ifEmpty { stringResource(R.string.numero_oculto) }
}
