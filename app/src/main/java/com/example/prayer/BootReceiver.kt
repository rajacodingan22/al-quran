package com.example.prayer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.PrayerName
import com.example.data.model.PrayerSchedule
import com.example.data.model.PrayerTimeItem
import com.example.data.prayer.PrayerTimeCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPreferencesRepository(context).userPreferences.first()
                val city = PrayerTimeCalculator.findCity(prefs.prayerCityName)
                val now = Calendar.getInstance()
                val computed = PrayerTimeCalculator.calculateDailyTimes(city, now)
                val dateFmt = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))

                val items = listOf(
                    PrayerTimeItem(PrayerName.SUBUH, computed[PrayerName.SUBUH].orEmpty(), true, prefs.notifySubuh),
                    PrayerTimeItem(PrayerName.TERBIT, computed[PrayerName.TERBIT].orEmpty(), false, false),
                    PrayerTimeItem(PrayerName.DZUHUR, computed[PrayerName.DZUHUR].orEmpty(), true, prefs.notifyDzuhur),
                    PrayerTimeItem(PrayerName.ASHAR, computed[PrayerName.ASHAR].orEmpty(), true, prefs.notifyAshar),
                    PrayerTimeItem(PrayerName.MAGHRIB, computed[PrayerName.MAGHRIB].orEmpty(), true, prefs.notifyMaghrib),
                    PrayerTimeItem(PrayerName.ISYA, computed[PrayerName.ISYA].orEmpty(), true, prefs.notifyIsya)
                )

                val schedule = PrayerSchedule(
                    city = city,
                    dateDisplay = dateFmt.format(now.time),
                    hijriDateDisplay = "",
                    times = items,
                    isFromApi = false
                )
                AdzanAlarmScheduler.scheduleDailyPrayers(context, schedule, prefs)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
