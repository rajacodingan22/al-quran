package com.example.data.repository

import com.example.data.local.AyahEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.QuranDao
import com.example.data.local.ReadingStatEntity
import com.example.data.local.SurahEntity
import com.example.data.model.Ayah
import com.example.data.model.BookmarkItem
import com.example.data.model.ReadingStat
import com.example.data.model.StreakSummary
import com.example.data.model.Surah
import com.example.data.remote.EquranApiService
import com.example.data.seed.QuranCatalogData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class QuranRepository(
    private val dao: QuranDao,
    private val api: EquranApiService
) {
    val allSurahs: Flow<List<Surah>> = dao.observeAllSurahs().map { list ->
        list.map { it.toDomain() }
    }

    val favoriteSurahs: Flow<List<Surah>> = dao.observeFavoriteSurahs().map { list ->
        list.map { it.toDomain() }
    }

    val allBookmarks: Flow<List<BookmarkItem>> = dao.observeAllBookmarks().map { list ->
        list.map { it.toDomain() }
    }

    val cachedSurahNumbers: Flow<Set<Int>> = dao.observeCachedSurahNumbers().map { it.toSet() }

    val readingStats: Flow<List<ReadingStat>> = dao.observeReadingStats().map { entities ->
        buildLast7DaysStats(entities)
    }

    val streakSummary: Flow<StreakSummary> = dao.observeReadingStats().map { entities ->
        computeStreakSummary(entities)
    }

    suspend fun ensureSeededAndSyncCatalog() = withContext(Dispatchers.IO) {
        if (dao.getSurahCount() == 0) {
            dao.insertSurahsIfAbsent(QuranCatalogData.all114Surahs)
        }
        try {
            val response = api.getAllSurahs()
            if (response.data.isNotEmpty()) {
                val existingFavorites = dao.getSurahCount()
                val mapped = response.data.map { dto ->
                    val existing = if (existingFavorites > 0) dao.getSurahByNumber(dto.nomor) else null
                    val fallback = QuranCatalogData.all114Surahs.find { it.number == dto.nomor }
                    SurahEntity(
                        number = dto.nomor,
                        arabicName = dto.nama,
                        latinName = dto.namaLatin,
                        totalAyahs = dto.jumlahAyat,
                        revelationPlace = dto.tempatTurun,
                        meaning = dto.arti,
                        description = dto.deskripsi.replace(Regex("<[^>]*>"), ""),
                        juz = fallback?.juz ?: 1,
                        audioFullUrl = dto.audioFull["05"] ?: fallback?.audioFullUrl.orEmpty(),
                        isFavorite = existing?.isFavorite ?: (dto.nomor == 1 || dto.nomor == 2)
                    )
                }
                dao.upsertSurahs(mapped)
            }
        } catch (_: Exception) {
            // Keep pre-seeded catalog offline seamlessly
        }
    }

    suspend fun toggleFavorite(surahNumber: Int) = withContext(Dispatchers.IO) {
        val current = dao.getSurahByNumber(surahNumber) ?: return@withContext
        dao.updateFavorite(surahNumber, !current.isFavorite)
    }

    fun observeAyahs(surahNumber: Int): Flow<List<Ayah>> =
        dao.observeAyahsBySurah(surahNumber).map { list -> list.map { it.toDomain() } }

    suspend fun loadSurahAyahsAndTafsir(
        surahNumber: Int,
        selectedQariId: String
    ): Result<List<Ayah>> = withContext(Dispatchers.IO) {
        // Seed offline fallback immediately if DB has no ayahs yet for this surah
        val cached = dao.getAyahsBySurah(surahNumber)
        if (cached.isEmpty()) {
            val offline = QuranCatalogData.getOfflineFallbackAyahs(surahNumber)
            if (offline.isNotEmpty()) {
                dao.upsertAyahs(offline)
            }
        }

        try {
            val detailResp = api.getSurahDetail(surahNumber)
            val tafsirMap = try {
                api.getSurahTafsir(surahNumber).data?.tafsir?.associate { it.ayat to it.teks }.orEmpty()
            } catch (_: Exception) {
                emptyMap()
            }

            val detail = detailResp.data
            if (detail != null && detail.ayat.isNotEmpty()) {
                val existingTafsirMap = dao.getAyahsBySurah(surahNumber)
                    .associate { it.ayahNumber to it.tafsirText }

                val entities = detail.ayat.map { dto ->
                    val audioUrl = dto.audio[selectedQariId]
                        ?: dto.audio["05"]
                        ?: dto.audio.values.firstOrNull()
                        ?: QuranCatalogData.buildAyahAudioUrl(surahNumber, dto.nomorAyat, selectedQariId)
                    AyahEntity(
                        surahNumber = surahNumber,
                        ayahNumber = dto.nomorAyat,
                        arabicText = dto.teksArab,
                        latinText = dto.teksLatin,
                        translationId = dto.teksIndonesia,
                        tafsirText = tafsirMap[dto.nomorAyat]
                            ?: existingTafsirMap[dto.nomorAyat].orEmpty(),
                        audioUrl = audioUrl
                    )
                }
                dao.upsertAyahs(entities)

                // Also update Surah audioFullUrl if available
                val existingSurah = dao.getSurahByNumber(surahNumber)
                if (existingSurah != null) {
                    val fullUrl = detail.audioFull[selectedQariId]
                        ?: detail.audioFull["05"]
                        ?: existingSurah.audioFullUrl
                    dao.upsertSurahs(
                        listOf(
                            existingSurah.copy(
                                description = detail.deskripsi.replace(Regex("<[^>]*>"), ""),
                                audioFullUrl = fullUrl
                            )
                        )
                    )
                }
                return@withContext Result.success(entities.map { it.toDomain() })
            }
        } catch (e: Exception) {
            val fallbackNow = dao.getAyahsBySurah(surahNumber)
            if (fallbackNow.isNotEmpty()) {
                return@withContext Result.success(fallbackNow.map { it.toDomain() })
            }
            return@withContext Result.failure(e)
        }

        val current = dao.getAyahsBySurah(surahNumber)
        return@withContext if (current.isNotEmpty()) {
            Result.success(current.map { it.toDomain() })
        } else {
            Result.failure(IllegalStateException("Tidak dapat memuat ayat surah ini. Periksa koneksi internet Anda."))
        }
    }

    suspend fun downloadAllSurahsOffline(
        selectedQariId: String,
        isCancelled: () -> Boolean,
        onProgress: (completedCount: Int, totalCount: Int, currentSurahName: String) -> Unit
    ): Result<Int> = withContext(Dispatchers.IO) {
        val allSurahs = dao.getSurahCount().let { count ->
            if (count == 0) dao.insertSurahsIfAbsent(QuranCatalogData.all114Surahs)
            QuranCatalogData.all114Surahs
        }
        val total = allSurahs.size
        var completed = 0
        var failedCount = 0

        for (surahEntity in allSurahs) {
            if (isCancelled()) break
            onProgress(completed, total, surahEntity.latinName)

            val existing = dao.getAyahsBySurah(surahEntity.number)
            val alreadyComplete = existing.size >= surahEntity.totalAyahs &&
                existing.any { it.tafsirText.isNotBlank() }

            if (!alreadyComplete) {
                val res = loadSurahAyahsAndTafsir(surahEntity.number, selectedQariId)
                if (res.isFailure) {
                    failedCount++
                }
                kotlinx.coroutines.delay(45L)
            }
            completed++
            onProgress(completed, total, surahEntity.latinName)
        }

        val cachedNow = dao.getCachedSurahNumbers().size
        if (failedCount > 0 && cachedNow < total && !isCancelled()) {
            Result.failure(IllegalStateException("$cachedNow/$total surah tersimpan. Sebagian gagal diunduh, cek koneksi lalu ulangi."))
        } else {
            Result.success(cachedNow)
        }
    }

    suspend fun resolveSurahAudioUrl(surahNumber: Int, qariId: String): String = withContext(Dispatchers.IO) {
        try {
            val detail = api.getSurahDetail(surahNumber).data
            val apiUrl = detail?.audioFull?.get(qariId)
                ?: detail?.audioFull?.get("05")
                ?: detail?.audioFull?.values?.firstOrNull()
            if (!apiUrl.isNullOrBlank()) {
                return@withContext apiUrl
            }
        } catch (_: Exception) {
        }
        val cachedSurah = dao.getSurahByNumber(surahNumber)
        if (qariId == "05" && !cachedSurah?.audioFullUrl.isNullOrBlank()) {
            return@withContext cachedSurah!!.audioFullUrl
        }
        return@withContext QuranCatalogData.buildAudioFullUrl(surahNumber, qariId)
    }

    suspend fun toggleBookmark(
        surahNumber: Int,
        surahName: String,
        ayah: Ayah
    ): Boolean = withContext(Dispatchers.IO) {
        val existing = dao.getBookmark(surahNumber, ayah.ayahNumber)
        if (existing != null) {
            dao.deleteBookmark(surahNumber, ayah.ayahNumber)
            false
        } else {
            dao.insertBookmark(
                BookmarkEntity(
                    surahNumber = surahNumber,
                    surahName = surahName,
                    ayahNumber = ayah.ayahNumber,
                    arabicText = ayah.arabicText,
                    translationId = ayah.translationId
                )
            )
            true
        }
    }

    suspend fun removeBookmarkById(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteBookmarkById(id)
    }

    suspend fun searchAyahTranslations(query: String): List<Ayah> = withContext(Dispatchers.IO) {
        if (query.trim().length < 3) return@withContext emptyList()
        // Ensure offline fallback surahs are searchable even before opening them
        listOf(1, 2, 94, 112).forEach { sNum ->
            if (dao.getAyahsBySurah(sNum).isEmpty()) {
                val offline = QuranCatalogData.getOfflineFallbackAyahs(sNum)
                if (offline.isNotEmpty()) dao.upsertAyahs(offline)
            }
        }
        dao.searchCachedAyahs(query.trim()).map { it.toDomain() }
    }

    suspend fun recordAppOpenToday() = withContext(Dispatchers.IO) {
        val today = todayIso()
        val existing = dao.getStatByDate(today)
        if (existing == null) {
            dao.upsertReadingStat(
                ReadingStatEntity(
                    dateIso = today,
                    ayahsRead = 0,
                    minutesSpent = 1
                )
            )
        } else if (existing.minutesSpent <= 0 && existing.ayahsRead <= 0) {
            dao.upsertReadingStat(existing.copy(minutesSpent = 1))
        }
    }

    suspend fun logReadingActivity(ayahsDelta: Int, minutesDelta: Int = 1) = withContext(Dispatchers.IO) {
        val today = todayIso()
        val existing = dao.getStatByDate(today)
        val updated = ReadingStatEntity(
            dateIso = today,
            ayahsRead = (existing?.ayahsRead ?: 0) + ayahsDelta,
            minutesSpent = (existing?.minutesSpent ?: 0) + minutesDelta
        )
        dao.upsertReadingStat(updated)
    }

    private fun computeStreakSummary(entities: List<ReadingStatEntity>): StreakSummary {
        val activeDatesSet = entities
            .filter { it.ayahsRead > 0 || it.minutesSpent > 0 }
            .map { it.dateIso }
            .toSet()

        val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val todayCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayIso = isoFormat.format(todayCal.time)
        val hasToday = activeDatesSet.contains(todayIso)

        val sortedDescCals = activeDatesSet
            .sortedDescending()
            .mapNotNull { str ->
                runCatching { isoFormat.parse(str) }.getOrNull()?.let { parsed ->
                    Calendar.getInstance().apply {
                        time = parsed
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                }
            }

        // Batas 2 hari tidak buka: jika selisih > 2 hari sejak terakhir buka, streak direset ke 0 (atau 1 saat baru buka hari ini)
        var currentStreak = 0
        if (sortedDescCals.isNotEmpty()) {
            val gapFromToday = daysBetween(sortedDescCals.first(), todayCal)
            if (gapFromToday <= 2) {
                currentStreak = 1
                for (i in 0 until sortedDescCals.lastIndex) {
                    val gap = daysBetween(sortedDescCals[i + 1], sortedDescCals[i])
                    if (gap <= 2) {
                        currentStreak++
                    } else {
                        break
                    }
                }
            }
        }

        // Compute best streak across recorded dates using the same <= 2 day limit
        var bestStreak = currentStreak
        val sortedAscCals = sortedDescCals.reversed()
        var running = 0
        for (i in sortedAscCals.indices) {
            running = if (i == 0) {
                1
            } else {
                val gap = daysBetween(sortedAscCals[i - 1], sortedAscCals[i])
                if (gap <= 2) running + 1 else 1
            }
            if (running > bestStreak) bestStreak = running
        }

        // Last 7 days active flags
        val weekCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -6) }
        val weekFlags = (0 until 7).map {
            val iso = isoFormat.format(weekCal.time)
            weekCal.add(Calendar.DAY_OF_YEAR, 1)
            activeDatesSet.contains(iso)
        }

        return StreakSummary(
            currentStreakDays = currentStreak,
            bestStreakDays = bestStreak,
            totalActiveDays = activeDatesSet.size,
            hasLoggedToday = hasToday,
            weekActiveFlags = weekFlags
        )
    }

    private fun daysBetween(earlier: Calendar, later: Calendar): Int {
        val diffMs = later.timeInMillis - earlier.timeInMillis
        return kotlin.math.round(diffMs.toDouble() / 86_400_000.0).toInt()
    }

    private fun todayIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Calendar.getInstance().time)
    }

    private fun buildLast7DaysStats(entities: List<ReadingStatEntity>): List<ReadingStat> {
        val map = entities.associateBy { it.dateIso }
        val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayFormat = SimpleDateFormat("EEE", Locale("id", "ID"))
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -6)
        return (0 until 7).map {
            val iso = isoFormat.format(cal.time)
            val label = dayFormat.format(cal.time).take(3)
            val entry = map[iso]
            cal.add(Calendar.DAY_OF_YEAR, 1)
            ReadingStat(
                dateIso = iso,
                dayLabel = label,
                ayahsRead = entry?.ayahsRead ?: 0,
                minutesSpent = entry?.minutesSpent ?: 0
            )
        }
    }

    private fun SurahEntity.toDomain() = Surah(
        number = number,
        arabicName = arabicName,
        latinName = latinName,
        totalAyahs = totalAyahs,
        revelationPlace = revelationPlace,
        meaning = meaning,
        description = description,
        juz = juz,
        audioFullUrl = audioFullUrl,
        isFavorite = isFavorite
    )

    private fun AyahEntity.toDomain() = Ayah(
        surahNumber = surahNumber,
        ayahNumber = ayahNumber,
        arabicText = arabicText,
        latinText = latinText,
        translationId = translationId,
        tafsirText = tafsirText,
        audioUrl = audioUrl
    )

    private fun BookmarkEntity.toDomain() = BookmarkItem(
        id = id,
        surahNumber = surahNumber,
        surahName = surahName,
        ayahNumber = ayahNumber,
        arabicText = arabicText,
        translationId = translationId,
        createdAt = createdAt
    )
}
