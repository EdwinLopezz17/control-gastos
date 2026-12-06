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

object NotificationHelper {
    private const val CHANNEL_ID = "card_alerts"

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.channel_card_alerts),
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun show(context: Context, alert: CardAlert) {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (android.os.Build.VERSION.SDK_INT >= 33 && !granted) return

        val (title, text) = when (alert) {
            is CardAlert.PendingUsage -> "Falta consumir: ${alert.card.alias}" to
                "Aún no registras consumo este mes. Corte en ${alert.daysLeft} día(s)."
            is CardAlert.PaymentDue -> "Pago pendiente: ${alert.card.alias}" to
                "Tu pago vence en ${alert.daysLeft} día(s)."
        }
        val intent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(intent)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(alert.notificationId(), notification)
    }

    private fun CardAlert.notificationId(): Int = when (this) {
        is CardAlert.PendingUsage -> card.id.toInt() * 2
        is CardAlert.PaymentDue -> card.id.toInt() * 2 + 1
    }
}
