// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.exportacion

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import io.github.iseoane.adiosllamadas.R
import io.github.iseoane.adiosllamadas.datos.RepositorioLlamadas
import io.github.iseoane.adiosllamadas.historial.Calendario
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.io.File
import java.io.IOException
import kotlin.time.Clock

/** Qué ha salido de una exportación. */
sealed interface Exportacion {
    /** No había llamadas en el periodo: no se ha creado ningún fichero. */
    data object SinLlamadas : Exportacion

    /** El fichero, que otra app solo puede leer si se le da permiso sobre [uri]. */
    data class Creada(
        val uri: Uri,
        val formato: FormatoExportacion,
    ) : Exportacion
}

/** Crea los ficheros de llamadas en una carpeta propia de la caché, la única que sirve el `FileProvider`. */
class Exportador(
    private val contexto: Context,
    private val llamadas: () -> RepositorioLlamadas,
    private val despachador: CoroutineDispatcher,
    private val reloj: Clock = Clock.System,
) {
    private val carpeta get() = File(contexto.cacheDir, "exportaciones")

    // Girar el móvil vuelve a abrir la app: sin turno, limpiaría el fichero que se está escribiendo.
    private val turno = Mutex()

    /** Falla si no se puede leer el historial o escribir el fichero, sin dejar nada a medias. */
    suspend fun exportar(
        periodo: PeriodoExportacion,
        formato: FormatoExportacion,
    ): Exportacion = turno.withLock { withContext(despachador) { crear(periodo, formato) } }

    /** Borra los ficheros que sobran; ver [sobrantes]. Espera a que termine el que se esté creando. */
    suspend fun limpiar() = turno.withLock { withContext(despachador) { borrarSobrantes() } }

    private suspend fun CoroutineScope.crear(
        periodo: PeriodoExportacion,
        formato: FormatoExportacion,
    ): Exportacion {
        borrarSobrantes()
        val zona = TimeZone.currentSystemDefault()
        val ahora = reloj.now().toLocalDateTime(zona)
        val calendario = Calendario(ahora.date, zona)
        val textos = textosDeExportacion(contexto.resources)
        val desdeMs = calendario.desdeMs(periodo)
        val filas =
            llamadas().paraExportar(desdeMs) { datos, respuesta -> textos.fila(calendario, datos, respuesta) }
        if (filas.isEmpty()) return Exportacion.SinLlamadas

        val fichero = File(carpeta, nombreDeFichero(formato, ahora))
        escribirEntero(fichero) { parcial ->
            when (formato) {
                FormatoExportacion.CSV ->
                    parcial.bufferedWriter(Charsets.UTF_8).use { it.escribirCsv(textos.columnas, filas) }

                FormatoExportacion.PDF ->
                    parcial.outputStream().use { salida ->
                        val portada = portada(periodo, calendario, ahora)
                        escribirPdf(salida, portada, textos.columnas, filas) { ensureActive() }
                    }
            }
        }
        val autoridad = "${contexto.packageName}.exportaciones"
        return Exportacion.Creada(FileProvider.getUriForFile(contexto, autoridad, fichero), formato)
    }

    private fun borrarSobrantes() {
        val ficheros = carpeta.listFiles().orEmpty().map { FicheroExportado(it.name, it.lastModified()) }
        sobrantes(ficheros, reloj.now().toEpochMilliseconds()).forEach { File(carpeta, it).delete() }
    }

    // El fichero toma su nombre cuando está entero.
    private fun CoroutineScope.escribirEntero(
        fichero: File,
        escribir: (File) -> Unit,
    ) {
        if (!carpeta.isDirectory && !carpeta.mkdirs()) throw IOException("Sin carpeta")
        val parcial = File(carpeta, fichero.name + SUFIJO_PARCIAL)
        try {
            escribir(parcial)
            ensureActive()
            if (!parcial.renameTo(fichero)) throw IOException("Sin renombrar")
        } finally {
            parcial.delete()
        }
    }

    private fun portada(
        periodo: PeriodoExportacion,
        calendario: Calendario,
        ahora: LocalDateTime,
    ): PortadaPdf {
        val recursos = contexto.resources
        val fecha = recursos.formatoDeFecha()
        val desde =
            periodo.dias?.let {
                recursos.getString(
                    R.string.fichero_periodo_desde,
                    recursos.getString(nombreDe(periodo)),
                    fecha(calendario.momento(calendario.desdeMs(periodo))),
                )
            } ?: recursos.getString(R.string.fichero_periodo_todas)
        // En castellano la una va en singular.
        val union = if (ahora.hour == 1) R.string.frase_a_la else R.string.frase_a_las
        val creado = recursos.getString(union, fecha(ahora), recursos.formatoDeHora()(ahora))
        return PortadaPdf(
            titulo = recursos.getString(R.string.fichero_titulo),
            datos =
            listOf(
                recursos.getString(R.string.fichero_periodo, desde),
                recursos.getString(R.string.fichero_creado, creado),
                recursos.getString(R.string.fichero_nota),
            ),
            reclamarTitulo = recursos.getString(R.string.fichero_reclamar_titulo),
            reclamar =
            listOf(
                recursos.getString(R.string.fichero_reclamar_numeracion),
                recursos.getString(R.string.fichero_reclamar_datos),
            ),
            pagina = { recursos.getString(R.string.fichero_pagina, it) },
        )
    }
}

internal fun nombreDe(periodo: PeriodoExportacion) = when (periodo) {
    PeriodoExportacion.SIETE_DIAS -> R.string.exportar_siete_dias
    PeriodoExportacion.TREINTA_DIAS -> R.string.exportar_treinta_dias
    PeriodoExportacion.TODAS -> R.string.exportar_todas
}
