// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.bienvenida

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PreferenciasBienvenidaTest {
    private val contexto = InstrumentationRegistry.getInstrumentation().targetContext
    private val guardadas = contexto.getSharedPreferences("bienvenida", Context.MODE_PRIVATE)

    @Before
    @After
    fun borrar() {
        guardadas.edit().clear().commit()
    }

    // Otro objeto, como al volver a abrir la app.
    private fun leidas() = PreferenciasBienvenida(contexto)

    @Test
    fun laAyudaQuedaPendienteAlTerminarHastaQueSeCierra() {
        leidas().terminar()

        assertTrue(leidas().terminada)
        assertTrue(leidas().ayudaPendiente)

        leidas().cerrarAyuda()

        assertFalse(leidas().ayudaPendiente)
    }

    @Test
    fun siLaBienvenidaVuelveASalirLaAyudaNoSeRepite() {
        leidas().terminar()
        leidas().cerrarAyuda()

        leidas().terminar()

        assertFalse(leidas().ayudaPendiente)
    }

    @Test
    fun loDecididoSobreAvisarSeRecuerda() {
        leidas().terminar()
        assertFalse(leidas().avisarDecidido)

        leidas().decidirAvisar()
        // Perder el rol y repetir la bienvenida no vuelve a preguntar.
        leidas().terminar()

        assertTrue(leidas().avisarDecidido)
    }

    @Test
    fun aQuienActualizaNoLeSaleSola() {
        // Lo que dejó guardado la fase 1.
        guardadas.edit().putBoolean("terminada", true).commit()

        leidas().terminar()

        assertFalse(leidas().ayudaPendiente)
    }
}
