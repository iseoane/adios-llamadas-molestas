// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.exportacion

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.ui.graphics.toArgb
import io.github.iseoane.adiosllamadas.ui.tema.coloresClaros
import java.io.OutputStream

// A4 apaisado, en puntos: las siete columnas caben con letra de 11.
private const val ANCHO_PAGINA = 842
private const val ALTO_PAGINA = 595
private const val MARGEN = 36f
private const val ANCHO_UTIL = ANCHO_PAGINA - 2 * MARGEN

private const val LETRA_TITULO = 18f
private const val LETRA = 11f
private const val MARGEN_CELDA = 4f
private const val SEPARACION = 8f
private const val ALTO_PIE = 24f
private const val GROSOR_LINEA = 0.75f

// Lo que se reparte cada columna del ancho útil, en el orden de las columnas.
@Suppress("MagicNumber") // Puntos de cada columna.
private val PESOS = floatArrayOf(128f, 40f, 112f, 110f, 92f, 92f, 118f)

/** Lo que va encima de la tabla en la primera página, además del título. */
class PortadaPdf(
    val titulo: String,
    val datos: List<String>,
    val reclamarTitulo: String,
    val reclamar: List<String>,
    val pagina: (Int) -> String,
)

/** Lo que ha quedado en una página: cuántas [filas] y dónde acaba la última, en puntos desde arriba. */
data class PaginaPdf(
    val filas: Int,
    val abajo: Float,
)

/**
 * Escribe las [filas] como una tabla que repite la cabecera en cada página y no corta ninguna fila.
 * [comprobar] se llama antes de cada fila, para poder dejarlo a medias. Devuelve lo que lleva cada página.
 */
fun escribirPdf(
    salida: OutputStream,
    portada: PortadaPdf,
    columnas: List<String>,
    filas: List<FilaExportada>,
    comprobar: () -> Unit = {},
): List<PaginaPdf> {
    val documento = PdfDocument()
    try {
        val tabla = TablaPdf(documento, portada, columnas)
        filas.forEach {
            comprobar()
            tabla.anadir(it.celdas)
        }
        val paginas = tabla.cerrar()
        documento.writeTo(salida)
        return paginas
    } finally {
        documento.close()
    }
}

private class TablaPdf(
    private val documento: PdfDocument,
    private val portada: PortadaPdf,
    private val columnas: List<String>,
) {
    private val tinta = coloresClaros.tinta.toArgb()
    private val letra = letraDe(LETRA)
    private val negrita = letraDe(LETRA, Typeface.DEFAULT_BOLD)
    private val linea =
        Paint().apply {
            color = coloresClaros.borde.toArgb()
            strokeWidth = GROSOR_LINEA
        }
    private val anchos = PESOS.map { it * ANCHO_UTIL / PESOS.sum() }

    private val terminadas = mutableListOf<PaginaPdf>()
    private var filasEnPagina = 0
    private var pagina = empezarPagina()
    private var y = dibujarPortada(pagina.canvas)

    fun anadir(celdas: List<String>) {
        val fila = maquetar(celdas, letra)
        val alto = altoDe(fila)
        // Una fila que no cabe ni en una página vacía se dibuja igualmente.
        if (y + alto > ALTO_PAGINA - MARGEN - ALTO_PIE && filasEnPagina > 0) {
            terminarPagina()
            pagina = empezarPagina()
            y = dibujarCabecera(pagina.canvas, MARGEN)
        }
        dibujar(pagina.canvas, fila, y)
        y += alto
        filasEnPagina++
    }

    fun cerrar(): List<PaginaPdf> {
        terminarPagina()
        return terminadas
    }

    private fun empezarPagina(): PdfDocument.Page {
        filasEnPagina = 0
        val datos = PdfDocument.PageInfo.Builder(ANCHO_PAGINA, ALTO_PAGINA, terminadas.size + 1).create()
        return documento.startPage(datos)
    }

    private fun terminarPagina() {
        terminadas.add(PaginaPdf(filasEnPagina, y))
        val numero = maquetar(portada.pagina(terminadas.size), letra, ANCHO_UTIL, centrado = true)
        pagina.canvas.escribir(numero, MARGEN, ALTO_PAGINA - MARGEN - numero.height)
        documento.finishPage(pagina)
    }

    // Devuelve dónde empiezan las filas.
    private fun dibujarPortada(lienzo: Canvas): Float {
        var alto = MARGEN
        fun parrafo(
            texto: String,
            conLetra: TextPaint,
            despues: Float = 0f,
        ) {
            val maqueta = maquetar(texto, conLetra, ANCHO_UTIL)
            lienzo.escribir(maqueta, MARGEN, alto)
            alto += maqueta.height + despues
        }
        parrafo(portada.titulo, letraDe(LETRA_TITULO, Typeface.DEFAULT_BOLD), SEPARACION)
        portada.datos.forEach { parrafo(it, letra) }
        alto += SEPARACION
        parrafo(portada.reclamarTitulo, negrita)
        portada.reclamar.forEach { parrafo(it, letra) }
        return dibujarCabecera(lienzo, alto + SEPARACION)
    }

    private fun dibujarCabecera(
        lienzo: Canvas,
        arriba: Float,
    ): Float {
        val cabecera = maquetar(columnas, negrita)
        dibujar(lienzo, cabecera, arriba)
        return arriba + altoDe(cabecera)
    }

    private fun maquetar(
        celdas: List<String>,
        conLetra: TextPaint,
    ) = celdas.mapIndexed { columna, texto -> maquetar(texto, conLetra, anchos[columna] - 2 * MARGEN_CELDA) }

    private fun altoDe(fila: List<StaticLayout>) = fila.maxOf { it.height } + 2 * MARGEN_CELDA

    private fun dibujar(
        lienzo: Canvas,
        fila: List<StaticLayout>,
        arriba: Float,
    ) {
        var x = MARGEN
        fila.forEachIndexed { columna, maqueta ->
            lienzo.escribir(maqueta, x + MARGEN_CELDA, arriba + MARGEN_CELDA)
            x += anchos[columna]
        }
        val abajo = arriba + altoDe(fila)
        lienzo.drawLine(MARGEN, abajo, MARGEN + ANCHO_UTIL, abajo, linea)
    }

    private fun letraDe(
        tamano: Float,
        estilo: Typeface = Typeface.DEFAULT,
    ) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = tinta
        textSize = tamano
        typeface = estilo
    }
}

private fun maquetar(
    texto: String,
    letra: TextPaint,
    ancho: Float,
    centrado: Boolean = false,
): StaticLayout {
    val alineacion = if (centrado) Layout.Alignment.ALIGN_CENTER else Layout.Alignment.ALIGN_NORMAL
    return StaticLayout.Builder.obtain(texto, 0, texto.length, letra, ancho.toInt()).setAlignment(alineacion).build()
}

private fun Canvas.escribir(
    maqueta: StaticLayout,
    x: Float,
    y: Float,
) {
    save()
    translate(x, y)
    maqueta.draw(this)
    restore()
}
