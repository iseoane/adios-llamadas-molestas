// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

/** Reconoce las llamadas comerciales por su prefijo 400. */
object ReglaPrefijoComercial : Regla {
    override val id = "prefijo_comercial"

    override fun evaluar(
        llamada: LlamadaEntrante,
        contexto: ContextoRegla,
    ): ResultadoRegla? {
        if (llamada.numero.tipo != TipoNumero.COMERCIAL_400) return null
        return ResultadoRegla(
            puntuacion = MotorReglas.PUNTUACION_MAXIMA,
            motivos = listOf(Motivos.PREFIJO_COMERCIAL),
            categoria = Categoria.COMERCIAL,
        )
    }
}
