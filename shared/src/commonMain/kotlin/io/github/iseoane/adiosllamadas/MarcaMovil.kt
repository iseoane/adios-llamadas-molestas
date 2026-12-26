// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

/**
 * Las marcas con pasos propios en la ayuda para que el móvil no pare la app (`docs/notas-marcas.md`).
 * [nombres] son los que declara Android, en minúsculas.
 */
enum class MarcaMovil(
    private val nombres: Set<String>,
) {
    SAMSUNG(setOf("samsung")),
    XIAOMI(setOf("xiaomi", "redmi", "poco")),
    OPPO(setOf("oppo", "realme", "oneplus")),
    MOTOROLA(setOf("motorola")),
    HONOR(setOf("honor")),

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
