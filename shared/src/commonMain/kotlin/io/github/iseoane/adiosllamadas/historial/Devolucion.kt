// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.historial

import io.github.iseoane.adiosllamadas.NivelAviso
import io.github.iseoane.adiosllamadas.Plazos
import io.github.iseoane.adiosllamadas.conConversacion
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoSaliente
import io.github.iseoane.adiosllamadas.sePuntua
import kotlin.time.Instant

/**
 * Si se puede decir qué pasó al devolver la llamada de [datos]: solo de un móvil o un fijo que sonó con
 * aviso, y mientras no haya una [marca] del usuario sobre su número, que ya decide. «No lo sé» no lo es.
 */
fun admiteDevolucion(
    datos: DatosEvento,
    marca: Respuesta?,
): Boolean = sePuntua(datos.tipoNumero) &&
    datos.nivel != NivelAviso.NINGUNO &&
    !datos.modoAplicado.frena &&
    (marca == null || marca == Respuesta.NO_LO_SE)

/**
 * Si lo que el usuario dijo de la devolución cambiaría el aviso de una llamada que llegara [ahora]. No lo
 * hace si hablaron poco, si la llamada es demasiado antigua para el motor o si ya hubo una conversación
 * con el número, que pesa más que no haber podido hablar.
 */
fun Detalle.cuentaLaDevolucion(ahora: Instant): Boolean {
    val desdeMs = (ahora - Plazos.HISTORIAL_PUNTUACION).toEpochMilliseconds()
    val recientes = (otras + llamada).filter { it.datos.instanteMs >= desdeMs }
    return when (llamada.datos.resultadoSaliente) {
        null, ResultadoSaliente.DESCONOCIDO -> false

        ResultadoSaliente.CONVERSACION -> llamada in recientes

        ResultadoSaliente.SIN_RESPUESTA, ResultadoSaliente.SIN_TONO ->
            llamada in recientes && recientes.none { it.conConversacion }
    }
}
