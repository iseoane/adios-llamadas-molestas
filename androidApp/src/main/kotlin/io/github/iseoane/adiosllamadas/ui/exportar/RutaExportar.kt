// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.exportar

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.iseoane.adiosllamadas.AplicacionAdiosLlamadas
import io.github.iseoane.adiosllamadas.ETIQUETA_REGISTRO
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.exportacion.Exportacion

/** Une la pantalla de exportar con el historial y con el selector del sistema. */
@Composable
fun RutaExportar(alVolver: () -> Unit) {
    val contexto = LocalContext.current
    val aplicacion = contexto.applicationContext as AplicacionAdiosLlamadas
    val modelo =
        viewModel {
            ModeloExportar(aplicacion.dependencias.exportador::exportar, createSavedStateHandle())
        }
    val periodo by modelo.periodo.collectAsStateWithLifecycle()
    val formato by modelo.formato.collectAsStateWithLifecycle()
    val fase = modelo.fase
    PantallaExportar(
        periodo,
        formato,
        fase,
        AccionesExportar(modelo::elegirPeriodo, modelo::elegirFormato, modelo::compartir, alVolver),
    )
    LaunchedEffect(fase) {
        if (fase is Fase.PorCompartir) modelo.compartido(compartir(contexto, fase.fichero))
    }
}

// Devuelve si se ha abierto el selector. La app elegida solo recibe permiso para leer ese fichero.
internal fun compartir(
    contexto: Context,
    fichero: Exportacion.Creada,
): Boolean {
    val envio =
        Intent(Intent.ACTION_SEND)
            .setType(fichero.formato.tipoMime)
            .putExtra(Intent.EXTRA_STREAM, fichero.uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    // Con los datos aquí, el permiso llega también a la vista previa del selector.
    envio.clipData = ClipData.newRawUri(null, fichero.uri)
    val selector = Intent.createChooser(envio, contexto.getString(R.string.exportar_elegir_app))
    return runCatching { contexto.startActivity(selector) }
        .onFailure { Log.w(ETIQUETA_REGISTRO, "Fallo al compartir: ${it.javaClass.name}") }
        .isSuccess
}
