// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.avisar

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.iseoane.adiosllamadas.envio.ResultadoActivar
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ModeloAvisarTest {
    // Lo que se ha pedido activar, con el código, y lo que aún no ha contestado.
    private val pedidos = mutableListOf<String?>()
    private var respuesta = CompletableDeferred<ResultadoActivar>()
    private var apagados = 0
    private var borrados = 0
    private var decisiones = 0

    private val modelo = nuevoModelo()

    private fun nuevoModelo(soloCodigo: Boolean = false) = ModeloAvisar(
        PeticionesAvisar(
            activar = {
                pedidos += it
                respuesta.await()
            },
            desactivar = { apagados++ },
            borrados = { borrados },
        ),
        ambito = CoroutineScope(Dispatchers.Unconfined),
        alDecidir = { decisiones++ },
        alFallar = {},
        soloCodigo = soloCodigo,
    )

    private fun contestar(resultado: ResultadoActivar) {
        respuesta.complete(resultado)
        respuesta = CompletableDeferred()
    }

    private fun cerrarPantalla() {
        val pantalla = ViewModelStore()
        ViewModelProvider.create(pantalla, viewModelFactory { initializer { modelo } })[ModeloAvisar::class]
        pantalla.clear()
    }

    private fun pedirCodigo() {
        modelo.avisar()
        contestar(ResultadoActivar.HACE_FALTA_CODIGO)
    }

    @Test
    fun sinPulsarSiNoSePideNada() {
        modelo.verDetalle()
        assertTrue(modelo.atras())
        assertFalse(modelo.atras())
        assertEquals(0, decisiones)

        modelo.ahoraNo()

        assertEquals(emptyList(), pedidos)
        assertEquals(1, decisiones)
    }

    // Android puede cerrar la app en las gracias y volver a abrirla en la pregunta.
    @Test
    fun ahoraNoApagaAunqueNoSeEsteEsperando() {
        modelo.ahoraNo()

        assertEquals(1, apagados)
    }

    @Test
    fun cerrarLaPantallaMientrasEsperaApagaYNoDecide() {
        modelo.avisar()

        cerrarPantalla()
        assertEquals(1, apagados)
        contestar(ResultadoActivar.ACTIVADO)

        assertEquals(0, decisiones)
    }

    @Test
    fun cerrarLaPantallaConElSiConseguidoNoLoApaga() {
        modelo.avisar()
        contestar(ResultadoActivar.ACTIVADO)

        cerrarPantalla()

        assertEquals(0, apagados)
        assertEquals(1, decisiones)
    }

    @Test
    fun activadoDaLasGraciasYDecide() {
        modelo.avisar()
        assertTrue(modelo.esperando)
        modelo.avisar()

        contestar(ResultadoActivar.ACTIVADO)

        assertEquals(listOf<String?>(null), pedidos)
        assertEquals(PasoAvisar.GRACIAS, modelo.paso)
        assertEquals(1, decisiones)
    }

    @Test
    fun elCodigoSeAdmiteConMinusculasYEspacios() {
        pedirCodigo()
        assertEquals(PasoAvisar.CODIGO, modelo.paso)
        modelo.codigo = " k7qm 2xpa "

        modelo.seguir()
        contestar(ResultadoActivar.ACTIVADO)

        assertEquals(listOf(null, "K7QM2XPA"), pedidos)
        assertEquals(PasoAvisar.GRACIAS, modelo.paso)
    }

    @Test
    fun unCodigoCortoNoSePreguntaAlServidor() {
        pedirCodigo()
        modelo.codigo = "K7QM 2XP"

        modelo.seguir()

        assertEquals(listOf<String?>(null), pedidos)
        assertEquals(FalloAvisar.CODIGO_NO_VALE, modelo.fallo)
    }

    @Test
    fun loQueNoSaleBienSeDiceYNoDecide() {
        pedirCodigo()
        modelo.codigo = "K7QM2XPB"
        modelo.seguir()
        contestar(ResultadoActivar.CODIGO_NO_VALE)
        assertEquals(FalloAvisar.CODIGO_NO_VALE, modelo.fallo)

        modelo.seguir()
        contestar(ResultadoActivar.REPETIR_MAS_TARDE)

        assertEquals(FalloAvisar.MAS_TARDE, modelo.fallo)
        assertEquals(PasoAvisar.CODIGO, modelo.paso)
        assertEquals(0, decisiones)
    }

    @Test
    fun ahoraNoMientrasEsperaDejaCompartirApagado() {
        modelo.avisar()

        modelo.ahoraNo()
        assertEquals(1, apagados)
        contestar(ResultadoActivar.ACTIVADO)

        assertEquals(PasoAvisar.PREGUNTA, modelo.paso)
        assertEquals(1, decisiones)
    }

    @Test
    fun atrasMientrasEsperaApagaYNoDecide() {
        pedirCodigo()
        modelo.codigo = "K7QM2XPA"
        modelo.seguir()

        assertTrue(modelo.atras())
        assertEquals(1, apagados)
        contestar(ResultadoActivar.ACTIVADO)

        assertEquals(PasoAvisar.PREGUNTA, modelo.paso)
        assertFalse(modelo.esperando)
        assertEquals(0, decisiones)
    }

    @Test
    fun siSePideBorrarMientrasEsperaNiPideCodigoNiDaLasGracias() {
        listOf(ResultadoActivar.HACE_FALTA_CODIGO, ResultadoActivar.ACTIVADO).forEach {
            modelo.avisar()
            borrados++

            contestar(it)

            assertEquals(PasoAvisar.PREGUNTA, modelo.paso)
            assertEquals(FalloAvisar.MAS_TARDE, modelo.fallo)
        }
        assertEquals(0, decisiones)
    }

    @Test
    fun desdeAjustesEmpiezaEnElCodigoYAlConseguirloNoDaLasGracias() {
        val modelo = nuevoModelo(soloCodigo = true)
        assertEquals(PasoAvisar.CODIGO, modelo.paso)
        modelo.codigo = "K7QM2XPA"

        modelo.seguir()
        contestar(ResultadoActivar.ACTIVADO)

        assertTrue(modelo.conseguido)
        assertEquals(PasoAvisar.CODIGO, modelo.paso)
        assertEquals(1, decisiones)
    }

    @Test
    fun desdeAjustesAtrasSaleDeLaPantallaYNoEnciende() {
        val modelo = nuevoModelo(soloCodigo = true)
        modelo.codigo = "K7QM2XPA"
        modelo.seguir()

        assertFalse(modelo.atras())
        contestar(ResultadoActivar.ACTIVADO)

        assertEquals(1, apagados)
        assertFalse(modelo.conseguido)
    }
}
