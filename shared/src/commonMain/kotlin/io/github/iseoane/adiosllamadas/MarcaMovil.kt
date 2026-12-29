// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

/**
 * Las marcas con pasos propios en la ayuda para que el móvil no pare la app (`docs/notas-marcas.md`).
 * [nombres] son los que declara Android, en minúsculas. [inicioAutomatico]: sus pasos nombran ese ajuste, que
 * Android no deja leer y que hace falta además de quitar el límite de batería.
 */
enum class MarcaMovil(
    private val nombres: Set<String>,
    val inicioAutomatico: Boolean = false,
) {
    SAMSUNG(setOf("samsung")),
    XIAOMI(setOf("xiaomi", "redmi", "poco"), inicioAutomatico = true),
    OPPO(setOf("oppo", "realme", "oneplus"), inicioAutomatico = true),
    MOTOROLA(setOf("motorola")),
    HONOR(setOf("honor")),
    VIVO(setOf("vivo"), inicioAutomatico = true),

    /** Cualquier otra: pasos generales. */
    OTRA(emptySet()),
    ;

    companion object {
        /**
         * La del móvil, a partir de `Build.MANUFACTURER` y `Build.BRAND`. La marca manda sobre el fabricante:
         * hay móviles Honor que declaran otro.
         */
        fun de(
            fabricante: String,
            marca: String,
        ): MarcaMovil = porNombre(marca) ?: porNombre(fabricante) ?: OTRA

        private fun porNombre(nombre: String) = entries.firstOrNull { nombre.lowercase() in it.nombres }
    }
}
