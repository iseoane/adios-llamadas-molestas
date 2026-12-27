// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class ExportacionTest {
    private val baseDatos = crearBaseDatos(driverEnMemoria())
    private val repositorio = RepositorioLlamadas(baseDatos, Dispatchers.Unconfined)

    private suspend fun guardar(
        numero: String,
        instanteMs: Long,
    ) = repositorio.guardar(datos(numero, instanteMs))

    private fun responder(
        id: Long,
        respuesta: Respuesta,
    ) = baseDatos.etiquetaUsuarioQueries.insertar(id, null, respuesta, 0, 0, false)

    private suspend fun leidas(desdeMs: Long) = repositorio.paraExportar(desdeMs) { datos, respuesta ->
        Triple(datos.numeroNacional, datos.instanteMs, respuesta)
    }

    @Test
    fun salenDesdeElInicioIncluidoDeLaMasRecienteALaMasAntiguaConSuRespuesta() = runBlocking {
        guardar("612345678", 999)
        val primera = guardar("612345678", 1_000)
        guardar("400123456", 2_000)
        responder(primera, Respuesta.PUBLICIDAD)

        assertEquals(
            listOf(
                Triple("400123456", 2_000L, null),
                Triple("612345678", 1_000L, Respuesta.PUBLICIDAD),
            ),
            leidas(1_000),
        )
        assertEquals(3, leidas(Long.MIN_VALUE).size)
    }

    @Test
    fun sinLlamadasEnElPeriodoNoSaleNinguna() = runBlocking {
        guardar("612345678", 10)

        assertEquals(emptyList(), leidas(11))
    }
}
