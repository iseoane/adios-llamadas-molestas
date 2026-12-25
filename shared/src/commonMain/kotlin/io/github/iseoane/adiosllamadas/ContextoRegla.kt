// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import io.github.iseoane.adiosllamadas.datos.EtiquetaUsuario
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import kotlin.time.Clock
import kotlin.time.Instant

/** Acceso de solo lectura al historial para las reglas. */
interface ContextoRegla {
    val ahora: Instant

    /** Las llamadas desde [desde], incluido, de la más reciente a la más antigua. */
    fun eventosDesde(desde: Instant): List<EventoLlamada>

    /** La respuesta más reciente sobre [numeroNacional] que diga algo, sin contar «No lo sé»; nulo si no hay. */
    fun respuestaPara(numeroNacional: String): EtiquetaUsuario?
}

/** Para evaluar reglas que no consultan el historial, sin abrir la base. */
internal object ContextoSinHistorial : ContextoRegla {
    override val ahora: Instant get() = Clock.System.now()

    override fun eventosDesde(desde: Instant): List<EventoLlamada> = emptyList()

    override fun respuestaPara(numeroNacional: String): EtiquetaUsuario? = null
}
