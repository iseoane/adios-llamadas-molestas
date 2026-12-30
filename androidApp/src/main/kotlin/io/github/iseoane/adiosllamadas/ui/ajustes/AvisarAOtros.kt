// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.envio.EstadoCompartir
import io.github.iseoane.adiosllamadas.envio.FalloCompartir
import io.github.iseoane.adiosllamadas.ui.avisar.EnlaceQueSeComparte
import io.github.iseoane.adiosllamadas.ui.componentes.BotonContorno
import io.github.iseoane.adiosllamadas.ui.componentes.BotonPrincipal
import io.github.iseoane.adiosllamadas.ui.componentes.Enlace
import io.github.iseoane.adiosllamadas.ui.componentes.PantallaConVolver
import io.github.iseoane.adiosllamadas.ui.componentes.Tarjeta
import io.github.iseoane.adiosllamadas.ui.componentes.TarjetaInterruptor
import io.github.iseoane.adiosllamadas.ui.componentes.TextoDeFallo
import io.github.iseoane.adiosllamadas.ui.componentes.anunciado
import io.github.iseoane.adiosllamadas.ui.llamadas.Lectura
import io.github.iseoane.adiosllamadas.ui.tema.Letra
import io.github.iseoane.adiosllamadas.ui.tema.Tema

/**
 * El interruptor de compartir y lo que se hace con lo ya compartido. Encendido también mientras se pide, para
 * que otra pulsación lo apague.
 */
@Composable
fun PantallaAvisarAOtros(
    estado: Lectura<EstadoCompartir>?,
    alCambiar: (Boolean) -> Unit,
    alVerQueSeComparte: () -> Unit,
    alBorrar: () -> Unit,
    alVolver: () -> Unit,
) {
    val leido = (estado as? Lectura.Hecha)?.valor
    val sinGuardar = leido?.fallo == FalloCompartir.SIN_GUARDAR
    val borrar: (@Composable ColumnScope.() -> Unit)? =
        if (leido?.hayQueBorrar == true) {
            { Enlace(stringResource(R.string.avisar_borrar_enlace), Tema.colores.secundario, alBorrar) }
        } else {
            null
        }
    val titulo = stringResource(R.string.avisar_titulo)
    ApartadoDeAjuste(titulo, estado, sinGuardar, alVolver, abajo = borrar) {
        val debajo =
            when {
                it.pidiendo -> R.string.un_momento
                it.codigoNoVale -> R.string.avisar_codigo_caducado
                else -> null
            }
        TarjetaInterruptor(
            stringResource(R.string.avisar_interruptor),
            it.compartiendo || it.pidiendo,
            debajo?.let { texto -> stringResource(texto) },
            alCambiar,
            // TalkBack dice lo que cambia sin que se vuelva a pulsar.
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        if (it.fallo == FalloCompartir.MAS_TARDE) TextoDeFallo(stringResource(R.string.avisar_mas_tarde))
        EnlaceQueSeComparte(alVerQueSeComparte)
        if (it.porBorrar) TarjetaDeBorrado(stringResource(R.string.avisar_borrado_pendiente))
        if (it.borrado) TarjetaDeBorrado(stringResource(R.string.avisar_borrado))
    }
}

/** Cómo va el borrado. TalkBack la lee en cuanto sale o cambia. */
@Composable
private fun TarjetaDeBorrado(texto: String) {
    Tarjeta(Modifier.anunciado(texto).semantics(mergeDescendants = true) {}, color = Tema.colores.neutro) {
        Text(texto, style = Letra.cuerpo)
    }
}

/** La confirmación antes de borrar lo compartido. */
@Composable
fun PantallaBorrarCompartido(
    alBorrar: () -> Unit,
    alNoBorrar: () -> Unit,
) {
    PantallaConVolver(
        stringResource(R.string.avisar_borrar_titulo),
        alNoBorrar,
        conFoco = true,
        abajo = {
            BotonPrincipal(stringResource(R.string.avisar_borrar_no), alNoBorrar)
            BotonContorno(stringResource(R.string.avisar_borrar_si), icono = null, alBorrar, Modifier.fillMaxWidth())
        },
    ) {
        Text(stringResource(R.string.avisar_borrar_frase), color = Tema.colores.texto, style = Letra.entrada)
    }
}
