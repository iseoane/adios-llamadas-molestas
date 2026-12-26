// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.tema

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Los tokens de la paleta de docs/03-pantallas-fase1.md, con sus mismos nombres. */
data class Colores(
    val fondo: Color,
    val superficie: Color,
    val tinta: Color,
    val sobreTinta: Color,
    val texto: Color,
    val secundario: Color,
    val borde: Color,
    val separador: Color,
    val neutro: Color,
    val publicidadFondo: Color,
    val publicidadTinta: Color,
    val bien: Color,
    val bienFondo: Color,
    val bienTinta: Color,
    val control: Color,
    val acento: Color,
    val sobreAcento: Color,
    val acentoSuave: Color,
    val acentoTexto: Color,
    val resumenFondo: Color,
    val resumenTinta: Color,
)

internal val coloresClaros =
    Colores(
        fondo = Color(0xFFF4F5F7),
        superficie = Color(0xFFFFFFFF),
        tinta = Color(0xFF15181D),
        sobreTinta = Color(0xFFFFFFFF),
        texto = Color(0xFF2C3139),
        secundario = Color(0xFF3B414B),
        borde = Color(0xFF868E9A),
        separador = Color(0xFFE1E4E9),
        neutro = Color(0xFFE6E9EE),
        publicidadFondo = Color(0xFFFFE9D6),
        publicidadTinta = Color(0xFF8A3F00),
        bien = Color(0xFF155E46),
        bienFondo = Color(0xFFE3F1EA),
        bienTinta = Color(0xFF0F4A37),
        control = Color(0xFF5A6270),
        acento = Color(0xFF0B4F96),
        sobreAcento = Color(0xFFFFFFFF),
        acentoSuave = Color(0xFFE8EEF7),
        acentoTexto = Color(0xFF0B4F96),
        resumenFondo = Color(0xFF0B4F96),
        resumenTinta = Color(0xFFFFFFFF),
    )

internal val coloresOscuros =
    Colores(
        fondo = Color(0xFF111418),
        superficie = Color(0xFF1C2027),
        tinta = Color(0xFFECEFF3),
        sobreTinta = Color(0xFF111418),
        texto = Color(0xFFD5DAE1),
        secundario = Color(0xFFB4BBC6),
        borde = Color(0xFF727A87),
        separador = Color(0xFF2E343D),
        neutro = Color(0xFF2A3039),
        publicidadFondo = Color(0xFF3D2A17),
        publicidadTinta = Color(0xFFFFC48A),
        bien = Color(0xFF8FD9B6),
        bienFondo = Color(0xFF15322A),
        bienTinta = Color(0xFF9FE2C2),
        control = Color(0xFF9AA3AF),
        acento = Color(0xFF9CC3F5),
        sobreAcento = Color(0xFF111418),
        acentoSuave = Color(0xFF22324A),
        acentoTexto = Color(0xFF9CC3F5),
        resumenFondo = Color(0xFF0B4F96),
        resumenTinta = Color(0xFFFFFFFF),
    )

private val LocalColores = staticCompositionLocalOf { coloresClaros }

object Tema {
    val colores: Colores
        @Composable
        @ReadOnlyComposable
        get() = LocalColores.current
}

/**
 * El esquema de Material de cada tema. Da todos sus colores, porque el que falte toma uno de Material que no
 * está en la paleta. El [velo] oscurece lo que queda detrás de un diálogo, y es oscuro en los dos temas.
 */
internal fun esquemaDe(
    colores: Colores,
    velo: Color,
): ColorScheme = lightColorScheme(
    primary = colores.acento,
    onPrimary = colores.sobreAcento,
    primaryContainer = colores.acentoSuave,
    onPrimaryContainer = colores.acentoTexto,
    inversePrimary = colores.acentoSuave,
    secondary = colores.acento,
    onSecondary = colores.sobreAcento,
    secondaryContainer = colores.acentoSuave,
    onSecondaryContainer = colores.acentoTexto,
    tertiary = colores.acento,
    onTertiary = colores.sobreAcento,
    tertiaryContainer = colores.acentoSuave,
    onTertiaryContainer = colores.acentoTexto,
    background = colores.fondo,
    onBackground = colores.tinta,
    surface = colores.superficie,
    onSurface = colores.tinta,
    surfaceVariant = colores.neutro,
    onSurfaceVariant = colores.secundario,
    surfaceTint = colores.superficie,
    inverseSurface = colores.tinta,
    inverseOnSurface = colores.sobreTinta,
    error = colores.publicidadTinta,
    onError = colores.publicidadFondo,
    errorContainer = colores.publicidadFondo,
    onErrorContainer = colores.publicidadTinta,
    outline = colores.borde,
    outlineVariant = colores.separador,
    scrim = velo,
    surfaceBright = colores.superficie,
    surfaceDim = colores.fondo,
    surfaceContainer = colores.superficie,
    surfaceContainerHigh = colores.superficie,
    surfaceContainerHighest = colores.neutro,
    surfaceContainerLow = colores.superficie,
    surfaceContainerLowest = colores.superficie,
    primaryFixed = colores.acentoSuave,
    primaryFixedDim = colores.acentoSuave,
    onPrimaryFixed = colores.acentoTexto,
    onPrimaryFixedVariant = colores.acentoTexto,
    secondaryFixed = colores.acentoSuave,
    secondaryFixedDim = colores.acentoSuave,
    onSecondaryFixed = colores.acentoTexto,
    onSecondaryFixedVariant = colores.acentoTexto,
    tertiaryFixed = colores.acentoSuave,
    tertiaryFixedDim = colores.acentoSuave,
    onTertiaryFixed = colores.acentoTexto,
    onTertiaryFixedVariant = colores.acentoTexto,
)

private val esquemaClaro = esquemaDe(coloresClaros, velo = coloresClaros.tinta)

private val esquemaOscuro = esquemaDe(coloresOscuros, velo = coloresOscuros.fondo)

@Composable
fun TemaAdiosLlamadas(contenido: @Composable () -> Unit) {
    val oscuro = isSystemInDarkTheme()
    CompositionLocalProvider(LocalColores provides if (oscuro) coloresOscuros else coloresClaros) {
        MaterialTheme(colorScheme = if (oscuro) esquemaOscuro else esquemaClaro, content = contenido)
    }
}
