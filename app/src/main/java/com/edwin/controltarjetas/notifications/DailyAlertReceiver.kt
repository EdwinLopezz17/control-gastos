package com.edwin.controltarjetas.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.edwin.controltarjetas.ControlTarjetasApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DailyAlertReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        AlertScheduler.scheduleDaily(context)
        if (intent.action != ACTION_DAILY_ALERT) return

        val pending = goAsync()
        val container = (context.applicationContext as ControlTarjetasApp).container
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val alerts = container.getPendingAlerts()
                NotificationHelper.cancelStale(context, alerts)
                alerts.forEach { NotificationHelper.show(context, it) }
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_DAILY_ALERT = "com.edwin.controltarjetas.DAILY_ALERT"
    }
}
