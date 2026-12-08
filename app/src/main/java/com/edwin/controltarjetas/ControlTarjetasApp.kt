package com.edwin.controltarjetas

import android.app.Application
import com.edwin.controltarjetas.data.sync.SyncScheduler
import com.edwin.controltarjetas.di.AppContainer
import com.edwin.controltarjetas.notifications.AlertScheduler
import com.edwin.controltarjetas.notifications.NotificationHelper

class ControlTarjetasApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createChannel(this)
        AlertScheduler.scheduleDaily(this)
        if (container.authRepository.session.value != null) {
            SyncScheduler.schedulePeriodic(this)
            SyncScheduler.syncNow(this)
        }
    }
}
