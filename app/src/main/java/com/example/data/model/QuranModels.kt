package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

data class Surah(
    val number: Int,
    val arabicName: String,
    val latinName: String,
    val totalAyahs: Int,
    val revelationPlace: String,
    val meaning: String,
    val description: String = "",
    val juz: Int = 1,
    val audioFullUrl: String = "",
    val isFavorite: Boolean = false
)

data class Ayah(
    val surahNumber: Int,
    val ayahNumber: Int,
    val arabicText: String,
    val latinText: String,
    val translationId: String,
    val tafsirText: String = "",
    val audioUrl: String = ""
)

data class BookmarkItem(
    val id: Long = 0,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val arabicText: String,
    val translationId: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class ReadingStat(
    val dateIso: String,
    val dayLabel: String,
    val ayahsRead: Int,
    val minutesSpent: Int
)

data class StreakSummary(
    val currentStreakDays: Int = 0,
    val bestStreakDays: Int = 0,
    val totalActiveDays: Int = 0,
    val hasLoggedToday: Boolean = false,
    val weekActiveFlags: List<Boolean> = List(7) { false }
)

data class DoaItem(
    val id: Int,
    val title: String,
    val category: String,
    val arabicText: String,
    val latinText: String,
    val translationId: String,
    val source: String
)

data class QariOption(
    val id: String,
    val name: String,
    val origin: String,
    val folderSlug: String
)

data class UserPreferences(
    val lastReadSurahNumber: Int = 2,
    val lastReadSurahName: String = "Al-Baqarah",
    val lastReadAyah: Int = 183,
    val lastReadJuz: Int = 1,
    val arabicFontSize: Float = 26f,
    val showLatin: Boolean = true,
    val showTranslation: Boolean = true,
    val selectedQariId: String = "05",
    val dailyAyahTarget: Int = 20,
    val userName: String = "Sahabat Qur'an",
    val darkMode: Boolean = false,
    val prayerCityName: String = "Jakarta",
    val notifySubuh: Boolean = true,
    val notifyDzuhur: Boolean = true,
    val notifyAshar: Boolean = true,
    val notifyMaghrib: Boolean = true,
    val notifyIsya: Boolean = true,
    val adzanSoundEnabled: Boolean = true,
    val selectedAdzanId: String = "makkah",
    val subuhMode: PrayerReminderMode = PrayerReminderMode.ADZAN,
    val dzuhurMode: PrayerReminderMode = PrayerReminderMode.ADZAN,
    val asharMode: PrayerReminderMode = PrayerReminderMode.ADZAN,
    val maghribMode: PrayerReminderMode = PrayerReminderMode.ADZAN,
    val isyaMode: PrayerReminderMode = PrayerReminderMode.ADZAN,
    val useAutoLocation: Boolean = false,
    val detectedLocationLabel: String = "",
    val detectedLatitude: Double = 0.0,
    val detectedLongitude: Double = 0.0,
    val detectedUtcOffset: Int = 7,
    val showInAppDynamicIsland: Boolean = true,
    val dynamicIslandAtBottom: Boolean = false
) {
    fun modeFor(prayer: PrayerName): PrayerReminderMode = when (prayer) {
        PrayerName.SUBUH -> subuhMode
        PrayerName.DZUHUR -> dzuhurMode
        PrayerName.ASHAR -> asharMode
        PrayerName.MAGHRIB -> maghribMode
        PrayerName.ISYA -> isyaMode
        PrayerName.TERBIT -> PrayerReminderMode.OFF
    }
}

data class OfflineDownloadState(
    val isDownloading: Boolean = false,
    val downloadedCount: Int = 0,
    val totalCount: Int = 114,
    val currentSurahName: String = "",
    val errorMessage: String? = null
)

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentSurahNumber: Int? = null,
    val currentSurahName: String = "",
    val currentAyahNumber: Int? = null,
    val activeAyahNumber: Int? = null,
    val totalAyahsInSurah: Int = 0,
    val lyricArabic: String = "",
    val lyricLatin: String = "",
    val lyricTranslation: String = "",
    val qariName: String = "Misyari Rasyid Al-Afasi",
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val errorMessage: String? = null
)

// EQuran.id v2 API DTOs
@JsonClass(generateAdapter = true)
data class EquranSurahListResponse(
    @Json(name = "code") val code: Int = 200,
    @Json(name = "message") val message: String = "",
    @Json(name = "data") val data: List<EquranSurahDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class EquranSurahDto(
    @Json(name = "nomor") val nomor: Int,
    @Json(name = "nama") val nama: String,
    @Json(name = "namaLatin") val namaLatin: String,
    @Json(name = "jumlahAyat") val jumlahAyat: Int,
    @Json(name = "tempatTurun") val tempatTurun: String,
    @Json(name = "arti") val arti: String,
    @Json(name = "deskripsi") val deskripsi: String = "",
    @Json(name = "audioFull") val audioFull: Map<String, String> = emptyMap()
)

@JsonClass(generateAdapter = true)
data class EquranSurahDetailResponse(
    @Json(name = "code") val code: Int = 200,
    @Json(name = "message") val message: String = "",
    @Json(name = "data") val data: EquranSurahDetailDto? = null
)

@JsonClass(generateAdapter = true)
data class EquranSurahDetailDto(
    @Json(name = "nomor") val nomor: Int,
    @Json(name = "nama") val nama: String,
    @Json(name = "namaLatin") val namaLatin: String,
    @Json(name = "jumlahAyat") val jumlahAyat: Int,
    @Json(name = "tempatTurun") val tempatTurun: String,
    @Json(name = "arti") val arti: String,
    @Json(name = "deskripsi") val deskripsi: String = "",
    @Json(name = "audioFull") val audioFull: Map<String, String> = emptyMap(),
    @Json(name = "ayat") val ayat: List<EquranAyahDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class EquranAyahDto(
    @Json(name = "nomorAyat") val nomorAyat: Int,
    @Json(name = "teksArab") val teksArab: String,
    @Json(name = "teksLatin") val teksLatin: String,
    @Json(name = "teksIndonesia") val teksIndonesia: String,
    @Json(name = "audio") val audio: Map<String, String> = emptyMap()
)

@JsonClass(generateAdapter = true)
data class EquranTafsirResponse(
    @Json(name = "code") val code: Int = 200,
    @Json(name = "message") val message: String = "",
    @Json(name = "data") val data: EquranTafsirDataDto? = null
)

@JsonClass(generateAdapter = true)
data class EquranTafsirDataDto(
    @Json(name = "nomor") val nomor: Int,
    @Json(name = "tafsir") val tafsir: List<EquranTafsirItemDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class EquranTafsirItemDto(
    @Json(name = "ayat") val ayat: Int,
    @Json(name = "teks") val teks: String
)
