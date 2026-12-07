package com.edwin.controltarjetas.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object AlertScheduler {
    private const val LEGACY_DAILY_WORK = "card_alerts_daily"
    val NOTIFY_AT: LocalTime = LocalTime.of(11, 0)

    fun scheduleDaily(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(LEGACY_DAILY_WORK)
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val triggerAt = nextTrigger(LocalDateTime.now()).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, DailyAlertReceiver::class.java).setAction(DailyAlertReceiver.ACTION_DAILY_ALERT),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }
    }

    fun runNow(context: Context) {
        WorkManager.getInstance(context).enqueue(OneTimeWorkRequestBuilder<CardAlertsWorker>().build())
    }

    fun clearResolvedAlerts(context: Context) {
        WorkManager.getInstance(context).enqueue(
            OneTimeWorkRequestBuilder<CardAlertsWorker>()
                .setInputData(workDataOf(CardAlertsWorker.KEY_CANCEL_ONLY to true))
                .build(),
        )
    }

    fun nextTrigger(now: LocalDateTime): LocalDateTime {
        val todayRun = now.toLocalDate().atTime(NOTIFY_AT)
        return if (now.isBefore(todayRun)) todayRun else todayRun.plusDays(1)
    }
}
