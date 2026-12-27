// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.exportacion

import android.content.Context
import android.content.ContextWrapper
import android.graphics.pdf.PdfRenderer
import androidx.core.content.FileProvider
import androidx.test.platform.app.InstrumentationRegistry
import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.TipoNumero
import io.github.iseoane.adiosllamadas.datos.DatosEvento
import io.github.iseoane.adiosllamadas.datos.Direccion
import io.github.iseoane.adiosllamadas.datos.ModoAplicado
import io.github.iseoane.adiosllamadas.datos.RepositorioLlamadas
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import io.github.iseoane.adiosllamadas.datos.crearBaseDatos
import io.github.iseoane.adiosllamadas.datos.crearDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

/** La base de cada prueba va aparte: las llamadas de la app no se tocan. */
private class ContextoConBaseAparte(
    base: Context,
) : ContextWrapper(base) {
    private val carpeta = File(base.cacheDir, "base-de-prueba-${UUID.randomUUID()}").apply { mkdirs() }

    override fun getApplicationContext(): Context = this

    override fun getDatabasePath(name: String) = File(carpeta, name)

    fun borrarBase() = carpeta.deleteRecursively()
}

class ExportadorTest {
    private val contexto = InstrumentationRegistry.getInstrumentation().targetContext
    private val contextoDeBase = ContextoConBaseAparte(contexto)
    private val driver = crearDriver(contextoDeBase)
    private val repositorio = RepositorioLlamadas(crearBaseDatos(driver), Dispatchers.IO)
    private val exportador = Exportador(contexto, { repositorio }, Dispatchers.IO)
    private val carpeta = File(contexto.cacheDir, "exportaciones")
    private val anteriores = ficheros()

    private fun ficheros() = carpeta.listFiles().orEmpty().toSet()

    @After
    fun cerrar() {
        driver.close()
        contextoDeBase.borrarBase()
        // Solo los que ha creado la prueba.
        (ficheros() - anteriores).forEach { it.delete() }
    }

    private fun guardar(cuantas: Int) = runBlocking {
        val ahora = System.currentTimeMillis()
        repeat(cuantas) {
            repositorio.guardar(
                DatosEvento(
                    numeroOriginal = "612345678",
                    numeroNacional = "612345678",
                    tipoNumero = TipoNumero.MOVIL,
                    direccion = Direccion.ENTRANTE,
                    instanteMs = ahora - it,
                    timbreMs = null,
                    resultado = ResultadoLlamada.PERDIDA,
                    modoAplicado = ModoAplicado.NINGUNO,
                    puntuacion = 0,
                    categoria = Categoria.NINGUNA,
                    motivos = emptyList(),
                ),
            )
        }
    }

    private fun exportar(formato: FormatoExportacion) = runBlocking {
        exportador.exportar(PeriodoExportacion.TREINTA_DIAS, formato)
    }

    private fun paginas(creada: Exportacion.Creada): Int {
        val fichero = contexto.contentResolver.openFileDescriptor(creada.uri, "r")!!
        return PdfRenderer(fichero).use { it.pageCount }
    }

    @Test
    fun sinLlamadasNoCreaNingunFichero() {
        assertEquals(Exportacion.SinLlamadas, exportar(FormatoExportacion.CSV))
        assertEquals(emptySet<File>(), ficheros() - anteriores)
    }

    @Test
    fun elCsvSaleConLasPalabrasDeLaApp() {
        guardar(1)

        val creada = exportar(FormatoExportacion.CSV) as Exportacion.Creada
        val texto = contexto.contentResolver.openInputStream(creada.uri)!!.use { it.reader().readText() }

        assertTrue(texto, texto.startsWith("\uFEFF\"Fecha\";\"Hora\";\"Número\""))
        assertTrue(texto, "\"612 345 678\";\"Móvil\";\"No contestaste\";\"La dejó sonar\";\"\"\r\n" in texto)
    }

    @Test
    fun unaLlamadaCabeEnUnaPaginaYCientosEnVarias() {
        guardar(1)
        assertEquals(1, paginas(exportar(FormatoExportacion.PDF) as Exportacion.Creada))

        guardar(300)
        assertTrue(paginas(exportar(FormatoExportacion.PDF) as Exportacion.Creada) > 5)
    }

    @Test
    fun ningunaFilaSeReparteEntreDosPaginas() {
        val fila = FilaExportada("26 de diciembre de 2026", "10:14", "612 345 678", "Móvil", "", "", "")
        val filas = List(200) { fila }
        val portada = PortadaPdf("T", listOf("P", "C", "N"), "R", listOf("1", "2")) { "$it" }

        val salida = ByteArrayOutputStream()
        val paginas = escribirPdf(salida, portada, List(7) { "c" }, filas)

        assertEquals(200, paginas.sumOf { it.filas })
        assertTrue("$paginas", paginas.size > 1 && paginas.all { it.filas > 0 })
        // La última fila de cada página acaba antes del número de página: 595 menos 36 de margen y 24 de pie.
        assertTrue("$paginas", paginas.all { it.abajo <= 535f })
    }

    @Test
    fun alCrearOtroSoloQuedanElNuevoYElRecienCompartido() {
        guardar(1)
        repeat(3) { exportar(FormatoExportacion.CSV) }

        assertEquals(2, ficheros().size)
    }

    @Test
    fun limpiarMientrasSeCreaNoRompeElFichero() = runBlocking {
        guardar(1_500)
        val creando = async { exportador.exportar(PeriodoExportacion.TREINTA_DIAS, FormatoExportacion.PDF) }

        // Como al girar el móvil, que vuelve a abrir la app.
        while (!creando.isCompleted) {
            exportador.limpiar()
            delay(20)
        }

        assertTrue(creando.await() is Exportacion.Creada)
    }

    @Test
    fun elProveedorNoSeExportaYSoloSirveSuCarpeta() {
        val autoridad = "${contexto.packageName}.exportaciones"
        val proveedor = contexto.packageManager.resolveContentProvider(autoridad, 0)!!
        assertEquals(false, proveedor.exported)
        assertEquals(true, proveedor.grantUriPermissions)

        val fuera = File(contexto.cacheDir, "otra/fichero.csv")
        assertThrows(IllegalArgumentException::class.java) { FileProvider.getUriForFile(contexto, autoridad, fuera) }
        assertThrows(IllegalArgumentException::class.java) {
            FileProvider.getUriForFile(contexto, autoridad, contexto.getDatabasePath("adios-llamadas.db"))
        }
    }
}
