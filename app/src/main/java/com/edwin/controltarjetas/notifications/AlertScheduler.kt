package com.edwin.controltarjetas.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

object AlertScheduler {
    private const val DAILY_WORK = "card_alerts_daily"
    private val NOTIFY_AT: LocalTime = LocalTime.of(9, 0)

    fun scheduleDaily(context: Context) {
        val request = PeriodicWorkRequestBuilder<CardAlertsWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delayUntilNextRun().toMillis(), TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(DAILY_WORK, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    fun runNow(context: Context) {
        WorkManager.getInstance(context).enqueue(OneTimeWorkRequestBuilder<CardAlertsWorker>().build())
    }

    private fun delayUntilNextRun(): Duration {
        val now = LocalDateTime.now()
        val todayRun = now.toLocalDate().atTime(NOTIFY_AT)
        val next = if (now.isBefore(todayRun)) todayRun else todayRun.plusDays(1)
        return Duration.between(now, next)
    }
}
