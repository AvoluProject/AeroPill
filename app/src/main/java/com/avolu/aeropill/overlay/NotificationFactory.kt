package com.avolu.aeropill.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.graphics.drawable.Icon
import android.content.Context
import android.content.Intent
import android.os.Build
import com.avolu.aeropill.MainActivity
import com.avolu.aeropill.core.AeroConstants

class NotificationFactory(private val context: Context) {
    fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                AeroConstants.NOTIFICATION_CHANNEL_ID,
                "AeroWind workspace",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Menjaga ruang kerja mengambang tetap aktif setelah dimulai pengguna"
                setShowBadge(false)
            }
            (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                .createNotificationChannel(channel)
        }
    }

    fun build(): Notification {
        val open = PendingIntent.getActivity(
            context, 1, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stop = PendingIntent.getService(
            context, 2,
            Intent(context, AeroPillService::class.java).setAction(AeroConstants.ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, AeroConstants.NOTIFICATION_CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }
        return builder
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentTitle("AeroWind aktif")
            .setContentText("Ketuk untuk membuka pengaturan ruang kerja")
            .setContentIntent(open)
            .setOngoing(true)
            .setCategory(Notification.CATEGORY_SERVICE)
            .addAction(Notification.Action.Builder(Icon.createWithResource(context, android.R.drawable.ic_menu_close_clear_cancel), "Hentikan", stop).build())
            .build()
    }
}
