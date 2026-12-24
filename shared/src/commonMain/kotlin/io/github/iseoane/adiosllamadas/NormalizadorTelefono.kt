// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

/** Limpia y clasifica números de teléfono según las reglas de la numeración española. */
object NormalizadorTelefono {
    private const val PREFIJO_ESPANA = "34"
    private const val LONGITUD_NACIONAL = 9
    private const val SEPARADORES = "-.()"

    private val oculto = NumeroNormalizado(null, null, TipoNumero.OCULTO)
    private val desconocido = NumeroNormalizado(null, null, TipoNumero.DESCONOCIDO)

    fun normalizar(entrada: String?): NumeroNormalizado {
        val limpio = entrada.orEmpty().filterNot(::esSeparador)
        return when {
            limpio.isEmpty() -> oculto

            limpio.startsWith("+") -> conPrefijoInternacional(limpio.removePrefix("+"))

            limpio.startsWith("00") -> conPrefijoInternacional(limpio.removePrefix("00"))

            // Sin «+» ni «00», el 34 solo es el prefijo si detrás queda un número nacional completo.
            limpio.length == PREFIJO_ESPANA.length + LONGITUD_NACIONAL && limpio.startsWith(PREFIJO_ESPANA) ->
                nacional(limpio.removePrefix(PREFIJO_ESPANA))

            else -> nacional(limpio)
        }
    }

    // Los espacios duros no cuentan como espacio en blanco en todas las plataformas, pero sí son
    // separadores de la categoría Unicode.
    private fun esSeparador(caracter: Char): Boolean {
        val esEspacio = caracter.isWhitespace() || caracter.category == CharCategory.SPACE_SEPARATOR
        return esEspacio || caracter in SEPARADORES
    }

    private fun conPrefijoInternacional(numero: String) = when {
        !sonDigitos(numero) -> desconocido
        numero.startsWith(PREFIJO_ESPANA) -> nacional(numero.removePrefix(PREFIJO_ESPANA))
        else -> NumeroNormalizado(null, "+$numero", TipoNumero.INTERNACIONAL)
    }

    private fun nacional(numero: String): NumeroNormalizado {
        if (numero.length != LONGITUD_NACIONAL || !sonDigitos(numero)) return desconocido
        val tipo = clasificar(numero)
        return if (tipo == TipoNumero.DESCONOCIDO) {
            desconocido
        } else {
            NumeroNormalizado(numero, "+$PREFIJO_ESPANA$numero", tipo)
        }
    }

    // El orden importa: 800, 900, 80x y 90x son casos particulares de los que empiezan por 8 o 9.
    private fun clasificar(numero: String) = when {
        numero.startsWith("400") -> TipoNumero.COMERCIAL_400
        numero.startsWith("6") -> TipoNumero.MOVIL
        numero.take(2) in "71".."74" -> TipoNumero.MOVIL
        numero.startsWith("800") || numero.startsWith("900") -> TipoNumero.GRATUITO
        numero.startsWith("80") || numero.startsWith("90") -> TipoNumero.TARIFA_ESPECIAL
        numero.startsWith("8") || numero.startsWith("9") -> TipoNumero.GEOGRAFICO
        else -> TipoNumero.DESCONOCIDO
    }

    // Char.isDigit admite dígitos de otras escrituras, que no forman un número marcable.
    private fun sonDigitos(texto: String) = texto.isNotEmpty() && texto.all { it in '0'..'9' }
}
