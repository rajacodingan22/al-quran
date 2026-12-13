package com.example.prayer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.model.PrayerName

class AdzanAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerEnumName = intent.getStringExtra(EXTRA_PRAYER_ENUM) ?: return
        val prayer = runCatching { PrayerName.valueOf(prayerEnumName) }.getOrNull() ?: return
        val prayerName = intent.getStringExtra(EXTRA_PRAYER_NAME) ?: prayer.displayName
        val prayerTime = intent.getStringExtra(EXTRA_PRAYER_TIME) ?: ""
        val cityName = intent.getStringExtra(EXTRA_CITY_NAME) ?: "Jakarta"
        val adzanEnabled = intent.getBooleanExtra(EXTRA_ADZAN_ENABLED, true)
        val adzanUrl = intent.getStringExtra(EXTRA_ADZAN_URL).orEmpty()

        AdzanAlarmScheduler.triggerImmediateReminder(
            context = context,
            prayerName = prayerName,
            prayerTime = prayerTime,
            cityName = cityName,
            adzanEnabled = adzanEnabled,
            adzanUrl = adzanUrl
        )

        // Schedule tomorrow's alarm for this prayer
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
    }

    companion object {
        const val EXTRA_PRAYER_ENUM = "extra_prayer_enum"
        const val EXTRA_PRAYER_NAME = "extra_prayer_name"
        const val EXTRA_PRAYER_TIME = "extra_prayer_time"
        const val EXTRA_CITY_NAME = "extra_city_name"
        const val EXTRA_ADZAN_ENABLED = "extra_adzan_enabled"
        const val EXTRA_ADZAN_URL = "extra_adzan_url"
    }
}
