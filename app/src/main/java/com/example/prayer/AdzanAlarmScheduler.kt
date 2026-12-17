package com.example.prayer

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.MainActivity
import com.example.data.model.PrayerName
import com.example.data.model.PrayerReminderMode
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

            val adzanForThisPrayer = item.reminderMode == PrayerReminderMode.ADZAN
            if (item.reminderMode == PrayerReminderMode.OFF || !item.isReminderEnabled) {
                val cancelPending = buildPendingIntent(
                    context = context,
                    prayer = item.prayer,
                    prayerTime = item.time24,
                    cityName = schedule.city.name,
                    adzanEnabled = adzanForThisPrayer,
                    adzanUrl = adzanVoice.streamUrl,
                    triggerAtMs = 0L
                )
                alarmManager.cancel(cancelPending)
                return@forEach
            }

            val triggerAtMs = computeNextTriggerMillis(item.time24) ?: return@forEach
            val pendingIntent = buildPendingIntent(
                context = context,
                prayer = item.prayer,
                prayerTime = item.time24,
                cityName = schedule.city.name,
                adzanEnabled = adzanForThisPrayer,
                adzanUrl = adzanVoice.streamUrl,
                triggerAtMs = triggerAtMs
            )
            scheduleAlarm(context, alarmManager, triggerAtMs, pendingIntent)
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
        val cal = parseTimeToCalendar(prayerTime) ?: return
        cal.add(Calendar.DAY_OF_YEAR, 1)
        val triggerAtMs = cal.timeInMillis
        val pendingIntent = buildPendingIntent(
            context = context,
            prayer = prayer,
            prayerTime = prayerTime,
            cityName = cityName,
            adzanEnabled = adzanEnabled,
            adzanUrl = adzanUrl,
            triggerAtMs = triggerAtMs
        )
        scheduleAlarm(context, alarmManager, triggerAtMs, pendingIntent)
    }

    fun triggerImmediateReminder(
        context: Context,
        prayerName: String,
        prayerTime: String,
        cityName: String,
        adzanEnabled: Boolean,
        adzanUrl: String,
        scheduledAtMs: Long = -1L
    ) {
        if (adzanEnabled) {
            AdzanPlaybackService.startAdzan(
                context = context,
                prayerName = prayerName,
                prayerTime = prayerTime,
                cityName = cityName,
                streamUrl = adzanUrl,
                scheduledAtMs = scheduledAtMs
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
        context: Context,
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
                val showIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra("open_route", "jadwal_sholat")
                }
                val showPending = PendingIntent.getActivity(
                    context,
                    7001,
                    showIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                // setAlarmClock bypasses Doze throttling so adzan fires reliably on time
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(triggerAtMs, showPending),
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
        adzanUrl: String,
        triggerAtMs: Long
    ): PendingIntent {
        val intent = Intent(context, AdzanAlarmReceiver::class.java).apply {
            action = "com.example.action.PRAYER_ALARM_${prayer.name}"
            putExtra(AdzanAlarmReceiver.EXTRA_PRAYER_ENUM, prayer.name)
            putExtra(AdzanAlarmReceiver.EXTRA_PRAYER_NAME, prayer.displayName)
            putExtra(AdzanAlarmReceiver.EXTRA_PRAYER_TIME, prayerTime)
            putExtra(AdzanAlarmReceiver.EXTRA_CITY_NAME, cityName)
            putExtra(AdzanAlarmReceiver.EXTRA_ADZAN_ENABLED, adzanEnabled)
            putExtra(AdzanAlarmReceiver.EXTRA_ADZAN_URL, adzanUrl)
            putExtra(AdzanAlarmReceiver.EXTRA_TRIGGER_AT_MS, triggerAtMs)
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
