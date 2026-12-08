package com.edwin.controltarjetas.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.edwin.controltarjetas.MainActivity
import com.edwin.controltarjetas.R
import com.edwin.controltarjetas.domain.model.CardAlert
import com.edwin.controltarjetas.ui.common.asDayMonth
import com.edwin.controltarjetas.ui.common.asRelativeDays

object NotificationHelper {
    private const val CHANNEL_ID = "card_alerts"
    private const val MEMBERSHIP_CHANNEL_ID = "membership_alerts"

    fun createChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.channel_card_alerts),
                NotificationManager.IMPORTANCE_DEFAULT,
            ),
        )
        manager.createNotificationChannel(
            NotificationChannel(
                MEMBERSHIP_CHANNEL_ID,
                context.getString(R.string.channel_membership_alerts),
                NotificationManager.IMPORTANCE_HIGH,
            ),
        )
    }

    fun show(context: Context, alert: CardAlert) {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (android.os.Build.VERSION.SDK_INT >= 33 && !granted) return

        val whenText = "${alert.daysLeft.asRelativeDays()} (${alert.date.asDayMonth()})"
        val (title, text) = when (alert) {
            is CardAlert.PendingUsage -> "Falta consumir: ${alert.card.alias}" to
                "El corte es $whenText. Úsala y márcala como consumida en la app."
            is CardAlert.PaymentDue -> "Pago pendiente: ${alert.card.alias}" to
                "Tu pago vence $whenText."
            is CardAlert.MembershipFee -> "Cobro de membresía: ${alert.card.alias}" to
                "Se cobra $whenText. Llama a ${alert.card.bank.ifBlank { "tu banco" }} para confirmar o pedir la exoneración."
        }
        val channel = if (alert is CardAlert.MembershipFee) MEMBERSHIP_CHANNEL_ID else CHANNEL_ID
        val intent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(intent)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(alert.notificationId(), notification)
    }

    fun cancelStale(context: Context, currentAlerts: List<CardAlert>) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val keep = currentAlerts.map { it.notificationId() }.toSet()
        manager.activeNotifications
            .filter { it.notification.channelId in setOf(CHANNEL_ID, MEMBERSHIP_CHANNEL_ID) && it.id !in keep }
            .forEach { manager.cancel(it.id) }
    }

    private fun CardAlert.notificationId(): Int {
        val base = (card.id.hashCode() and 0x0FFFFFFF) * 3
        return when (this) {
            is CardAlert.PendingUsage -> base
            is CardAlert.PaymentDue -> base + 1
            is CardAlert.MembershipFee -> base + 2
        }
    }
}
