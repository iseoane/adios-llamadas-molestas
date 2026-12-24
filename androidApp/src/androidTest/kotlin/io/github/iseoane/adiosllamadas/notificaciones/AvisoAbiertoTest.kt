// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.notificaciones

import android.content.Intent
import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AvisoAbiertoTest {
    private fun deUnAviso() = Intent().setData(Uri.parse("adiosllamadas://llamada/1"))

    @Test
    fun conIdentificadorSeAbreEsaLlamada() {
        val intent = deUnAviso().putExtra("id_llamada", 7L)

        assertEquals(AvisoAbierto(7), Notificaciones.avisoAbierto(intent))
    }

    @Test
    fun sinIdentificadorOConUnoQueNoValeNoHayLlamada() {
        val sinIdentificador = AvisoAbierto(null)

        assertEquals(sinIdentificador, Notificaciones.avisoAbierto(deUnAviso()))
        assertEquals(sinIdentificador, Notificaciones.avisoAbierto(deUnAviso().putExtra("id_llamada", 0L)))
        assertEquals(sinIdentificador, Notificaciones.avisoAbierto(deUnAviso().putExtra("id_llamada", "siete")))
    }

    @Test
    fun elLanzadorNoEsUnAviso() {
        assertNull(Notificaciones.avisoAbierto(Intent(Intent.ACTION_MAIN)))
    }
}
