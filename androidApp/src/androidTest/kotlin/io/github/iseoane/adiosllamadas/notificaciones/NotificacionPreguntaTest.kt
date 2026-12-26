// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.notificaciones

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.os.Build
import android.os.SystemClock
import android.service.notification.StatusBarNotification
import androidx.test.platform.app.InstrumentationRegistry
import io.github.iseoane.adiosllamadas.Aviso
import io.github.iseoane.adiosllamadas.AvisoPregunta
import io.github.iseoane.adiosllamadas.TipoAviso
import io.github.iseoane.adiosllamadas.datos.ResultadoRespuesta
import io.github.iseoane.adiosllamadas.historial.Conversacion
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

private const val PLAZO_MS = 5_000L

// Android descarta actualizaciones si una app envía más de cinco por segundo.
private const val PAUSA_MS = 700L
private const val TITULO = "¿Quién te ha llamado?"

class NotificacionPreguntaTest {
    private val instrumentacion = InstrumentationRegistry.getInstrumentation()
    private val contexto = instrumentacion.targetContext
    private val gestor = contexto.getSystemService(NotificationManager::class.java)
    private val pregunta = NotificacionPregunta(contexto)
    private val avisos = Notificaciones(contexto)

    // Horas de ahora, porque el sistema rechaza los avisos muy antiguos, y distintas en cada prueba.
    private val ahoraMs = System.currentTimeMillis()

