// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.acerca

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.RawRes
import androidx.annotation.StringRes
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
    val avisos =
        listOf(
            aviso(R.string.acerca_icono_titulo, R.string.acerca_icono, R.raw.licencia_fluent_emoji),
            aviso(R.string.acerca_botones_titulo, R.string.acerca_botones, R.raw.licencia_feather),
            aviso(R.string.acerca_threeten_titulo, R.string.acerca_threeten, R.raw.licencia_threeten),
            aviso(
                R.string.acerca_bibliotecas_titulo,
                R.string.acerca_bibliotecas,
                R.raw.avisos_kotlin,
                R.raw.licencia_apache,
            ),
            aviso(R.string.acerca_gpl_titulo, R.string.acerca_gpl, R.raw.licencia_gpl),
        )
    val repositorio = stringResource(R.string.acerca_repositorio)
    PantallaAcerca(
        version = version,
        avisos = avisos,
        alVerCodigo = { contexto.abrirEnElNavegador(repositorio) },
        alVolver = alVolver,
    )
}

@Composable
private fun aviso(
    @StringRes titulo: Int,
    @StringRes entrada: Int,
    @RawRes vararg textos: Int,
): AvisoLegal {
    val contexto = LocalContext.current
    val licencia = remember { textos.joinToString("\n\n") { contexto.leerTexto(it) } }
    return AvisoLegal(stringResource(titulo), stringResource(entrada), licencia)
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
