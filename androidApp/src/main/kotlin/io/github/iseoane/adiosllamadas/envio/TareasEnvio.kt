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
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkRequest
import androidx.work.WorkerParameters
import androidx.work.await
import io.github.iseoane.adiosllamadas.AplicacionAdiosLlamadas
import io.github.iseoane.adiosllamadas.ETIQUETA_REGISTRO
import io.github.iseoane.adiosllamadas.Plazos
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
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
     * haber empezado antes de lo que hay que mandar. Esta cola nunca espera: lo que falla se repite aparte.
     */
    fun enviarPronto() {
        gestor.enqueueUniqueWork(PRONTO, ExistingWorkPolicy.APPEND_OR_REPLACE, pasada(PRONTO).build())
    }

    /**
     * Deja la repetición de una pasada que acaba de fallar. La que estaba esperando se reemplaza, para no heredar
     * su espera. La que está en marcha no se corta: detrás se deja un relevo, y ella le cede el sitio.
     */
    suspend fun programarReintento() {
        val pendientes = reintentos()
        val enMarcha = pendientes.any { it.state == WorkInfo.State.RUNNING }
        if (enMarcha && pendientes.size > 1) return
        dejarReintento(if (enMarcha) ExistingWorkPolicy.APPEND_OR_REPLACE else ExistingWorkPolicy.REPLACE)
        if (!enMarcha) return
        // El que estaba en marcha ha podido pedir que lo repitan sin ver el relevo, que esperaría tanto como él.
        val acabado = gestor.getWorkInfosForUniqueWorkFlow(REINTENTO).first { tareas ->
            tareas.none { it.state == WorkInfo.State.RUNNING }
        }
        if (acabado.count { !it.state.isFinished } > 1) dejarReintento(ExistingWorkPolicy.REPLACE)
    }

    private suspend fun dejarReintento(politica: ExistingWorkPolicy) {
        val tarea =
            pasada(REINTENTO)
                .setInitialDelay(WorkRequest.DEFAULT_BACKOFF_DELAY_MILLIS, TimeUnit.MILLISECONDS)
                .build()
        gestor.enqueueUniqueWork(REINTENTO, politica, tarea).await()
    }

    /** Si detrás del reintento en marcha hay otro. */
    suspend fun hayRelevo(): Boolean = reintentos().size > 1

    /** Quita el reintento que ya no hace falta. El que está en marcha acaba solo, sin que lo corten. */
    suspend fun retirarReintento() {
        if (reintentos().none { it.state == WorkInfo.State.RUNNING }) gestor.cancelUniqueWork(REINTENTO).await()
    }

    fun cancelar() {
        gestor.cancelUniqueWork(PERIODICA)
        gestor.cancelUniqueWork(PRONTO)
        gestor.cancelUniqueWork(REINTENTO)
    }

    private suspend fun reintentos() = gestor.getWorkInfosForUniqueWorkFlow(REINTENTO).first().filterNot {
        it.state.isFinished
    }

    // La etiqueta dice a la tarea cuál de las colas es la suya.
    private fun pasada(cola: String) = OneTimeWorkRequestBuilder<TrabajoSincronizar>()
        .setConstraints(conRed)
        .addTag(cola)

    companion object {
        const val PERIODICA = "enviar_cada_tanto"
        const val PRONTO = "enviar_pronto"
        const val REINTENTO = "reintentar_envio"
    }
}

/**
 * Una pasada en segundo plano. Si algo queda por hacer, la pedida por la persona deja programado el reintento y
 * termina; la periódica y el reintento los repite WorkManager con esperas cada vez mayores.
 */
class TrabajoSincronizar(
    contexto: Context,
    parametros: WorkerParameters,
    private val sincronizar: suspend () -> Boolean,
) : CoroutineWorker(contexto, parametros) {
    // El que usa WorkManager.
    constructor(contexto: Context, parametros: WorkerParameters) :
        this(contexto, parametros, { sincronizarLaApp(contexto) })

    override suspend fun doWork(): Result {
        val programador = ProgramadorEnvios(applicationContext)
        return when {
            pasadaCompleta() -> {
                programador.retirarReintento()
                Result.success()
            }

            ProgramadorEnvios.PRONTO in tags -> {
                programador.programarReintento()
                Result.success()
            }

            ProgramadorEnvios.REINTENTO in tags && programador.hayRelevo() -> Result.success()

            else -> Result.retry()
        }
    }

    // WorkManager registra los errores con su mensaje, que puede llevar un número: ninguno sale de aquí.
    @Suppress("TooGenericExceptionCaught")
    private suspend fun pasadaCompleta(): Boolean = try {
        sincronizar()
    } catch (cancelacion: CancellationException) {
        throw cancelacion
    } catch (error: Exception) {
        Log.w(ETIQUETA_REGISTRO, "Fallo al enviar: ${error.javaClass.name}")
        false
    }
}

private suspend fun sincronizarLaApp(contexto: Context): Boolean {
    val compartir = (contexto.applicationContext as AplicacionAdiosLlamadas).dependencias.compartir
    // Una tarea que dejó una versión anterior, con servidor.
    if (compartir == null) ProgramadorEnvios(contexto).cancelar()
    return compartir?.sincronizador?.sincronizar() ?: true
}