    @Before
    fun preparar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permiso = Manifest.permission.POST_NOTIFICATIONS
            instrumentacion.uiAutomation.grantRuntimePermission(contexto.packageName, permiso)
        }
        gestor.cancelAll()
    }

    @After
    fun limpiar() = gestor.cancelAll()

    private fun preguntar(
        id: Long,
        numero: String = "612 345 678",
    ) = pregunta.preguntar(AvisoPregunta(id, numero, Conversacion.Hablada(7), instanteMs = id))

    private val StatusBarNotification.titulo get() = notification.extras.getString(Notification.EXTRA_TITLE)
    private val StatusBarNotification.texto get() = notification.extras.getString(Notification.EXTRA_TEXT)

    // El sistema tarda en reflejar los cambios.
    private fun <T> esperar(
        esperado: T,
        visto: () -> T,
    ) {
        val fin = SystemClock.uptimeMillis() + PLAZO_MS
        while (visto() != esperado && SystemClock.uptimeMillis() < fin) SystemClock.sleep(50)
        assertEquals(esperado, visto())
        SystemClock.sleep(PAUSA_MS)
    }

    private fun esperar(vararg esperados: Pair<String?, String?>) = esperar(esperados.toSet(), ::vistos)

    private fun esperarResumen(titulo: String?) = esperar(titulo) {
        gestor.activeNotifications.find { it.id == ID_RESUMEN }?.titulo
    }

    private fun vistos() = gestor.activeNotifications.filter { it.id == ID_AVISO }.map { it.titulo to it.texto }.toSet()

    @Test
    fun soloDaLasGraciasSiSeHaGuardado() {
        preguntar(ahoraMs + 1)
        esperar(TITULO to "612 345 678 · hablaste 7 segundos")

        pregunta.respondida(ahoraMs + 1, resultado = null)
        esperar(TITULO to "No se ha podido guardar el cambio.")

        pregunta.respondida(ahoraMs + 1, ResultadoRespuesta.NoPermitida)
        esperar(TITULO to "Se ha acabado el plazo y tu respuesta no se ha guardado.")

        pregunta.respondida(ahoraMs + 1, ResultadoRespuesta.Guardada(silenciado = false))
        esperar("Gracias" to null)

        pregunta.respondida(ahoraMs + 1, ResultadoRespuesta.Guardada(silenciado = true))
        esperar("Gracias. Lo hemos silenciado." to null)
    }

    @Test
    fun hayUnaSolaPreguntaPorNumeroYSeVaAlResponderEnLaApp() {
        preguntar(ahoraMs + 1)
        preguntar(ahoraMs + 2, "687 654 321")
        esperar(listOf(ahoraMs + 1, ahoraMs + 2), ::preguntadas)

        preguntar(ahoraMs + 3)
        esperar(listOf(ahoraMs + 2, ahoraMs + 3), ::preguntadas)

        pregunta.retirarDe("612 345 678")
        esperar(listOf(ahoraMs + 2), ::preguntadas)
    }

    private fun preguntadas(): List<Long> {
        val etiquetas = gestor.activeNotifications.filter { it.id == ID_AVISO }.map { it.tag }
        return etiquetas.map { it.substringAfterLast('/').toLong() }.sorted()
    }

    @Test
    fun elAvisoDeSospechosaDiceElNivelYElMotivoYCaducaEnSuCanal() {
        val motivo = "Recibiste una llamada 400 el mismo día, antes de esta llamada"
        avisos.mostrar(Aviso(TipoAviso.SOSPECHOSA, "912 345 678", ahoraMs + 1, motivo))
        avisos.mostrar(Aviso(TipoAviso.MUY_SOSPECHOSA, "612 345 678", ahoraMs + 2, motivo))

        esperar(
            "Sospechosa" to "912 345 678 · $motivo",
            "Muy sospechosa" to "612 345 678 · $motivo",
        )
        val puestos = gestor.activeNotifications.filter { it.id == ID_AVISO }.map { it.notification }
        assertEquals(setOf("numeros_sospechosos"), puestos.map { it.channelId }.toSet())
        assertEquals(setOf(7_200_000L), puestos.map { it.timeoutAfter }.toSet())
        assertEquals(setOf(GRUPO_AVISOS), puestos.map { it.group }.toSet())
        // El rojo y el amarillo no comparten icono.
        assertEquals(2, puestos.map { it.smallIcon.resId }.toSet().size)
        assertEquals(2, puestos.map { it.getLargeIcon().resId }.toSet().size)
        val canal = gestor.getNotificationChannel("numeros_sospechosos")
        assertEquals("Avisos de llamadas", canal.name.toString())
        assertEquals(NotificationManager.IMPORTANCE_HIGH, canal.importance)
    }

    @Test
    fun alDecirQueSeConoceElNumeroSoloSeVanSusAvisosDeSospecha() {
        avisos.mostrar(Aviso(TipoAviso.SOSPECHOSA, "612 345 678", ahoraMs + 1, "Un motivo"))
        avisos.mostrar(Aviso(TipoAviso.SOSPECHOSA, "687 654 321", ahoraMs + 2, "Un motivo"))
        SystemClock.sleep(PAUSA_MS)
        avisos.mostrar(Aviso(TipoAviso.SILENCIADA_POR_TI, "612 345 678", ahoraMs + 3))
        esperar(listOf(ahoraMs + 1, ahoraMs + 2, ahoraMs + 3), ::preguntadas)

        avisos.retirarSospechasDe("612 345 678")

        esperar(listOf(ahoraMs + 2, ahoraMs + 3), ::preguntadas)
        esperarResumen("Avisos de llamadas")
    }

    @Test
    fun losAvisosDeLlamadasCaducanYSuResumenSeVaConElUltimo() {
        avisos.mostrar(Aviso(TipoAviso.COLGADA, "400 123 456", ahoraMs + 1))
        avisos.mostrar(Aviso(TipoAviso.DESCONOCIDO, "612 345 678", ahoraMs + 2))
        esperarResumen("Avisos de llamadas")
        esperar(listOf(7_200_000L, 7_200_000L)) {
            gestor.activeNotifications.filter { it.id == ID_AVISO }.map { it.notification.timeoutAfter }
        }

        avisos.mostrar(Aviso(TipoAviso.SILENCIADA, "400 123 456", ahoraMs + 3))
        esperarResumen("1 llamada de publicidad silenciada")

        // De uno en uno, como en la app: el resumen cuenta los avisos que el sistema aún enseña.
        for (orden in 1..3) {
            avisos.retirar(ahoraMs + orden)
            esperar((orden + 1L..3L).map { ahoraMs + it }, ::preguntadas)
        }
        esperarResumen(null)
    }
}
