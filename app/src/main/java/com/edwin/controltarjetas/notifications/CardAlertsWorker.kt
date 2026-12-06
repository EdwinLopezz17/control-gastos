package com.edwin.controltarjetas.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.edwin.controltarjetas.ControlTarjetasApp

class CardAlertsWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val container = (applicationContext as ControlTarjetasApp).container
        container.getPendingAlerts().forEach { NotificationHelper.show(applicationContext, it) }
        return Result.success()
    }
}
