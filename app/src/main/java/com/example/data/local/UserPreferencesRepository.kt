package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.PrayerName
import com.example.data.model.PrayerReminderMode
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "alquran_prefs")

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val LAST_READ_SURAH_NUMBER = intPreferencesKey("last_read_surah_number")
        val LAST_READ_SURAH_NAME = stringPreferencesKey("last_read_surah_name")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val LAST_READ_JUZ = intPreferencesKey("last_read_juz")
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
        val SHOW_LATIN = booleanPreferencesKey("show_latin")
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation")
        val SELECTED_QARI_ID = stringPreferencesKey("selected_qari_id")
        val DAILY_AYAH_TARGET = intPreferencesKey("daily_ayah_target")
        val USER_NAME = stringPreferencesKey("user_name")
        val DARK_MODE = booleanPreferencesKey("dark_mode")

        val PRAYER_CITY_NAME = stringPreferencesKey("prayer_city_name")
        val NOTIFY_SUBUH = booleanPreferencesKey("notify_subuh")
        val NOTIFY_DZUHUR = booleanPreferencesKey("notify_dzuhur")
        val NOTIFY_ASHAR = booleanPreferencesKey("notify_ashar")
        val NOTIFY_MAGHRIB = booleanPreferencesKey("notify_maghrib")
        val NOTIFY_ISYA = booleanPreferencesKey("notify_isya")
        val ADZAN_SOUND_ENABLED = booleanPreferencesKey("adzan_sound_enabled")
        val SELECTED_ADZAN_ID = stringPreferencesKey("selected_adzan_id")

        val MODE_SUBUH = stringPreferencesKey("reminder_mode_subuh")
        val MODE_DZUHUR = stringPreferencesKey("reminder_mode_dzuhur")
        val MODE_ASHAR = stringPreferencesKey("reminder_mode_ashar")
        val MODE_MAGHRIB = stringPreferencesKey("reminder_mode_maghrib")
        val MODE_ISYA = stringPreferencesKey("reminder_mode_isya")

        val USE_AUTO_LOCATION = booleanPreferencesKey("use_auto_location")
        val DETECTED_LOCATION_LABEL = stringPreferencesKey("detected_location_label")
        val DETECTED_LATITUDE = doublePreferencesKey("detected_latitude")
        val DETECTED_LONGITUDE = doublePreferencesKey("detected_longitude")
        val DETECTED_UTC_OFFSET = intPreferencesKey("detected_utc_offset")
        val SHOW_IN_APP_DYNAMIC_ISLAND = booleanPreferencesKey("show_in_app_dynamic_island")
        val DYNAMIC_ISLAND_AT_BOTTOM = booleanPreferencesKey("dynamic_island_at_bottom")
    }

    val userPreferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val legacyAdzanEnabled = prefs[Keys.ADZAN_SOUND_ENABLED] ?: true
        val legacySubuh = prefs[Keys.NOTIFY_SUBUH] ?: true
        val legacyDzuhur = prefs[Keys.NOTIFY_DZUHUR] ?: true
        val legacyAshar = prefs[Keys.NOTIFY_ASHAR] ?: true
        val legacyMaghrib = prefs[Keys.NOTIFY_MAGHRIB] ?: true
        val legacyIsya = prefs[Keys.NOTIFY_ISYA] ?: true

        val subuhMode = resolveMode(prefs[Keys.MODE_SUBUH], legacySubuh, legacyAdzanEnabled)
        val dzuhurMode = resolveMode(prefs[Keys.MODE_DZUHUR], legacyDzuhur, legacyAdzanEnabled)
        val asharMode = resolveMode(prefs[Keys.MODE_ASHAR], legacyAshar, legacyAdzanEnabled)
        val maghribMode = resolveMode(prefs[Keys.MODE_MAGHRIB], legacyMaghrib, legacyAdzanEnabled)
        val isyaMode = resolveMode(prefs[Keys.MODE_ISYA], legacyIsya, legacyAdzanEnabled)

        UserPreferences(
            lastReadSurahNumber = prefs[Keys.LAST_READ_SURAH_NUMBER] ?: 2,
            lastReadSurahName = prefs[Keys.LAST_READ_SURAH_NAME] ?: "Al-Baqarah",
            lastReadAyah = prefs[Keys.LAST_READ_AYAH] ?: 183,
            lastReadJuz = prefs[Keys.LAST_READ_JUZ] ?: 1,
            arabicFontSize = prefs[Keys.ARABIC_FONT_SIZE] ?: 26f,
            showLatin = prefs[Keys.SHOW_LATIN] ?: true,
            showTranslation = prefs[Keys.SHOW_TRANSLATION] ?: true,
            selectedQariId = prefs[Keys.SELECTED_QARI_ID] ?: "05",
            dailyAyahTarget = prefs[Keys.DAILY_AYAH_TARGET] ?: 20,
            userName = prefs[Keys.USER_NAME] ?: "Sahabat Qur'an",
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            prayerCityName = prefs[Keys.PRAYER_CITY_NAME] ?: "Jakarta",
            notifySubuh = subuhMode != PrayerReminderMode.OFF,
            notifyDzuhur = dzuhurMode != PrayerReminderMode.OFF,
            notifyAshar = asharMode != PrayerReminderMode.OFF,
            notifyMaghrib = maghribMode != PrayerReminderMode.OFF,
            notifyIsya = isyaMode != PrayerReminderMode.OFF,
            adzanSoundEnabled = legacyAdzanEnabled,
            selectedAdzanId = prefs[Keys.SELECTED_ADZAN_ID] ?: "makkah",
            subuhMode = subuhMode,
            dzuhurMode = dzuhurMode,
            asharMode = asharMode,
            maghribMode = maghribMode,
            isyaMode = isyaMode,
            useAutoLocation = prefs[Keys.USE_AUTO_LOCATION] ?: false,
            detectedLocationLabel = prefs[Keys.DETECTED_LOCATION_LABEL] ?: "",
            detectedLatitude = prefs[Keys.DETECTED_LATITUDE] ?: 0.0,
            detectedLongitude = prefs[Keys.DETECTED_LONGITUDE] ?: 0.0,
            detectedUtcOffset = prefs[Keys.DETECTED_UTC_OFFSET] ?: 7,
            showInAppDynamicIsland = prefs[Keys.SHOW_IN_APP_DYNAMIC_ISLAND] ?: true,
            dynamicIslandAtBottom = prefs[Keys.DYNAMIC_ISLAND_AT_BOTTOM] ?: false
        )
    }

    private fun resolveMode(
        stored: String?,
        legacyNotify: Boolean,
        legacyAdzan: Boolean
    ): PrayerReminderMode {
        if (!stored.isNullOrBlank()) {
            val parsed = runCatching { PrayerReminderMode.valueOf(stored) }.getOrNull()
            if (parsed != null) return parsed
        }
        return when {
            !legacyNotify -> PrayerReminderMode.OFF
            legacyAdzan -> PrayerReminderMode.ADZAN
            else -> PrayerReminderMode.NOTIFICATION
        }
    }

    suspend fun updateLastRead(surahNumber: Int, surahName: String, ayah: Int, juz: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_READ_SURAH_NUMBER] = surahNumber
            prefs[Keys.LAST_READ_SURAH_NAME] = surahName
            prefs[Keys.LAST_READ_AYAH] = ayah
            prefs[Keys.LAST_READ_JUZ] = juz
        }
    }

    suspend fun updateArabicFontSize(size: Float) {
        context.dataStore.edit { it[Keys.ARABIC_FONT_SIZE] = size }
    }

    suspend fun updateShowLatin(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_LATIN] = show }
    }

    suspend fun updateShowTranslation(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_TRANSLATION] = show }
    }

    suspend fun updateSelectedQari(qariId: String) {
        context.dataStore.edit { it[Keys.SELECTED_QARI_ID] = qariId }
    }

    suspend fun updateDailyTarget(target: Int) {
        context.dataStore.edit { it[Keys.DAILY_AYAH_TARGET] = target }
    }

    suspend fun updateUserName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name }
    }

    suspend fun updateDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun updatePrayerCity(cityName: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PRAYER_CITY_NAME] = cityName
            prefs[Keys.USE_AUTO_LOCATION] = false
        }
    }

    suspend fun updateAutoDetectedLocation(
        label: String,
        nearestCityName: String,
        latitude: Double,
        longitude: Double,
        utcOffsetHours: Int
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USE_AUTO_LOCATION] = true
            prefs[Keys.PRAYER_CITY_NAME] = nearestCityName
            prefs[Keys.DETECTED_LOCATION_LABEL] = label
            prefs[Keys.DETECTED_LATITUDE] = latitude
            prefs[Keys.DETECTED_LONGITUDE] = longitude
            prefs[Keys.DETECTED_UTC_OFFSET] = utcOffsetHours
        }
    }

    suspend fun updatePrayerReminderMode(prayer: PrayerName, mode: PrayerReminderMode) {
        context.dataStore.edit { prefs ->
            val enabled = mode != PrayerReminderMode.OFF
            when (prayer) {
                PrayerName.SUBUH -> {
                    prefs[Keys.MODE_SUBUH] = mode.name
                    prefs[Keys.NOTIFY_SUBUH] = enabled
                }
                PrayerName.DZUHUR -> {
                    prefs[Keys.MODE_DZUHUR] = mode.name
                    prefs[Keys.NOTIFY_DZUHUR] = enabled
                }
                PrayerName.ASHAR -> {
                    prefs[Keys.MODE_ASHAR] = mode.name
                    prefs[Keys.NOTIFY_ASHAR] = enabled
                }
                PrayerName.MAGHRIB -> {
                    prefs[Keys.MODE_MAGHRIB] = mode.name
                    prefs[Keys.NOTIFY_MAGHRIB] = enabled
                }
                PrayerName.ISYA -> {
                    prefs[Keys.MODE_ISYA] = mode.name
                    prefs[Keys.NOTIFY_ISYA] = enabled
                }
                PrayerName.TERBIT -> Unit
            }
            if (mode == PrayerReminderMode.ADZAN) {
                prefs[Keys.ADZAN_SOUND_ENABLED] = true
            }
        }
    }

    suspend fun updatePrayerReminder(prayer: PrayerName, enabled: Boolean) {
        updatePrayerReminderMode(
            prayer = prayer,
            mode = if (enabled) PrayerReminderMode.ADZAN else PrayerReminderMode.OFF
        )
    }

    suspend fun updateAdzanSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ADZAN_SOUND_ENABLED] = enabled
            val targetMode = if (enabled) PrayerReminderMode.ADZAN else PrayerReminderMode.NOTIFICATION
            listOf(
                Keys.MODE_SUBUH to Keys.NOTIFY_SUBUH,
                Keys.MODE_DZUHUR to Keys.NOTIFY_DZUHUR,
                Keys.MODE_ASHAR to Keys.NOTIFY_ASHAR,
                Keys.MODE_MAGHRIB to Keys.NOTIFY_MAGHRIB,
                Keys.MODE_ISYA to Keys.NOTIFY_ISYA
            ).forEach { (modeKey, notifyKey) ->
                val isCurrentlyOff = (prefs[notifyKey] == false) ||
                    (prefs[modeKey] == PrayerReminderMode.OFF.name)
                if (!isCurrentlyOff) {
                    prefs[modeKey] = targetMode.name
                }
            }
        }
    }

    suspend fun updateSelectedAdzan(adzanId: String) {
        context.dataStore.edit { it[Keys.SELECTED_ADZAN_ID] = adzanId }
    }

    suspend fun updateShowInAppDynamicIsland(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_IN_APP_DYNAMIC_ISLAND] = show }
    }

    suspend fun updateDynamicIslandAtBottom(atBottom: Boolean) {
        context.dataStore.edit { it[Keys.DYNAMIC_ISLAND_AT_BOTTOM] = atBottom }
    }
}
