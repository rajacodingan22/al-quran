package com.example.data.prayer

import com.example.data.model.AdzanVoiceOption
import com.example.data.model.IndonesianCity
import com.example.data.model.PrayerName
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {
    val adzanVoices: List<AdzanVoiceOption> = listOf(
        AdzanVoiceOption(
            id = "makkah",
            name = "Adzan Makkah (Masjidil Haram)",
            origin = "Makkah",
            streamUrl = "https://cdn.aladhan.com/audio/adhans/a2.mp3"
        ),
        AdzanVoiceOption(
            id = "madinah",
            name = "Adzan Madinah (Masjid Nabawi)",
            origin = "Madinah",
            streamUrl = "https://cdn.aladhan.com/audio/adhans/a4.mp3"
        ),
        AdzanVoiceOption(
            id = "alafasy",
            name = "Adzan Misyari Rasyid Al-Afasi",
            origin = "Kuwait",
            streamUrl = "https://cdn.aladhan.com/audio/adhans/a1.mp3"
        )
    )

    val indonesianCities: List<IndonesianCity> = listOf(
        IndonesianCity("Jakarta", "DKI Jakarta", -6.2088, 106.8456, 7),
        IndonesianCity("Bandung", "Jawa Barat", -6.9175, 107.6191, 7),
        IndonesianCity("Surabaya", "Jawa Timur", -7.2575, 112.7521, 7),
        IndonesianCity("Medan", "Sumatera Utara", 3.5952, 98.6722, 7),
        IndonesianCity("Semarang", "Jawa Tengah", -6.9667, 110.4167, 7),
        IndonesianCity("Yogyakarta", "DI Yogyakarta", -7.7956, 110.3695, 7),
        IndonesianCity("Makassar", "Sulawesi Selatan", -5.1477, 119.4327, 8),
        IndonesianCity("Palembang", "Sumatera Selatan", -2.9761, 104.7754, 7),
        IndonesianCity("Tangerang", "Banten", -6.1783, 106.6319, 7),
        IndonesianCity("Bekasi", "Jawa Barat", -6.2383, 106.9756, 7),
        IndonesianCity("Depok", "Jawa Barat", -6.4025, 106.7942, 7),
        IndonesianCity("Bogor", "Jawa Barat", -6.5971, 106.8060, 7),
        IndonesianCity("Malang", "Jawa Timur", -7.9666, 112.6326, 7),
        IndonesianCity("Solo", "Jawa Tengah", -7.5755, 110.8243, 7),
        IndonesianCity("Denpasar", "Bali", -8.6705, 115.2126, 8),
        IndonesianCity("Banjarmasin", "Kalimantan Selatan", -3.3194, 114.5908, 8),
        IndonesianCity("Pontianak", "Kalimantan Barat", -0.0263, 109.3425, 7),
        IndonesianCity("Padang", "Sumatera Barat", -0.9471, 100.4172, 7),
        IndonesianCity("Pekanbaru", "Riau", 0.5071, 101.4478, 7),
        IndonesianCity("Bandar Lampung", "Lampung", -5.4292, 105.2610, 7),
        IndonesianCity("Batam", "Kepulauan Riau", 1.0456, 104.0305, 7),
        IndonesianCity("Balikpapan", "Kalimantan Timur", -1.2379, 116.8529, 8),
        IndonesianCity("Samarinda", "Kalimantan Timur", -0.5022, 117.1536, 8),
        IndonesianCity("Manado", "Sulawesi Utara", 1.4748, 124.8421, 8),
        IndonesianCity("Mataram", "NTB", -8.5833, 116.1167, 8),
        IndonesianCity("Banda Aceh", "Aceh", 5.5483, 95.3238, 7),
        IndonesianCity("Jambi", "Jambi", -1.6101, 103.6131, 7),
        IndonesianCity("Cirebon", "Jawa Barat", -6.7320, 108.5523, 7),
        IndonesianCity("Palu", "Sulawesi Tengah", -0.8917, 119.8707, 8),
        IndonesianCity("Ambon", "Maluku", -3.6954, 128.1814, 9),
        IndonesianCity("Kupang", "NTT", -10.1772, 123.6070, 8),
        IndonesianCity("Jayapura", "Papua", -2.5916, 140.6690, 9)
    )

    fun findCity(name: String): IndonesianCity {
        return indonesianCities.find { it.name.equals(name, ignoreCase = true) }
            ?: indonesianCities.first()
    }

    fun findNearestCity(latitude: Double, longitude: Double): IndonesianCity {
        return indonesianCities.minByOrNull { city ->
            val dLat = rad(city.latitude - latitude)
            val dLon = rad(city.longitude - longitude)
            val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(rad(latitude)) * cos(rad(city.latitude)) *
                sin(dLon / 2) * sin(dLon / 2)
            2 * atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
        } ?: indonesianCities.first()
    }

    fun resolveLocation(
        prayerCityName: String,
        useAutoLocation: Boolean,
        detectedLabel: String,
        detectedLat: Double,
        detectedLon: Double,
        detectedUtcOffset: Int
    ): IndonesianCity {
        val baseCity = findCity(prayerCityName)
        if (!useAutoLocation || (detectedLat == 0.0 && detectedLon == 0.0)) {
            return baseCity
        }
        val nearest = findNearestCity(detectedLat, detectedLon)
        return IndonesianCity(
            name = detectedLabel.ifBlank { nearest.name },
            province = nearest.province,
            latitude = detectedLat,
            longitude = detectedLon,
            utcOffsetHours = detectedUtcOffset.coerceIn(7, 9)
        )
    }

    /**
     * Offline astronomical calculation following Kemenag RI parameters:
     * Fajr = 20 deg, Isha = 18 deg, Asr = Shafi'i (shadow = 1), ihtiyati = +2 min.
     */
    fun calculateDailyTimes(city: IndonesianCity, calendar: Calendar): Map<PrayerName, String> {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val jd = julianDay(year, month, day) - city.longitude / (15.0 * 24.0)
        val (declination, eqTime) = sunPosition(jd + 0.5)

        val transit = 12.0 + city.utcOffsetHours - city.longitude / 15.0 - eqTime

        val fajrAngle = 20.0
        val ishaAngle = 18.0
        val sunriseAngle = 0.833

        val fajr = transit - hourAngle(city.latitude, declination, -fajrAngle) + 2.0 / 60.0
        val sunrise = transit - hourAngle(city.latitude, declination, -sunriseAngle)
        val dhuhr = transit + 2.0 / 60.0
        val asrElevation = deg(atan(1.0 / (1.0 + tan(rad(kotlin.math.abs(city.latitude - declination))))))
        val asr = transit + hourAngle(city.latitude, declination, asrElevation) + 2.0 / 60.0
        val maghrib = transit + hourAngle(city.latitude, declination, -sunriseAngle) + 2.0 / 60.0
        val isha = transit + hourAngle(city.latitude, declination, -ishaAngle) + 2.0 / 60.0

        return mapOf(
            PrayerName.SUBUH to formatHours(fajr),
            PrayerName.TERBIT to formatHours(sunrise),
            PrayerName.DZUHUR to formatHours(dhuhr),
            PrayerName.ASHAR to formatHours(asr),
            PrayerName.MAGHRIB to formatHours(maghrib),
            PrayerName.ISYA to formatHours(isha)
        )
    }

    private fun julianDay(y: Int, m: Int, d: Int): Double {
        var year = y
        var month = m
        if (month <= 2) {
            year -= 1
            month += 12
        }
        val a = floor(year / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (year + 4716)) + floor(30.6001 * (month + 1)) + d + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(rad(g)) + 0.020 * sin(rad(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = deg(atan2(cos(rad(e)) * sin(rad(l)), cos(rad(l)))) / 15.0
        val eqTime = q / 15.0 - fixHour(ra)
        val decl = deg(asin(sin(rad(e)) * sin(rad(l))))
        return decl to eqTime
    }

    private fun hourAngle(lat: Double, decl: Double, altDeg: Double): Double {
        val cosH = (sin(rad(altDeg)) - sin(rad(lat)) * sin(rad(decl))) /
            (cos(rad(lat)) * cos(rad(decl)))
        val clamped = cosH.coerceIn(-1.0, 1.0)
        return deg(acos(clamped)) / 15.0
    }

    private fun formatHours(hours: Double): String {
        val hFixed = fixHour(hours + 0.5 / 60.0)
        val h = floor(hFixed).toInt()
        val m = floor((hFixed - h) * 60.0).toInt()
        return "%02d:%02d".format(h, m)
    }

    private fun rad(d: Double) = d * PI / 180.0
    private fun deg(r: Double) = r * 180.0 / PI
    private fun fixAngle(a: Double): Double {
        val res = a % 360.0
        return if (res < 0) res + 360.0 else res
    }
    private fun fixHour(h: Double): Double {
        val res = h % 24.0
        return if (res < 0) res + 24.0 else res
    }
}
