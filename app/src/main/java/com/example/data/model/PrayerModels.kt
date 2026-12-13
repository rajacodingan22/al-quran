package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

enum class PrayerName(val displayName: String, val arabicName: String, val requestCode: Int) {
    SUBUH("Subuh", "الفجر", 101),
    TERBIT("Terbit", "الشروق", 102),
    DZUHUR("Dzuhur", "الظهر", 103),
    ASHAR("Ashar", "العصر", 104),
    MAGHRIB("Maghrib", "المغرب", 105),
    ISYA("Isya", "العشاء", 106)
}

enum class PrayerReminderMode(
    val label: String,
    val shortLabel: String,
    val description: String
) {
    ADZAN("Adzan Penuh", "Adzan", "Putar suara adzan & tampilkan notifikasi"),
    NOTIFICATION("Notifikasi & Getar", "Notif", "Tampilkan notifikasi pengingat tanpa suara adzan"),
    OFF("Nonaktif", "Mati", "Tidak ada pengingat untuk waktu sholat ini")
}

data class IndonesianCity(
    val name: String,
    val province: String,
    val latitude: Double,
    val longitude: Double,
    val utcOffsetHours: Int // WIB=7, WITA=8, WIT=9
)

data class PrayerTimeItem(
    val prayer: PrayerName,
    val time24: String, // "HH:mm"
    val isReminderSupported: Boolean = true,
    val isReminderEnabled: Boolean = true,
    val reminderMode: PrayerReminderMode = if (isReminderEnabled) PrayerReminderMode.ADZAN else PrayerReminderMode.OFF
)

data class PrayerSchedule(
    val city: IndonesianCity,
    val dateDisplay: String,
    val hijriDateDisplay: String,
    val times: List<PrayerTimeItem>,
    val isFromApi: Boolean = false,
    val isAutoDetectedLocation: Boolean = false
)

data class AdzanVoiceOption(
    val id: String,
    val name: String,
    val origin: String,
    val streamUrl: String
)

// Aladhan API DTOs
@JsonClass(generateAdapter = true)
data class AladhanResponse(
    @Json(name = "code") val code: Int = 200,
    @Json(name = "data") val data: AladhanDataDto? = null
)

@JsonClass(generateAdapter = true)
data class AladhanDataDto(
    @Json(name = "timings") val timings: AladhanTimingsDto? = null,
    @Json(name = "date") val date: AladhanDateDto? = null
)

@JsonClass(generateAdapter = true)
data class AladhanTimingsDto(
    @Json(name = "Fajr") val fajr: String = "",
    @Json(name = "Sunrise") val sunrise: String = "",
    @Json(name = "Dhuhr") val dhuhr: String = "",
    @Json(name = "Asr") val asr: String = "",
    @Json(name = "Maghrib") val maghrib: String = "",
    @Json(name = "Isha") val isha: String = ""
)

@JsonClass(generateAdapter = true)
data class AladhanDateDto(
    @Json(name = "readable") val readable: String = "",
    @Json(name = "hijri") val hijri: AladhanHijriDto? = null
)

@JsonClass(generateAdapter = true)
data class AladhanHijriDto(
    @Json(name = "day") val day: String = "",
    @Json(name = "month") val month: AladhanHijriMonthDto? = null,
    @Json(name = "year") val year: String = ""
)

@JsonClass(generateAdapter = true)
data class AladhanHijriMonthDto(
    @Json(name = "en") val en: String = ""
)
