// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.historial

import io.github.iseoane.adiosllamadas.NivelAviso
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.sePuntua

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
