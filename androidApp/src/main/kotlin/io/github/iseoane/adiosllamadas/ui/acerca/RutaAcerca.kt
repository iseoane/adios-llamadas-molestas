// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.acerca

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import io.github.iseoane.adiosllamadas.R

/** Une «Acerca de la app» con la versión instalada, las licencias y el navegador. */
@Composable
fun RutaAcerca(alVolver: () -> Unit) {
    val contexto = LocalContext.current
    val version = remember { contexto.packageManager.getPackageInfo(contexto.packageName, 0).versionName.orEmpty() }
    val avisoFluentEmoji = remember { contexto.leerTexto(R.raw.licencia_fluent_emoji) }
    val licenciaApache = remember { contexto.leerTexto(R.raw.licencia_apache) }
    val repositorio = stringResource(R.string.acerca_repositorio)
    PantallaAcerca(
        version = version,
        avisoFluentEmoji = avisoFluentEmoji,
        licenciaApache = licenciaApache,
        alVerCodigo = { contexto.abrirEnElNavegador(repositorio) },
        alVolver = alVolver,
    )
}

// El enlace lo abre el navegador: la app no usa internet.
private fun Context.abrirEnElNavegador(direccion: String): Boolean = try {
    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(direccion)))
    true
} catch (_: ActivityNotFoundException) {
    false
}

private fun Context.leerTexto(
    @RawRes recurso: Int,
): String = resources.openRawResource(recurso).bufferedReader().use { it.readText() }
