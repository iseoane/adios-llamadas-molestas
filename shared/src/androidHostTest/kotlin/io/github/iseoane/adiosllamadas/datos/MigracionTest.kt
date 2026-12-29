// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import io.github.iseoane.adiosllamadas.Categoria
import io.github.iseoane.adiosllamadas.Motivos
import io.github.iseoane.adiosllamadas.NivelAviso
import io.github.iseoane.adiosllamadas.TipoNumero
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class MigracionTest {
    // La base vacía de la versión 1 que guarda el proyecto; se trabaja sobre una copia.
    private val fichero =
        File("src/commonMain/sqldelight/esquemas/1.db").copyTo(File.createTempFile("fase1", ".db"), overwrite = true)
    private val driver = JdbcSqliteDriver("jdbc:sqlite:${fichero.path}")

    @AfterTest
    fun borrar() {
        driver.close()
        fichero.delete()
    }

    @Test
    fun conservaLasLlamadasYLosAjustesDeLaFase1() = runBlocking {
        insertarDatosDeLaFase1()

        BaseDatos.Schema.migrate(driver, 1, BaseDatos.Schema.version)

        val base = crearBaseDatos(driver)
        val historial = RepositorioLlamadas(base, Dispatchers.Unconfined).recientes(10).first()
        assertEquals(llamadasDeLaFase1, historial)
        assertEquals("RECHAZAR", base.ajustesQueries.leer("modo_400").executeAsOne())
        assertEquals("true", base.ajustesQueries.leer("avisar_desconocidos").executeAsOne())
        assertEquals(null, base.ajustesQueries.leer("colaborar").executeAsOneOrNull())
    }

    @Test
    fun laBaseMigradaTieneElMismoEsquemaQueUnaNueva() {
        for (version in 1L..3L) {
            File("src/commonMain/sqldelight/esquemas/$version.db").copyTo(fichero, overwrite = true)
            val anterior = JdbcSqliteDriver("jdbc:sqlite:${fichero.path}")

            BaseDatos.Schema.migrate(anterior, version, BaseDatos.Schema.version)

            assertEquals(esquema(driverEnMemoria()), esquema(anterior), "desde la versión $version")
            anterior.close()
        }
    }

    @Test
    fun conservaElHistorialLasRespuestasLosSilenciadosYLosAjustesDeLaVersion3() = runBlocking {
        File("src/commonMain/sqldelight/esquemas/3.db").copyTo(fichero, overwrite = true)
        for (orden in datosDeLaVersion3) driver.execute(null, orden, 0)

        BaseDatos.Schema.migrate(driver, 3, BaseDatos.Schema.version)

        val base = crearBaseDatos(driver)
        val llamada = RepositorioLlamadas(base, Dispatchers.Unconfined).recientes(10).first().single()
        assertEquals(NivelAviso.AMARILLO, llamada.datos.nivel)
        assertEquals(emptySet(), llamada.datos.senales)
        assertEquals(Respuesta.PUBLICIDAD, base.etiquetaUsuarioQueries.porEvento(5).executeAsOne().respuesta)
        assertEquals("612345678", base.numeroSilenciadoQueries.activos().executeAsOne().numero_nacional)
        assertEquals("RECHAZAR", base.ajustesQueries.leer("modo_400").executeAsOne())
    }

    private val datosDeLaVersion3 =
        listOf(
            """
            INSERT INTO evento_llamada VALUES
                (5, '612345678', '612345678', 'MOVIL', 'ENTRANTE', 2000, 4000, 'CONTESTADA', 'NINGUNO', 45,
                    'SOSPECHOSA', '[]', 20000, NULL, 1, 'AMARILLO')
            """,
            "INSERT INTO etiqueta_usuario VALUES (1, 5, '612345678', 'PUBLICIDAD', 2000, 3000, 0, 0)",
            "INSERT INTO numero_silenciado VALUES ('612345678', 'MARCADO', 1, 3000, 1)",
            "INSERT INTO ajustes VALUES ('modo_400', 'RECHAZAR')",
        )

    @Test
    fun alAnadirElNivelLasLlamadasDeLaVersion2SeConservanSinNivel() = runBlocking {
        File("src/commonMain/sqldelight/esquemas/2.db").copyTo(fichero, overwrite = true)
        driver.execute(
            null,
            """
            INSERT INTO evento_llamada VALUES
                (5, '612345678', '612345678', 'MOVIL', 'ENTRANTE', 2000, 4000, 'CONTESTADA', 'NINGUNO', 0,
                    'NINGUNA', '[]', 61000, NULL, 1)
            """.trimIndent(),
            0,
        )

        BaseDatos.Schema.migrate(driver, 2, BaseDatos.Schema.version)

        val llamada = RepositorioLlamadas(crearBaseDatos(driver), Dispatchers.Unconfined).recientes(10).first().single()
        assertEquals(NivelAviso.NINGUNO, llamada.datos.nivel)
        assertEquals(61_000L, llamada.datos.duracionMs)
        assertEquals(true, llamada.datos.notificacionPregunta)
    }

    private fun insertarDatosDeLaFase1() {
        driver.execute(
            null,
            """
            INSERT INTO evento_llamada VALUES
                (3, '+34400123456', '400123456', 'COMERCIAL_400', 'ENTRANTE', 1000, 4000, 'SILENCIADA',
                    'SILENCIAR', 100, 'COMERCIAL', '["${Motivos.PREFIJO_COMERCIAL}"]'),
                (7, '612345678', '612345678', 'MOVIL', 'ENTRANTE', 2000, NULL, 'CONTESTADA', 'NINGUNO', 0,
                    'NINGUNA', '[]')
            """.trimIndent(),
            0,
        )
        driver.execute(null, "INSERT INTO ajustes VALUES ('modo_400', 'RECHAZAR'), ('avisar_desconocidos', 'true')", 0)
    }

    private val llamadasDeLaFase1 =
        listOf(
            EventoLlamada(
                7,
                DatosEvento(
                    numeroOriginal = "612345678",
                    numeroNacional = "612345678",
                    tipoNumero = TipoNumero.MOVIL,
                    direccion = Direccion.ENTRANTE,
                    instanteMs = 2000,
                    timbreMs = null,
                    resultado = ResultadoLlamada.CONTESTADA,
                    modoAplicado = ModoAplicado.NINGUNO,
                    puntuacion = 0,
                    categoria = Categoria.NINGUNA,
                    motivos = emptyList(),
                ),
            ),
            EventoLlamada(
                3,
                DatosEvento(
                    numeroOriginal = "+34400123456",
                    numeroNacional = "400123456",
                    tipoNumero = TipoNumero.COMERCIAL_400,
                    direccion = Direccion.ENTRANTE,
                    instanteMs = 1000,
                    timbreMs = 4000,
                    resultado = ResultadoLlamada.SILENCIADA,
                    modoAplicado = ModoAplicado.SILENCIAR,
                    puntuacion = 100,
                    categoria = Categoria.COMERCIAL,
                    motivos = listOf(Motivos.PREFIJO_COMERCIAL),
                ),
            ),
        )

    // El texto con el que se crearon no sirve: el de una tabla ampliada no es el de una nueva.
    private fun esquema(driver: SqlDriver): Map<String, List<String>> = driver
        .filas("SELECT name FROM sqlite_master WHERE type = 'table' ORDER BY name") { it.getString(0)!! }
        .associateWith { tabla ->
            val columnas = driver.pragma("table_info('$tabla')", 6)
            val referencias = driver.pragma("foreign_key_list('$tabla')", 8)
            val indices =
                driver.pragma("index_list('$tabla')", 4).sorted().flatMap { indice ->
                    val nombre = indice.split('|')[1]
                    listOf(indice.substringAfter('|')) + driver.pragma("index_info('$nombre')", 3)
                }
            columnas + referencias + indices
        }

    private fun SqlDriver.pragma(
        consulta: String,
        columnas: Int,
    ) = filas("PRAGMA $consulta") { cursor -> (0 until columnas).joinToString("|") { cursor.getString(it).orEmpty() } }
}
