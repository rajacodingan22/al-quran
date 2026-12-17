package com.example.prayer

import android.content.Context

/**
 * Prevents duplicate triggers between AlarmManager and foreground ticker,
 * and rejects stale alarms delivered significantly after prayer time.
 */
object AdzanTriggerGuard {
    private const val PREFS_NAME = "adzan_trigger_guard"
    private const val KEY_LAST_MINUTE_KEY = "last_triggered_minute_key"
    const val MAX_AUDIO_DELAY_MS = 3 * 60 * 1000L // 3 minutes max delay for playing Adzan audio
    const val MAX_SILENT_NOTIF_DELAY_MS = 25 * 60 * 1000L // 25 minutes max delay for silent reminder

    @Synchronized
    fun tryClaimTrigger(context: Context, minuteKey: String): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val last = prefs.getString(KEY_LAST_MINUTE_KEY, null)
        if (last == minuteKey) return false
        prefs.edit().putString(KEY_LAST_MINUTE_KEY, minuteKey).apply()
        return true
    }

    fun isWithinAudioWindow(scheduledAtMs: Long, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (scheduledAtMs <= 0L) return true
        val diff = nowMs - scheduledAtMs
        return diff in -60_000L..MAX_AUDIO_DELAY_MS
    }

    fun isWithinSilentWindow(scheduledAtMs: Long, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (scheduledAtMs <= 0L) return false
        val diff = nowMs - scheduledAtMs
        return diff in (MAX_AUDIO_DELAY_MS + 1)..MAX_SILENT_NOTIF_DELAY_MS
    }
}
