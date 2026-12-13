package com.example.prayer

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.model.PrayerName
import com.example.data.model.PrayerSchedule
import com.example.data.model.UserPreferences
import com.example.data.prayer.PrayerTimeCalculator
import java.util.Calendar

object AdzanAlarmScheduler {
    fun scheduleDailyPrayers(
        context: Context,
        schedule: PrayerSchedule,
        preferences: UserPreferences
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val adzanVoice = PrayerTimeCalculator.adzanVoices.find { it.id == preferences.selectedAdzanId }
            ?: PrayerTimeCalculator.adzanVoices.first()

        schedule.times.forEach { item ->
            if (!item.isReminderSupported) return@forEach

            val adzanForThisPrayer = item.reminderMode == com.example.data.model.PrayerReminderMode.ADZAN
            val pendingIntent = buildPendingIntent(
                context = context,
                prayer = item.prayer,
                prayerTime = item.time24,
                cityName = schedule.city.name,
                adzanEnabled = adzanForThisPrayer,
                adzanUrl = adzanVoice.streamUrl
            )

            if (item.reminderMode == com.example.data.model.PrayerReminderMode.OFF || !item.isReminderEnabled) {
                alarmManager.cancel(pendingIntent)
                return@forEach
            }

            val triggerAtMs = computeNextTriggerMillis(item.time24) ?: return@forEach
            scheduleAlarm(alarmManager, triggerAtMs, pendingIntent)
        }
    }

    fun scheduleSingleNextDay(
        context: Context,
        prayer: PrayerName,
        prayerTime: String,
        cityName: String,
        adzanEnabled: Boolean,
        adzanUrl: String
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildPendingIntent(
            context = context,
            prayer = prayer,
            prayerTime = prayerTime,
            cityName = cityName,
            adzanEnabled = adzanEnabled,
            adzanUrl = adzanUrl
        )
        val cal = parseTimeToCalendar(prayerTime) ?: return
        cal.add(Calendar.DAY_OF_YEAR, 1)
        scheduleAlarm(alarmManager, cal.timeInMillis, pendingIntent)
    }

    fun triggerImmediateReminder(
        context: Context,
        prayerName: String,
        prayerTime: String,
        cityName: String,
        adzanEnabled: Boolean,
        adzanUrl: String
    ) {
        if (adzanEnabled) {
            AdzanPlaybackService.startAdzan(
                context = context,
                prayerName = prayerName,
                prayerTime = prayerTime,
                cityName = cityName,
                streamUrl = adzanUrl
            )
        } else {
            AdzanNotificationHelper.showReminderNotification(
                context = context,
                prayerName = prayerName,
                prayerTime = prayerTime,
                cityName = cityName,
                notificationId = AdzanNotificationHelper.SERVICE_NOTIFICATION_ID + 10
            )
        }
    }

    private fun scheduleAlarm(
        alarmManager: AlarmManager,
        triggerAtMs: Long,
        pendingIntent: PendingIntent
    ) {
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
        try {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMs,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMs,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMs,
                pendingIntent
            )
        }
    }

    private fun buildPendingIntent(
        context: Context,
        prayer: PrayerName,
        prayerTime: String,
        cityName: String,
        adzanEnabled: Boolean,
        adzanUrl: String
    ): PendingIntent {
        val intent = Intent(context, AdzanAlarmReceiver::class.java).apply {
            putExtra(AdzanAlarmReceiver.EXTRA_PRAYER_ENUM, prayer.name)
            putExtra(AdzanAlarmReceiver.EXTRA_PRAYER_NAME, prayer.displayName)
            putExtra(AdzanAlarmReceiver.EXTRA_PRAYER_TIME, prayerTime)
            putExtra(AdzanAlarmReceiver.EXTRA_CITY_NAME, cityName)
            putExtra(AdzanAlarmReceiver.EXTRA_ADZAN_ENABLED, adzanEnabled)
            putExtra(AdzanAlarmReceiver.EXTRA_ADZAN_URL, adzanUrl)
        }
        return PendingIntent.getBroadcast(
            context,
            prayer.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun computeNextTriggerMillis(time24: String): Long? {
        val target = parseTimeToCalendar(time24) ?: return null
        val now = Calendar.getInstance()
        if (target.timeInMillis <= now.timeInMillis + 5000L) {
            target.add(Calendar.DAY_OF_YEAR, 1)
        }
        return target.timeInMillis
    }

    private fun parseTimeToCalendar(time24: String): Calendar? {
        val parts = time24.trim().split(":")
        if (parts.size < 2) return null
        val hour = parts[0].toIntOrNull() ?: return null
        val minute = parts[1].take(2).toIntOrNull() ?: return null
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
}
