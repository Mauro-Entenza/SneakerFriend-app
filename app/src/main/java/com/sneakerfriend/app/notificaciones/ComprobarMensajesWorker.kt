package com.sneakerfriend.app.notificaciones

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.sneakerfriend.app.ServiceLocator
import java.util.concurrent.TimeUnit

/**
 * Trabajo en segundo plano: con la app cerrada, comprueba si hay mensajes nuevos y los notifica.
 * Android no permite ejecutarlo más a menudo que cada 15 minutos (sin usar push con Firebase).
 */
class ComprobarMensajesWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        if (ServiceLocator.sessionManager.estaLogueado()) {
            ServiceLocator.monitorMensajes.actualizar()
        }
        return Result.success()
    }

    companion object {
        private const val NOMBRE = "comprobar_mensajes"

        /** Se programa una sola vez; si ya existe, se mantiene (KEEP). */
        fun programar(context: Context) {
            val peticion = PeriodicWorkRequestBuilder<ComprobarMensajesWorker>(15, TimeUnit.MINUTES)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()

            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(NOMBRE, ExistingPeriodicWorkPolicy.KEEP, peticion)
        }
    }
}
