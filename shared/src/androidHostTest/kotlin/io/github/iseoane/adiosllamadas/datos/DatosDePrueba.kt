// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.Motivos
import io.github.iseoane.adiosllamadas.NormalizadorTelefono
import io.github.iseoane.adiosllamadas.TipoNumero

/** Lo que guardaría la app de una llamada de [numeroOriginal]. */
fun datos(
    numeroOriginal: String?,
    instanteMs: Long = 0,
): DatosEvento {
    val numero = NormalizadorTelefono.normalizar(numeroOriginal)
    val comercial = numero.tipo == TipoNumero.COMERCIAL_400
    return DatosEvento(
        numeroOriginal = numeroOriginal,
        numeroNacional = numero.nacional,
        tipoNumero = numero.tipo,
        direccion = Direccion.ENTRANTE,
        instanteMs = instanteMs,
        timbreMs = null,
        resultado = if (comercial) ResultadoLlamada.SILENCIADA else ResultadoLlamada.DESCONOCIDO,
        modoAplicado = if (comercial) ModoAplicado.SILENCIAR else ModoAplicado.NINGUNO,
        puntuacion = if (comercial) 100 else 0,
        categoria = if (comercial) Categoria.COMERCIAL else Categoria.NINGUNA,
        motivos = if (comercial) listOf(Motivos.PREFIJO_COMERCIAL) else emptyList(),
    )
}
