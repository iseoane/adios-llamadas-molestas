// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.tema

import android.content.res.Configuration
import android.view.ContextThemeWrapper
import androidx.compose.ui.graphics.toArgb
import androidx.test.platform.app.InstrumentationRegistry
import io.github.iseoane.adiosllamadas.R
import org.junit.Assert.assertEquals
import org.junit.Test

/** Lo que se ve antes de que Compose dibuje, y en los avisos, sale de los recursos y no de [Colores]. */
class RecursosDeArranqueTest {
    @Test
    fun enClaroSonLosDeLaPaleta() = comprobar(Configuration.UI_MODE_NIGHT_NO, coloresClaros, barrasClaras = true)

    @Test
    fun enOscuroSonLosDeLaPaleta() = comprobar(Configuration.UI_MODE_NIGHT_YES, coloresOscuros, barrasClaras = false)

    private fun comprobar(
        modoNoche: Int,
        colores: Colores,
        barrasClaras: Boolean,
    ) {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val configuracion = Configuration(app.resources.configuration)
        configuracion.uiMode = configuracion.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv() or modoNoche
        val contexto = ContextThemeWrapper(app.createConfigurationContext(configuracion), R.style.Tema_AdiosLlamadas)
        mapOf(
            R.color.acento to colores.acento,
            R.color.fondo to colores.fondo,
            R.color.tinta to colores.tinta,
            R.color.neutro to colores.neutro,
            R.color.publicidadFondo to colores.publicidadFondo,
            R.color.publicidadTinta to colores.publicidadTinta,
        ).forEach { (recurso, token) ->
            assertEquals(app.resources.getResourceEntryName(recurso), token.toArgb(), contexto.getColor(recurso))
        }
        val atributos =
            intArrayOf(android.R.attr.windowLightStatusBar, android.R.attr.windowLightNavigationBar)
        val valores = contexto.obtainStyledAttributes(atributos)
        atributos.indices.forEach { assertEquals(barrasClaras, valores.getBoolean(it, !barrasClaras)) }
        valores.recycle()
    }
}
