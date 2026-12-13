package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.PrayerName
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
    }

    val userPreferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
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
            notifySubuh = prefs[Keys.NOTIFY_SUBUH] ?: true,
            notifyDzuhur = prefs[Keys.NOTIFY_DZUHUR] ?: true,
            notifyAshar = prefs[Keys.NOTIFY_ASHAR] ?: true,
            notifyMaghrib = prefs[Keys.NOTIFY_MAGHRIB] ?: true,
            notifyIsya = prefs[Keys.NOTIFY_ISYA] ?: true,
            adzanSoundEnabled = prefs[Keys.ADZAN_SOUND_ENABLED] ?: true,
            selectedAdzanId = prefs[Keys.SELECTED_ADZAN_ID] ?: "makkah"
        )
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
        context.dataStore.edit { it[Keys.PRAYER_CITY_NAME] = cityName }
    }

    suspend fun updatePrayerReminder(prayer: PrayerName, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            when (prayer) {
                PrayerName.SUBUH -> prefs[Keys.NOTIFY_SUBUH] = enabled
                PrayerName.DZUHUR -> prefs[Keys.NOTIFY_DZUHUR] = enabled
                PrayerName.ASHAR -> prefs[Keys.NOTIFY_ASHAR] = enabled
                PrayerName.MAGHRIB -> prefs[Keys.NOTIFY_MAGHRIB] = enabled
                PrayerName.ISYA -> prefs[Keys.NOTIFY_ISYA] = enabled
                PrayerName.TERBIT -> Unit
            }
        }
    }

    suspend fun updateAdzanSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ADZAN_SOUND_ENABLED] = enabled }
    }

    suspend fun updateSelectedAdzan(adzanId: String) {
        context.dataStore.edit { it[Keys.SELECTED_ADZAN_ID] = adzanId }
    }
}
