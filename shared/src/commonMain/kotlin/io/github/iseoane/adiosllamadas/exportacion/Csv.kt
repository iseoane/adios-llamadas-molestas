// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.exportacion

// Con ella, Excel reconoce el fichero como UTF-8.
private const val MARCA_UTF8 = '\uFEFF'
private const val SEPARADOR = ";"
private const val FIN_DE_LINEA = "\r\n"

// Con uno de estos al principio, una hoja de cálculo toma la celda por una fórmula.
private const val INICIOS_DE_FORMULA = "=+-@\t\r"

// Con más cifras, una hoja de cálculo redondea.
private const val CIFRAS_EXACTAS = 15

/** Escribe la [cabecera] y las [filas] como un CSV que una hoja de cálculo en español abre en columnas. */
fun Appendable.escribirCsv(
    cabecera: List<String>,
    filas: List<FilaExportada>,
) {
    append(MARCA_UTF8)
    linea(cabecera)
    filas.forEach { fila ->
        linea(fila.celdas.map { if (it == fila.numero) protegerCifras(it) else it })
    }
}

private fun Appendable.linea(celdas: List<String>) {
    celdas.joinTo(this, SEPARADOR) { "\"${neutralizar(it).replace("\"", "\"\"")}\"" }
    append(FIN_DE_LINEA)
}

// El apóstrofo delante hace que la hoja de cálculo la lea como texto.
private fun neutralizar(celda: String): String {
    val pareceFormula = celda.isNotEmpty() && celda.first() in INICIOS_DE_FORMULA
    return if (pareceFormula) "'$celda" else celda
}

// Un número sin grupos, como «0033…», perdería los ceros o las últimas cifras al leerlo como cantidad.
private fun protegerCifras(numero: String): String {
    val soloCifras = numero.isNotEmpty() && numero.all { it.isDigit() }
    val perderia = soloCifras && (numero.startsWith('0') || numero.length > CIFRAS_EXACTAS)
    return if (perderia) "'$numero" else numero
}
