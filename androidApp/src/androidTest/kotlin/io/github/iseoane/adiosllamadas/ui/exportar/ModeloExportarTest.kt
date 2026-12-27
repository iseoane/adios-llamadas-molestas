// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.exportar

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.test.platform.app.InstrumentationRegistry
import io.github.iseoane.adiosllamadas.exportacion.Exportacion
import io.github.iseoane.adiosllamadas.exportacion.FormatoExportacion
import io.github.iseoane.adiosllamadas.exportacion.PeriodoExportacion
import io.github.iseoane.adiosllamadas.ui.esperarHasta
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class ModeloExportarTest {
    private val instrumentacion = InstrumentationRegistry.getInstrumentation()
    private val pedidas = mutableListOf<Pair<PeriodoExportacion, FormatoExportacion>>()
    private var respuesta = CompletableDeferred<Exportacion>()
    private val modelo =
        ModeloExportar(
            { periodo, formato ->
                pedidas += periodo to formato
                respuesta.await()
            },
            SavedStateHandle(),
        )

    @After
    fun cancelar() = modelo.viewModelScope.cancel()

    private fun enPantalla(accion: () -> Unit) = instrumentacion.runOnMainSync(accion)

    @Test
    fun mientrasPreparaNiCambiaLaEleccionNiPideOtroFichero() {
        enPantalla {
            modelo.compartir()
            modelo.elegirPeriodo(PeriodoExportacion.TODAS)
            modelo.elegirFormato(FormatoExportacion.CSV)
            modelo.compartir()
        }
        respuesta.complete(Exportacion.SinLlamadas)
        esperarHasta { modelo.fase == Fase.SinLlamadas }

        assertEquals(listOf(PeriodoExportacion.TREINTA_DIAS to FormatoExportacion.PDF), pedidas)
        assertEquals(PeriodoExportacion.TREINTA_DIAS, modelo.periodo.value)
    }

    @Test
    fun siFallaSePuedeRepetir() {
        respuesta.completeExceptionally(IOException("disco"))
        enPantalla { modelo.compartir() }
        esperarHasta { modelo.fase == Fase.Fallida }

        respuesta = CompletableDeferred(Exportacion.SinLlamadas)
        enPantalla { modelo.compartir() }
        esperarHasta { modelo.fase == Fase.SinLlamadas }

        assertEquals(2, pedidas.size)
    }

    @Test
    fun elegirOtraCosaQuitaElMensaje() {
        respuesta.complete(Exportacion.SinLlamadas)
        enPantalla { modelo.compartir() }
        esperarHasta { modelo.fase == Fase.SinLlamadas }

        enPantalla { modelo.elegirPeriodo(PeriodoExportacion.TODAS) }

        assertEquals(Fase.Elegir, modelo.fase)
        assertEquals(PeriodoExportacion.TODAS, modelo.periodo.value)
    }
}
