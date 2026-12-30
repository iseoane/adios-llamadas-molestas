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

    /** La respuesta más reciente sobre el número de [llamada] que diga algo, sin contar «No lo sé»; nulo si no hay. */
    fun respuestaPara(llamada: LlamadaEntrante): EtiquetaUsuario?

    /**
     * Si el número de [llamada] está entre los que marcaron otras personas y esa lista cuenta ahora. Solo se
     * pide de las llamadas ya respondidas, y es falso si no se puede saber.
     */
    fun enLista(llamada: LlamadaEntrante): Boolean
}

/** Para evaluar reglas que no consultan el historial, sin abrir la base. */
internal object ContextoSinHistorial : ContextoRegla {
    override val ahora: Instant get() = Clock.System.now()

    override fun eventosDesde(desde: Instant): List<EventoLlamada> = emptyList()

    override fun respuestaPara(llamada: LlamadaEntrante): EtiquetaUsuario? = null

    override fun enLista(llamada: LlamadaEntrante): Boolean = false
}
