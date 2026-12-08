package com.edwin.controltarjetas.data.sync

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.edwin.controltarjetas.ControlTarjetasApp
import com.edwin.controltarjetas.data.remote.ApiException
import kotlinx.serialization.SerializationException

class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val container = (applicationContext as ControlTarjetasApp).container
        if (container.authRepository.session.value == null) return Result.success()
        return try {
            container.syncRepository.sync()
            Result.success()
        } catch (e: ApiException.Http) {
            when {
                e.isUnauthorized -> {
                    container.authRepository.onUnauthorized()
                    Result.failure()
                }
                e.isServerError -> Result.retry()
                else -> Result.failure()
            }
        } catch (_: ApiException.Network) {
            Result.retry()
        } catch (e: SerializationException) {
            Log.e("Sync", "Respuesta inesperada del servidor", e)
            Result.failure()
        }
    }
}
