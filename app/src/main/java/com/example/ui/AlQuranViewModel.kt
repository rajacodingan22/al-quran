package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlayerManager
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.AudioPlaybackState
import com.example.data.model.Ayah
import com.example.data.model.BookmarkItem
import com.example.data.model.DoaItem
import com.example.data.model.OfflineDownloadState
import com.example.data.model.PrayerName
import com.example.data.model.PrayerReminderMode
import com.example.data.model.PrayerSchedule
import com.example.data.model.PrayerTimeItem
import com.example.data.model.ReadingStat
import com.example.data.model.StreakSummary
import com.example.data.model.Surah
import com.example.data.model.UserPreferences
import com.example.data.prayer.PrayerTimeCalculator
import com.example.data.remote.AladhanApiService
import com.example.data.remote.EquranApiService
import com.example.data.repository.QuranRepository
import com.example.data.seed.DoaData
import com.example.data.seed.QuranCatalogData
import com.example.prayer.AdzanAlarmScheduler
import com.example.prayer.AdzanNotificationHelper
import com.example.prayer.AdzanPlaybackService
import com.example.prayer.AdzanTriggerGuard
import com.example.prayer.LocationDetector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

sealed interface ReaderUiState {
    data object Loading : ReaderUiState
    data class Success(val surah: Surah, val ayahs: List<Ayah>) : ReaderUiState
    data class Error(val message: String, val surah: Surah?) : ReaderUiState
}

data class NextPrayerInfo(
    val prayer: PrayerName,
    val time24: String,
    val countdownText: String,
    val isTomorrow: Boolean = false
)

class AlQuranViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val api = EquranApiService.create()
    private val aladhanApi = AladhanApiService.create()
    private val repository = QuranRepository(db.quranDao(), api)
    private val prefsRepository = UserPreferencesRepository(application)
    private val audioManager = AudioPlayerManager(application.applicationContext)

    val surahs: StateFlow<List<Surah>> = repository.allSurahs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteSurahs: StateFlow<List<Surah>> = repository.favoriteSurahs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<BookmarkItem>> = repository.allBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val readingStats: StateFlow<List<ReadingStat>> = repository.readingStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val streakSummary: StateFlow<StreakSummary> = repository.streakSummary
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StreakSummary())

    val autoNextAyah: StateFlow<Boolean> = audioManager.autoNextAyah

    private val _searchedAyahs = MutableStateFlow<List<Ayah>>(emptyList())
    val searchedAyahs: StateFlow<List<Ayah>> = _searchedAyahs.asStateFlow()

    val preferences: StateFlow<UserPreferences> = prefsRepository.userPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val audioState: StateFlow<AudioPlaybackState> = audioManager.state

    val activeAdzanPrayer: StateFlow<String?> = AdzanPlaybackService.activePrayerName

    private val _readerState = MutableStateFlow<ReaderUiState>(ReaderUiState.Loading)
    val readerState: StateFlow<ReaderUiState> = _readerState.asStateFlow()

    val cachedSurahNumbers: StateFlow<Set<Int>> = repository.cachedSurahNumbers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    private val _offlineDownloadState = MutableStateFlow(OfflineDownloadState())
    val offlineDownloadState: StateFlow<OfflineDownloadState> = _offlineDownloadState.asStateFlow()
    private var offlineDownloadJob: Job? = null

    private val _isDetectingLocation = MutableStateFlow(false)
    val isDetectingLocation: StateFlow<Boolean> = _isDetectingLocation.asStateFlow()

    private val _rawPrayerTimes = MutableStateFlow<Map<PrayerName, String>>(emptyMap())
    private val _hijriDate = MutableStateFlow("")
    private val _isPrayerFromApi = MutableStateFlow(false)

    val prayerSchedule: StateFlow<PrayerSchedule> = combine(
        _rawPrayerTimes,
        _hijriDate,
        _isPrayerFromApi,
        preferences
    ) { rawMap, hijri, fromApi, prefs ->
        buildScheduleFromMap(rawMap, hijri, fromApi, prefs)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        buildOfflinePrayerSchedule(UserPreferences())
    )

    private val _nextPrayerInfo = MutableStateFlow<NextPrayerInfo?>(null)
    val nextPrayerInfo: StateFlow<NextPrayerInfo?> = _nextPrayerInfo.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val doas: List<DoaItem> = DoaData.allDoas

    init {
        AdzanNotificationHelper.ensureChannel(application)
        viewModelScope.launch {
            repository.recordAppOpenToday()
            repository.ensureSeededAndSyncCatalog()
        }
        viewModelScope.launch {
            preferences.collect { prefs ->
                refreshPrayerScheduleForPrefs(prefs)
            }
        }
        startPrayerCountdownTicker()
    }

    private fun buildOfflinePrayerSchedule(prefs: UserPreferences): PrayerSchedule {
        val city = PrayerTimeCalculator.resolveLocation(
            prayerCityName = prefs.prayerCityName,
            useAutoLocation = prefs.useAutoLocation,
            detectedLabel = prefs.detectedLocationLabel,
            detectedLat = prefs.detectedLatitude,
            detectedLon = prefs.detectedLongitude,
            detectedUtcOffset = prefs.detectedUtcOffset
        )
        val now = Calendar.getInstance()
        val map = PrayerTimeCalculator.calculateDailyTimes(city, now)
        val dateDisplay = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID")).format(now.time)
        return PrayerSchedule(
            city = city,
            dateDisplay = dateDisplay,
            hijriDateDisplay = "",
            times = listOf(
                PrayerTimeItem(PrayerName.SUBUH, map[PrayerName.SUBUH].orEmpty(), true, prefs.subuhMode != PrayerReminderMode.OFF, prefs.subuhMode),
                PrayerTimeItem(PrayerName.TERBIT, map[PrayerName.TERBIT].orEmpty(), false, false),
                PrayerTimeItem(PrayerName.DZUHUR, map[PrayerName.DZUHUR].orEmpty(), true, prefs.dzuhurMode != PrayerReminderMode.OFF, prefs.dzuhurMode),
                PrayerTimeItem(PrayerName.ASHAR, map[PrayerName.ASHAR].orEmpty(), true, prefs.asharMode != PrayerReminderMode.OFF, prefs.asharMode),
                PrayerTimeItem(PrayerName.MAGHRIB, map[PrayerName.MAGHRIB].orEmpty(), true, prefs.maghribMode != PrayerReminderMode.OFF, prefs.maghribMode),
                PrayerTimeItem(PrayerName.ISYA, map[PrayerName.ISYA].orEmpty(), true, prefs.isyaMode != PrayerReminderMode.OFF, prefs.isyaMode)
            ),
            isFromApi = false,
            isAutoDetectedLocation = prefs.useAutoLocation
        )
    }

    private suspend fun refreshPrayerScheduleForPrefs(prefs: UserPreferences) {
        val city = PrayerTimeCalculator.resolveLocation(
            prayerCityName = prefs.prayerCityName,
            useAutoLocation = prefs.useAutoLocation,
            detectedLabel = prefs.detectedLocationLabel,
            detectedLat = prefs.detectedLatitude,
            detectedLon = prefs.detectedLongitude,
            detectedUtcOffset = prefs.detectedUtcOffset
        )
        val now = Calendar.getInstance()
        val offlineMap = PrayerTimeCalculator.calculateDailyTimes(city, now)
        if (_rawPrayerTimes.value.isEmpty()) {
            _rawPrayerTimes.value = offlineMap
        }

        val apiResult = withContext(Dispatchers.IO) {
            try {
                val dateKey = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(now.time)
                val resp = aladhanApi.getTimingsByCoordinates(
                    dateDdMmYyyy = dateKey,
                    latitude = city.latitude,
                    longitude = city.longitude,
                    method = 20
                )
                val timings = resp.data?.timings
                if (timings != null) {
                    val map = mapOf(
                        PrayerName.SUBUH to timings.fajr.take(5),
                        PrayerName.TERBIT to timings.sunrise.take(5),
                        PrayerName.DZUHUR to timings.dhuhr.take(5),
                        PrayerName.ASHAR to timings.asr.take(5),
                        PrayerName.MAGHRIB to timings.maghrib.take(5),
                        PrayerName.ISYA to timings.isha.take(5)
                    )
                    val hijri = resp.data.date?.hijri?.let {
                        "${it.day} ${it.month?.en.orEmpty()} ${it.year} H"
                    }.orEmpty()
                    Pair(map, hijri)
                } else null
            } catch (_: Exception) {
                null
            }
        }

        if (apiResult != null) {
            _rawPrayerTimes.value = apiResult.first
            _hijriDate.value = apiResult.second
            _isPrayerFromApi.value = true
        } else {
            _rawPrayerTimes.value = offlineMap
            _isPrayerFromApi.value = false
        }

        val schedule = buildScheduleFromMap(_rawPrayerTimes.value, _hijriDate.value, _isPrayerFromApi.value, prefs)
        AdzanAlarmScheduler.scheduleDailyPrayers(getApplication(), schedule, prefs)
    }

    private fun buildScheduleFromMap(
        map: Map<PrayerName, String>,
        hijri: String,
        fromApi: Boolean,
        prefs: UserPreferences
    ): PrayerSchedule {
        val city = PrayerTimeCalculator.resolveLocation(
            prayerCityName = prefs.prayerCityName,
            useAutoLocation = prefs.useAutoLocation,
            detectedLabel = prefs.detectedLocationLabel,
            detectedLat = prefs.detectedLatitude,
            detectedLon = prefs.detectedLongitude,
            detectedUtcOffset = prefs.detectedUtcOffset
        )
        val now = Calendar.getInstance()
        val effectiveMap = map.ifEmpty { PrayerTimeCalculator.calculateDailyTimes(city, now) }
        val dateDisplay = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID")).format(now.time)
        return PrayerSchedule(
            city = city,
            dateDisplay = dateDisplay,
            hijriDateDisplay = hijri,
            times = listOf(
                PrayerTimeItem(PrayerName.SUBUH, effectiveMap[PrayerName.SUBUH].orEmpty(), true, prefs.subuhMode != PrayerReminderMode.OFF, prefs.subuhMode),
                PrayerTimeItem(PrayerName.TERBIT, effectiveMap[PrayerName.TERBIT].orEmpty(), false, false),
                PrayerTimeItem(PrayerName.DZUHUR, effectiveMap[PrayerName.DZUHUR].orEmpty(), true, prefs.dzuhurMode != PrayerReminderMode.OFF, prefs.dzuhurMode),
                PrayerTimeItem(PrayerName.ASHAR, effectiveMap[PrayerName.ASHAR].orEmpty(), true, prefs.asharMode != PrayerReminderMode.OFF, prefs.asharMode),
                PrayerTimeItem(PrayerName.MAGHRIB, effectiveMap[PrayerName.MAGHRIB].orEmpty(), true, prefs.maghribMode != PrayerReminderMode.OFF, prefs.maghribMode),
                PrayerTimeItem(PrayerName.ISYA, effectiveMap[PrayerName.ISYA].orEmpty(), true, prefs.isyaMode != PrayerReminderMode.OFF, prefs.isyaMode)
            ),
            isFromApi = fromApi,
            isAutoDetectedLocation = prefs.useAutoLocation
        )
    }

    private fun startPrayerCountdownTicker() {
        viewModelScope.launch {
            while (true) {
                val schedule = prayerSchedule.value
                val prefs = preferences.value
                val now = Calendar.getInstance()
                val nowHhMm = "%02d:%02d".format(
                    now.get(Calendar.HOUR_OF_DAY),
                    now.get(Calendar.MINUTE)
                )

                val matchingNow = schedule.times.find {
                    it.isReminderSupported && it.reminderMode != PrayerReminderMode.OFF && it.time24 == nowHhMm
                }
                if (matchingNow != null && now.get(Calendar.SECOND) <= 12) {
                    val minuteKey = "%04d-%02d-%02d-%s-%s".format(
                        now.get(Calendar.YEAR),
                        now.get(Calendar.MONTH) + 1,
                        now.get(Calendar.DAY_OF_MONTH),
                        matchingNow.prayer.name,
                        matchingNow.time24
                    )
                    if (AdzanTriggerGuard.tryClaimTrigger(getApplication(), minuteKey)) {
                        val voice = PrayerTimeCalculator.adzanVoices.find { it.id == prefs.selectedAdzanId }
                            ?: PrayerTimeCalculator.adzanVoices.first()
                        AdzanAlarmScheduler.triggerImmediateReminder(
                            context = getApplication(),
                            prayerName = matchingNow.prayer.displayName,
                            prayerTime = matchingNow.time24,
                            cityName = schedule.city.name,
                            adzanEnabled = matchingNow.reminderMode == PrayerReminderMode.ADZAN,
                            adzanUrl = voice.streamUrl,
                            scheduledAtMs = System.currentTimeMillis()
                        )
                        _snackbarMessage.value = "Waktu sholat ${matchingNow.prayer.displayName} telah tiba!"
                    }
                }

                _nextPrayerInfo.value = computeNextPrayer(schedule, now)
                delay(1000L)
            }
        }
    }

    private fun computeNextPrayer(schedule: PrayerSchedule, now: Calendar): NextPrayerInfo? {
        val candidates = schedule.times.filter { it.prayer != PrayerName.TERBIT && it.time24.contains(":") }
        if (candidates.isEmpty()) return null

        for (item in candidates) {
            val cal = parseToTodayCal(item.time24, now) ?: continue
            val diffMs = cal.timeInMillis - now.timeInMillis
            if (diffMs > 0L) {
                return NextPrayerInfo(
                    prayer = item.prayer,
                    time24 = item.time24,
                    countdownText = formatCountdown(diffMs),
                    isTomorrow = false
                )
            }
        }

        // Next day's Subuh
        val subuh = candidates.first()
        val tomorrowSubuh = parseToTodayCal(subuh.time24, now)?.apply { add(Calendar.DAY_OF_YEAR, 1) }
        val diffMs = (tomorrowSubuh?.timeInMillis ?: now.timeInMillis) - now.timeInMillis
        return NextPrayerInfo(
            prayer = subuh.prayer,
            time24 = subuh.time24,
            countdownText = formatCountdown(diffMs.coerceAtLeast(0L)),
            isTomorrow = true
        )
    }

    private fun parseToTodayCal(time24: String, base: Calendar): Calendar? {
        val parts = time24.trim().split(":")
        if (parts.size < 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].take(2).toIntOrNull() ?: return null
        return (base.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, h)
            set(Calendar.MINUTE, m)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    private fun formatCountdown(ms: Long): String {
        val totalSec = ms / 1000L
        val hours = totalSec / 3600L
        val mins = (totalSec % 3600L) / 60L
        val secs = totalSec % 60L
        return "%02d:%02d:%02d".format(hours, mins, secs)
    }

    fun selectPrayerCity(cityName: String) {
        viewModelScope.launch {
            prefsRepository.updatePrayerCity(cityName)
            _snackbarMessage.value = "Kota jadwal sholat diubah ke $cityName"
        }
    }

    fun detectLocationAutomatically() {
        if (_isDetectingLocation.value) return
        viewModelScope.launch {
            _isDetectingLocation.value = true
            val result = LocationDetector.detectCurrentLocation(getApplication())
            result.fold(
                onSuccess = { detected ->
                    prefsRepository.updateAutoDetectedLocation(
                        label = detected.label,
                        nearestCityName = detected.nearestCityName,
                        latitude = detected.latitude,
                        longitude = detected.longitude,
                        utcOffsetHours = detected.utcOffsetHours
                    )
                    _snackbarMessage.value = "Lokasi terdeteksi: ${detected.label}"
                },
                onFailure = { err ->
                    _snackbarMessage.value = err.message ?: "Gagal mendeteksi lokasi otomatis"
                }
            )
            _isDetectingLocation.value = false
        }
    }

    fun updatePrayerReminderMode(prayer: PrayerName, mode: PrayerReminderMode) {
        viewModelScope.launch {
            prefsRepository.updatePrayerReminderMode(prayer, mode)
            _snackbarMessage.value = when (mode) {
                PrayerReminderMode.ADZAN -> "Adzan penuh ${prayer.displayName} diaktifkan"
                PrayerReminderMode.NOTIFICATION -> "Pengingat ${prayer.displayName} diubah ke notifikasi saja"
                PrayerReminderMode.OFF -> "Pengingat ${prayer.displayName} dinonaktifkan"
            }
        }
    }

    fun togglePrayerReminder(prayer: PrayerName, enabled: Boolean) {
        updatePrayerReminderMode(
            prayer = prayer,
            mode = if (enabled) PrayerReminderMode.ADZAN else PrayerReminderMode.OFF
        )
    }

    fun updateAdzanSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.updateAdzanSoundEnabled(enabled)
        }
    }

    fun updateSelectedAdzan(adzanId: String) {
        viewModelScope.launch {
            prefsRepository.updateSelectedAdzan(adzanId)
        }
    }

    fun startOfflineDownload() {
        if (_offlineDownloadState.value.isDownloading) return
        offlineDownloadJob?.cancel()
        offlineDownloadJob = viewModelScope.launch {
            val qariId = preferences.value.selectedQariId
            _offlineDownloadState.value = OfflineDownloadState(
                isDownloading = true,
                downloadedCount = cachedSurahNumbers.value.size,
                totalCount = 114,
                currentSurahName = "Mempersiapkan...",
                errorMessage = null
            )
            val result = repository.downloadAllSurahsOffline(
                selectedQariId = qariId,
                isCancelled = { !_offlineDownloadState.value.isDownloading },
                onProgress = { completed, total, surahName ->
                    _offlineDownloadState.value = _offlineDownloadState.value.copy(
                        downloadedCount = completed,
                        totalCount = total,
                        currentSurahName = surahName
                    )
                }
            )
            val wasCancelled = !_offlineDownloadState.value.isDownloading
            result.fold(
                onSuccess = { totalCached ->
                    _offlineDownloadState.value = OfflineDownloadState(
                        isDownloading = false,
                        downloadedCount = totalCached,
                        totalCount = 114,
                        currentSurahName = ""
                    )
                    if (!wasCancelled) {
                        _snackbarMessage.value = "Al-Qur'an offline siap ($totalCached/114 surah tersimpan)"
                    }
                },
                onFailure = { err ->
                    _offlineDownloadState.value = _offlineDownloadState.value.copy(
                        isDownloading = false,
                        errorMessage = err.message
                    )
                    _snackbarMessage.value = err.message ?: "Sebagian surah gagal diunduh"
                }
            )
        }
    }

    fun cancelOfflineDownload() {
        _offlineDownloadState.value = _offlineDownloadState.value.copy(isDownloading = false)
        offlineDownloadJob?.cancel()
        _snackbarMessage.value = "Unduhan offline dijeda. Surah yang sudah selesai tetap tersimpan."
    }

    fun reschedulePrayerAlarms() {
        val schedule = prayerSchedule.value
        val prefs = preferences.value
        AdzanAlarmScheduler.scheduleDailyPrayers(getApplication(), schedule, prefs)
    }

    fun testAdzanReminder() {
        val next = nextPrayerInfo.value
        val prefs = preferences.value
        val voice = PrayerTimeCalculator.adzanVoices.find { it.id == prefs.selectedAdzanId }
            ?: PrayerTimeCalculator.adzanVoices.first()
        val prayerName = next?.prayer?.displayName ?: "Dzuhur"
        val prayerTime = next?.time24 ?: "12:00"
        AdzanAlarmScheduler.triggerImmediateReminder(
            context = getApplication(),
            prayerName = prayerName,
            prayerTime = prayerTime,
            cityName = prayerSchedule.value.city.name,
            adzanEnabled = prefs.adzanSoundEnabled,
            adzanUrl = voice.streamUrl
        )
        _snackbarMessage.value = "Menguji pengingat & suara adzan $prayerName"
    }

    fun stopAdzan() {
        AdzanPlaybackService.stopAdzan(getApplication())
    }

    fun loadSurah(surahNumber: Int) {
        viewModelScope.launch {
            _readerState.value = ReaderUiState.Loading
            val surah = surahs.value.find { it.number == surahNumber }
                ?: QuranCatalogData.all114Surahs.find { it.number == surahNumber }?.let {
                    Surah(
                        number = it.number,
                        arabicName = it.arabicName,
                        latinName = it.latinName,
                        totalAyahs = it.totalAyahs,
                        revelationPlace = it.revelationPlace,
                        meaning = it.meaning,
                        juz = it.juz,
                        audioFullUrl = it.audioFullUrl,
                        isFavorite = it.isFavorite
                    )
                }
            val qariId = preferences.value.selectedQariId
            val result = repository.loadSurahAyahsAndTafsir(surahNumber, qariId)
            val refreshedSurah = surahs.value.find { it.number == surahNumber } ?: surah
            result.fold(
                onSuccess = { ayahs ->
                    if (refreshedSurah != null) {
                        _readerState.value = ReaderUiState.Success(refreshedSurah, ayahs)
                    } else {
                        _readerState.value = ReaderUiState.Error("Surah tidak ditemukan", null)
                    }
                },
                onFailure = { err ->
                    _readerState.value = ReaderUiState.Error(
                        err.localizedMessage ?: "Gagal memuat surah. Periksa koneksi internet.",
                        refreshedSurah
                    )
                }
            )
        }
    }

    fun markAyahAsLastRead(surah: Surah, ayahNumber: Int) {
        viewModelScope.launch {
            prefsRepository.updateLastRead(
                surahNumber = surah.number,
                surahName = surah.latinName,
                ayah = ayahNumber,
                juz = surah.juz
            )
            repository.logReadingActivity(ayahsDelta = 1, minutesDelta = 1)
            _snackbarMessage.value = "Ditandai terakhir dibaca: ${surah.latinName} Ayat $ayahNumber"
        }
    }

    fun logReadingSession(ayahCount: Int, minutes: Int = 2) {
        viewModelScope.launch {
            repository.logReadingActivity(ayahsDelta = ayahCount, minutesDelta = minutes)
            _snackbarMessage.value = "+$ayahCount ayat dicatat ke perjalanan istiqomah hari ini"
        }
    }

    fun logDzikirCheckIn() {
        viewModelScope.launch {
            repository.logReadingActivity(ayahsDelta = 0, minutesDelta = 1)
            _snackbarMessage.value = "Target dzikir tercapai & tercatat ke streak hari ini"
        }
    }

    fun toggleAutoNextAyah() {
        audioManager.toggleAutoNextAyah()
    }

    fun searchAyahTranslations(query: String) {
        viewModelScope.launch {
            _searchedAyahs.value = repository.searchAyahTranslations(query)
        }
    }

    fun toggleFavorite(surahNumber: Int) {
        viewModelScope.launch {
            repository.toggleFavorite(surahNumber)
        }
    }

    fun toggleBookmark(surah: Surah, ayah: Ayah) {
        viewModelScope.launch {
            val added = repository.toggleBookmark(surah.number, surah.latinName, ayah)
            _snackbarMessage.value = if (added) {
                "Ayat ${surah.latinName}:${ayah.ayahNumber} disimpan ke Bookmark"
            } else {
                "Bookmark ${surah.latinName}:${ayah.ayahNumber} dihapus"
            }
        }
    }

    fun removeBookmark(id: Long) {
        viewModelScope.launch {
            repository.removeBookmarkById(id)
        }
    }

    fun playSurahAudio(surah: Surah) {
        val qariId = preferences.value.selectedQariId
        viewModelScope.launch {
            val apiUrl = repository.resolveSurahAudioUrl(surah.number, qariId)
            audioManager.playSurah(
                surahNumber = surah.number,
                surahName = surah.latinName,
                audioUrl = apiUrl,
                qariId = qariId
            )
        }
    }

    fun playAyahAudio(surah: Surah, ayah: Ayah) {
        val qariId = preferences.value.selectedQariId
        val url = ayah.audioUrl.ifBlank {
            QuranCatalogData.buildAyahAudioUrl(surah.number, ayah.ayahNumber, qariId)
        }
        audioManager.playAyah(
            surahNumber = surah.number,
            surahName = surah.latinName,
            ayahNumber = ayah.ayahNumber,
            audioUrl = url,
            qariId = qariId
        )
    }

    fun togglePlayPause() = audioManager.togglePlayPause()

    fun nextAudio() = audioManager.nextAyah()

    fun prevAudio() = audioManager.previousAyah()

    fun seekAudio(positionMs: Long) = audioManager.seekTo(positionMs)

    fun stopAudio() = audioManager.stop()

    fun clearAudioError() = audioManager.clearError()

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun updateArabicFontSize(size: Float) {
        viewModelScope.launch { prefsRepository.updateArabicFontSize(size) }
    }

    fun updateShowLatin(show: Boolean) {
        viewModelScope.launch { prefsRepository.updateShowLatin(show) }
    }

    fun updateShowTranslation(show: Boolean) {
        viewModelScope.launch { prefsRepository.updateShowTranslation(show) }
    }

    fun updateSelectedQari(qariId: String) {
        viewModelScope.launch { prefsRepository.updateSelectedQari(qariId) }
    }

    fun updateDailyTarget(target: Int) {
        viewModelScope.launch { prefsRepository.updateDailyTarget(target) }
    }

    fun updateUserName(name: String) {
        viewModelScope.launch { prefsRepository.updateUserName(name) }
    }

    fun updateDarkMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.updateDarkMode(enabled) }
    }

    fun updateShowInAppDynamicIsland(show: Boolean) {
        viewModelScope.launch { prefsRepository.updateShowInAppDynamicIsland(show) }
    }

    fun updateDynamicIslandAtBottom(atBottom: Boolean) {
        viewModelScope.launch { prefsRepository.updateDynamicIslandAtBottom(atBottom) }
    }

    override fun onCleared() {
        super.onCleared()
        // Keep background murottal service alive after Activity/ViewModel closes
    }
}
