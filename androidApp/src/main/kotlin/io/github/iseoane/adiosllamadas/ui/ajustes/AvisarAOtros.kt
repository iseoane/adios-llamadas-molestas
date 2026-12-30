// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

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
import io.github.iseoane.adiosllamadas.ui.componentes.TarjetaInterruptor
import io.github.iseoane.adiosllamadas.ui.componentes.TextoDeFallo
import io.github.iseoane.adiosllamadas.ui.llamadas.Lectura

/** El interruptor de compartir. Encendido también mientras se pide, para que otra pulsación lo apague. */
@Composable
fun PantallaAvisarAOtros(
    estado: Lectura<EstadoCompartir>?,
    alCambiar: (Boolean) -> Unit,
    alVerQueSeComparte: () -> Unit,
    alVolver: () -> Unit,
) {
    val sinGuardar = (estado as? Lectura.Hecha)?.valor?.fallo == FalloCompartir.SIN_GUARDAR
    ApartadoDeAjuste(stringResource(R.string.apartado_avisar_a_otros), estado, sinGuardar, alVolver) {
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
    }
}
