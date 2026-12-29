// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.tema

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val CONTRASTE_DE_TEXTO = 6.3f
private const val CONTRASTE_DE_BORDE = 3f

// Un fondo con sus tres canales por debajo se ve negro: 48 de 255.
private const val MINIMO_DE_UN_FONDO = 48 / 255f

private class Pareja(
    val nombre: String,
    val tinta: (Colores) -> Color,
    val fondo: (Colores) -> Color,
)

// Cada texto que pinta la app, sobre cada fondo en el que lo pinta.
private val TEXTOS =
    listOf(
        Pareja("tinta sobre fondo", { it.tinta }, { it.fondo }),
        Pareja("tinta sobre superficie", { it.tinta }, { it.superficie }),
        Pareja("tinta sobre neutro", { it.tinta }, { it.neutro }),
        Pareja("texto sobre fondo", { it.texto }, { it.fondo }),
        Pareja("texto sobre superficie", { it.texto }, { it.superficie }),
        Pareja("secundario sobre fondo", { it.secundario }, { it.fondo }),
        Pareja("secundario sobre superficie", { it.secundario }, { it.superficie }),
        Pareja("secundario sobre neutro", { it.secundario }, { it.neutro }),
        Pareja("sobreTinta sobre tinta", { it.sobreTinta }, { it.tinta }),
        Pareja("sobreAcento sobre acento", { it.sobreAcento }, { it.acento }),
        Pareja("acentoTexto sobre acentoSuave", { it.acentoTexto }, { it.acentoSuave }),
        Pareja("publicidadTinta sobre publicidadFondo", { it.publicidadTinta }, { it.publicidadFondo }),
        Pareja("bien sobre superficie", { it.bien }, { it.superficie }),
        Pareja("bienTinta sobre bienFondo", { it.bienTinta }, { it.bienFondo }),
    )

// Los contornos de botones, radios e interruptores, contra lo que los rodea.
private val BORDES =
    listOf(
        Pareja("borde sobre fondo", { it.borde }, { it.fondo }),
        Pareja("borde sobre superficie", { it.borde }, { it.superficie }),
        Pareja("control sobre superficie", { it.control }, { it.superficie }),
        Pareja("acentoTexto sobre superficie", { it.acentoTexto }, { it.superficie }),
        Pareja("acentoTexto sobre fondo", { it.acentoTexto }, { it.fondo }),
    )

// Cada botón relleno, contra cada fondo en el que la app lo pone.
private val RELLENOS =
    listOf(
        Pareja("acento sobre fondo", { it.acento }, { it.fondo }),
        Pareja("acento sobre superficie", { it.acento }, { it.superficie }),
        Pareja("acento sobre publicidadFondo", { it.acento }, { it.publicidadFondo }),
        Pareja("tinta sobre fondo", { it.tinta }, { it.fondo }),
    )

private val TEMAS = mapOf("claro" to coloresClaros, "oscuro" to coloresOscuros)

class TemaTest {
    @Test
    fun losTextosContrastanEnLosDosTemas() = comprobarContraste(TEXTOS, CONTRASTE_DE_TEXTO)

    @Test
    fun losBordesContrastanEnLosDosTemas() = comprobarContraste(BORDES, CONTRASTE_DE_BORDE)

    @Test
    fun losBotonesRellenosSeDistinguenDelFondo() = comprobarContraste(RELLENOS, CONTRASTE_DE_BORDE)

    @Test
    fun enOscuroNingunFondoEsNegroNiCasiNegro() {
        val fondos =
            with(coloresOscuros) { listOf(fondo, superficie, neutro, publicidadFondo, bienFondo, acentoSuave) }
        val negros = fondos.filter { maxOf(it.red, it.green, it.blue) < MINIMO_DE_UN_FONDO }
        assertEquals(emptyList(), negros)
    }

    @Test
    fun materialNoUsaColoresDeFueraDeLaPaleta() {
        TEMAS.forEach { (tema, colores) ->
            val paleta = tokens(colores)
            val velo = colores.tinta
            val ajenos = coloresDe(esquemaDe(colores, velo)).filterValues { it !in paleta }
            assertEquals(emptyMap(), ajenos, "Tema $tema")
        }
    }

    private fun comprobarContraste(
        parejas: List<Pareja>,
        minimo: Float,
    ) {
        val cortas =
            TEMAS.flatMap { (tema, colores) ->
                parejas
                    .map { it.nombre to contraste(it.tinta(colores), it.fondo(colores)) }
                    .filter { (_, contraste) -> contraste < minimo }
                    .map { (nombre, contraste) -> "$tema: $nombre, $contraste" }
            }
        assertTrue(cortas.isEmpty(), "Por debajo de $minimo: $cortas")
    }

    private fun contraste(
        uno: Color,
        otro: Color,
    ): Float {
        val (claro, oscuro) = listOf(uno.luminance(), otro.luminance()).sortedDescending()
        return (claro + 0.05f) / (oscuro + 0.05f)
    }

    // Por reflexión, para que entren también los colores que añada otra versión de Material.
    private fun tokens(colores: Colores): Set<Color> = coloresDe(colores, Colores::class.java).values.toSet()

    private fun coloresDe(esquema: ColorScheme): Map<String, Color> = coloresDe(esquema, ColorScheme::class.java)

    private fun coloresDe(
        objeto: Any,
        clase: Class<*>,
    ): Map<String, Color> = clase.declaredFields
        .filter { it.type == Long::class.javaPrimitiveType }
        .associate {
            it.isAccessible = true
            it.name to Color(it.getLong(objeto).toULong())
        }
}
