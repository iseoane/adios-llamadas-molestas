// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.envio

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import io.github.iseoane.adiosllamadas.AplicacionAdiosLlamadas
import io.github.iseoane.adiosllamadas.ETIQUETA_REGISTRO
import io.github.iseoane.adiosllamadas.Plazos
import kotlinx.coroutines.CancellationException
import java.util.concurrent.TimeUnit

/** Pone en marcha las pasadas del [Sincronizador] con WorkManager, siempre con red. */
class ProgramadorEnvios(
    private val contexto: Context,
) {
    private val gestor get() = WorkManager.getInstance(contexto)
    private val conRed = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

    /** La pasada de cada [Plazos.SINCRONIZAR]. Volver a pedirla no reinicia el plazo. */
    fun programar() {
        val tarea =
            PeriodicWorkRequestBuilder<TrabajoSincronizar>(Plazos.SINCRONIZAR.inWholeHours, TimeUnit.HOURS)
                .setConstraints(conRed)
                .build()
        gestor.enqueueUniquePeriodicWork(PERIODICA, ExistingPeriodicWorkPolicy.KEEP, tarea)
    }

    /**
     * Una pasada en cuanto haya red. Si hay otra en marcha, no la corta: esta va detrás, porque la otra puede
     * haber empezado antes de lo que hay que mandar.
     */
    fun enviarPronto() {
        val tarea = OneTimeWorkRequestBuilder<TrabajoSincronizar>().setConstraints(conRed).build()
        gestor.enqueueUniqueWork(PRONTO, ExistingWorkPolicy.APPEND_OR_REPLACE, tarea)
    }

    fun cancelar() {
        gestor.cancelUniqueWork(PERIODICA)
        gestor.cancelUniqueWork(PRONTO)
    }

    companion object {
        const val PERIODICA = "enviar_cada_tanto"
        const val PRONTO = "enviar_pronto"
    }
}

/** Una pasada en segundo plano. Si algo queda por hacer, WorkManager la repite con esperas cada vez mayores. */
class TrabajoSincronizar(
    contexto: Context,
    parametros: WorkerParameters,
    private val sincronizar: suspend () -> Boolean,
) : CoroutineWorker(contexto, parametros) {
    // El que usa WorkManager.
    constructor(contexto: Context, parametros: WorkerParameters) :
        this(contexto, parametros, { sincronizarLaApp(contexto) })

    // WorkManager registra los errores con su mensaje, que puede llevar un número: ninguno sale de aquí.
    @Suppress("TooGenericExceptionCaught")
    override suspend fun doWork(): Result = try {
        if (sincronizar()) Result.success() else Result.retry()
    } catch (cancelacion: CancellationException) {
        throw cancelacion
    } catch (error: Exception) {
        Log.w(ETIQUETA_REGISTRO, "Fallo al enviar: ${error.javaClass.name}")
        Result.retry()
    }
}

private suspend fun sincronizarLaApp(contexto: Context): Boolean {
    val compartir = (contexto.applicationContext as AplicacionAdiosLlamadas).dependencias.compartir
    // Una tarea que dejó una versión anterior, con servidor.
    if (compartir == null) ProgramadorEnvios(contexto).cancelar()
    return compartir?.sincronizador?.sincronizar() ?: true
}
