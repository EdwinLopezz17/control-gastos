package com.edwin.controltarjetas.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.edwin.controltarjetas.ControlTarjetasApp

class CardAlertsWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val container = (applicationContext as ControlTarjetasApp).container
        val alerts = container.getPendingAlerts()
        NotificationHelper.cancelStale(applicationContext, alerts)
        if (!inputData.getBoolean(KEY_CANCEL_ONLY, false)) {
            alerts.forEach { NotificationHelper.show(applicationContext, it) }
        }
        return Result.success()
    }

    companion object {
        const val KEY_CANCEL_ONLY = "cancel_only"
    }
}
