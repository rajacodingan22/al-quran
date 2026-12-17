package com.example.prayer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

object AdzanNotificationHelper {
    const val CHANNEL_ID = "adzan_prayer_reminder_channel"
    const val SERVICE_NOTIFICATION_ID = 9001

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(CHANNEL_ID) != null) return

            val soundUri = Uri.parse("android.resource://${context.packageName}/${R.raw.adzan_reminder}")
            val audioAttrs = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                .build()

            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pengingat Waktu Sholat & Adzan",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi pengingat dan suara adzan saat masuk waktu sholat"
                enableVibration(true)
                setSound(soundUri, audioAttrs)
            }
            nm.createNotificationChannel(channel)
        }
    }

    fun buildPrayerNotification(
        context: Context,
        prayerName: String,
        prayerTime: String,
        cityName: String,
        isPlayingAdzan: Boolean
    ): Notification {
        ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_route", "jadwal_sholat")
        }
        val openPending = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(context, AdzanPlaybackService::class.java).apply {
            action = AdzanPlaybackService.ACTION_STOP
        }
        val stopPending = PendingIntent.getService(
            context,
            99,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.img_mosque_logo)
            .setContentTitle("Waktu Sholat $prayerName Telah Tiba")
            .setContentText("$cityName • $prayerTime — Hayya 'alash-shalah, mari dirikan sholat.")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$cityName • $prayerTime\nWaktu sholat $prayerName telah masuk. Mari tunaikan sholat tepat waktu.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(!isPlayingAdzan)
            .setOngoing(isPlayingAdzan)
            .setSilent(isPlayingAdzan)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(openPending)

        if (isPlayingAdzan) {
            builder.addAction(
                android.R.drawable.ic_media_pause,
                "Matikan Adzan",
                stopPending
            )
        }

        return builder.build()
    }

    fun showReminderNotification(
        context: Context,
        prayerName: String,
        prayerTime: String,
        cityName: String,
        notificationId: Int
    ) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = buildPrayerNotification(
            context = context,
            prayerName = prayerName,
            prayerTime = prayerTime,
            cityName = cityName,
            isPlayingAdzan = false
        )
        runCatching { nm.notify(notificationId, notification) }
    }
}
