// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.tema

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
    )

private val LocalColores = staticCompositionLocalOf { coloresClaros }

object Tema {
    val colores: Colores
        @Composable
        @ReadOnlyComposable
        get() = LocalColores.current
}

@Composable
fun TemaAdiosLlamadas(contenido: @Composable () -> Unit) {
    val colores = coloresClaros
    // Los componentes de Material que no reciben un color toman estos.
    val esquema =
        lightColorScheme(
            primary = colores.acento,
            onPrimary = colores.sobreAcento,
            background = colores.fondo,
            onBackground = colores.tinta,
            surface = colores.superficie,
            onSurface = colores.tinta,
            onSurfaceVariant = colores.secundario,
            outline = colores.borde,
            outlineVariant = colores.separador,
        )
    CompositionLocalProvider(LocalColores provides colores) {
        MaterialTheme(colorScheme = esquema, content = contenido)
    }
}
