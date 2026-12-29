// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import io.github.iseoane.adiosllamadas.Categoria
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days

class ConsultasHistorialTest {
    private val repositorio =
        RepositorioLlamadas(crearBaseDatos(driverEnMemoria()), Dispatchers.Unconfined)

    @Test
    fun elHistorialVaDeLaMasRecienteALaMasAntiguaConLimite() = runBlocking {
        val antigua = repositorio.guardar(datos("400123456", instanteMs = 1_000))
        val reciente = repositorio.guardar(datos("612345678", instanteMs = 3_000))
        val media = repositorio.guardar(datos("912345678", instanteMs = 2_000))
        val simultanea = repositorio.guardar(datos("712345678", instanteMs = 3_000))

        assertEquals(
            listOf(simultanea, reciente, media, antigua),
            repositorio.recientes(10).first().map { it.id },
        )
        assertEquals(listOf(simultanea, reciente), repositorio.recientes(2).first().map { it.id })
    }

    @Test
    fun otrasLlamadasPorElNumeroNacionalAunqueElTextoCambie() = runBlocking {
        val referencia = guardarYLeer("612345678")
        val conPrefijo = repositorio.guardar(datos("+34 612 345 678", instanteMs = 1_000))
        val posterior = repositorio.guardar(datos("612345678", instanteMs = 2_000))
        repositorio.guardar(datos("612345679"))

        val otras = repositorio.otrasDelMismoNumero(referencia).first()

        assertEquals(listOf(posterior, conPrefijo), otras.map { it.id })
    }

    @Test
    fun sinNumeroNacionalSeComparaElTextoOriginal() = runBlocking {
        val referencia = guardarYLeer("+351912345678")
        val igual = repositorio.guardar(datos("+351912345678"))
        repositorio.guardar(datos("+351912345679"))
        // Mismo texto, pero con número nacional: no es la misma clave.
        repositorio.guardar(datos("+351912345678").copy(numeroNacional = "912345678"))

        assertEquals(listOf(igual), repositorio.otrasDelMismoNumero(referencia).first().map { it.id })
    }

    @Test
    fun unNumeroOcultoNuncaCoincideConOtro() = runBlocking {
        val oculta = guardarYLeer(null)
        val vacia = guardarYLeer("")
        repositorio.guardar(datos(null))
        repositorio.guardar(datos(""))

        assertNull(vacia.datos.numeroOriginal)
        assertEquals(emptyList(), repositorio.otrasDelMismoNumero(oculta).first())
        assertEquals(emptyList(), repositorio.otrasDelMismoNumero(vacia).first())
    }

    @Test
    fun cuentaLos400DesdeUnInstantePorModoAplicado() = runBlocking {
        val ahora = 30.days.inWholeMilliseconds
        val desde = ahora - 7.days.inWholeMilliseconds
        repositorio.guardar(datos("400123456", instanteMs = desde - 1))
        repositorio.guardar(datos("400123456", instanteMs = desde))
        repositorio.guardar(datos("400654321", instanteMs = ahora))
        val avisada = datos("400654321", instanteMs = ahora).copy(modoAplicado = ModoAplicado.AVISAR)
        repositorio.guardar(avisada)
        repositorio.guardar(datos("612345678", instanteMs = ahora))
        // Uno que el usuario dijo que no era publicidad.
        val conocido = datos("400123456", instanteMs = ahora)
        repositorio.guardar(conocido.copy(categoria = Categoria.NINGUNA, modoAplicado = ModoAplicado.NINGUNO))

        val cuenta = repositorio.comercialesPorModoDesde(desde).first()

        assertEquals(mapOf(ModoAplicado.SILENCIAR to 2, ModoAplicado.AVISAR to 1), cuenta)
    }

    private suspend fun guardarYLeer(numero: String?): EventoLlamada {
        val id = repositorio.guardar(datos(numero))
        return repositorio.porId(id).first()!!
    }
}
