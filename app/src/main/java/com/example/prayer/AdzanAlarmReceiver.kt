package com.example.prayer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import com.example.data.model.PrayerName
import java.util.Calendar

class AdzanAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerEnumName = intent.getStringExtra(EXTRA_PRAYER_ENUM) ?: return
        val prayer = runCatching { PrayerName.valueOf(prayerEnumName) }.getOrNull() ?: return
        val prayerName = intent.getStringExtra(EXTRA_PRAYER_NAME) ?: prayer.displayName
        val prayerTime = intent.getStringExtra(EXTRA_PRAYER_TIME) ?: ""
        val cityName = intent.getStringExtra(EXTRA_CITY_NAME) ?: "Jakarta"
        val adzanEnabled = intent.getBooleanExtra(EXTRA_ADZAN_ENABLED, true)
        val adzanUrl = intent.getStringExtra(EXTRA_ADZAN_URL).orEmpty()
        val triggerAtMs = intent.getLongExtra(EXTRA_TRIGGER_AT_MS, -1L)

        // Briefly hold CPU wake lock until foreground service promotes itself
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val wakeLock = pm?.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "AlQuran:AdzanReceiverWakeLock"
        )?.apply {
            setReferenceCounted(false)
            runCatching { acquire(10_000L) }
        }

        try {
            val nowMs = System.currentTimeMillis()
            val minuteKey = buildMinuteKey(prayer, prayerTime)

            when {
                AdzanTriggerGuard.isWithinAudioWindow(triggerAtMs, nowMs) -> {
                    if (AdzanTriggerGuard.tryClaimTrigger(context, minuteKey)) {
                        AdzanAlarmScheduler.triggerImmediateReminder(
                            context = context,
                            prayerName = prayerName,
                            prayerTime = prayerTime,
                            cityName = cityName,
                            adzanEnabled = adzanEnabled,
                            adzanUrl = adzanUrl,
                            scheduledAtMs = triggerAtMs
                        )
                    }
                }
                AdzanTriggerGuard.isWithinSilentWindow(triggerAtMs, nowMs) -> {
                    if (AdzanTriggerGuard.tryClaimTrigger(context, minuteKey)) {
                        // Delayed by Doze/system: show silent reminder only without blasting late audio
                        AdzanAlarmScheduler.triggerImmediateReminder(
                            context = context,
                            prayerName = prayerName,
                            prayerTime = prayerTime,
                            cityName = cityName,
                            adzanEnabled = false,
                            adzanUrl = "",
                            scheduledAtMs = triggerAtMs
                        )
                    }
                }
                else -> {
                    // Alarm arrived far too late (e.g. phone woke up on TWS connect hours later):
                    // Skip stale sound/notification and silently schedule tomorrow's alarm.
                }
            }

            if (prayerTime.isNotBlank()) {
                AdzanAlarmScheduler.scheduleSingleNextDay(
                    context = context,
                    prayer = prayer,
                    prayerTime = prayerTime,
                    cityName = cityName,
                    adzanEnabled = adzanEnabled,
                    adzanUrl = adzanUrl
                )
            }
        } finally {
            runCatching {
                if (wakeLock?.isHeld == true) {
                    wakeLock.release()
                }
            }
        }
    }

    private fun buildMinuteKey(prayer: PrayerName, prayerTime: String): String {
        val cal = Calendar.getInstance()
        return "%04d-%02d-%02d-%s-%s".format(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
            prayer.name,
            prayerTime
        )
    }

    companion object {
        const val EXTRA_PRAYER_ENUM = "extra_prayer_enum"
        const val EXTRA_PRAYER_NAME = "extra_prayer_name"
        const val EXTRA_PRAYER_TIME = "extra_prayer_time"
        const val EXTRA_CITY_NAME = "extra_city_name"
        const val EXTRA_ADZAN_ENABLED = "extra_adzan_enabled"
        const val EXTRA_ADZAN_URL = "extra_adzan_url"
        const val EXTRA_TRIGGER_AT_MS = "extra_trigger_at_ms"
    }
}
