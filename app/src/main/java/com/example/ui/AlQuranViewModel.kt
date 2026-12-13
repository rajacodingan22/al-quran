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
import com.example.data.model.PrayerName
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
import kotlinx.coroutines.Dispatchers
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
    private val audioManager = AudioPlayerManager()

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

    private val _autoNextAyah = MutableStateFlow(true)
    val autoNextAyah: StateFlow<Boolean> = _autoNextAyah.asStateFlow()

    private val _searchedAyahs = MutableStateFlow<List<Ayah>>(emptyList())
    val searchedAyahs: StateFlow<List<Ayah>> = _searchedAyahs.asStateFlow()

    val preferences: StateFlow<UserPreferences> = prefsRepository.userPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val audioState: StateFlow<AudioPlaybackState> = audioManager.state

    val activeAdzanPrayer: StateFlow<String?> = AdzanPlaybackService.activePrayerName

    private val _readerState = MutableStateFlow<ReaderUiState>(ReaderUiState.Loading)
    val readerState: StateFlow<ReaderUiState> = _readerState.asStateFlow()

    private val _rawPrayerTimes = MutableStateFlow<Map<PrayerName, String>>(emptyMap())
    private val _hijriDate = MutableStateFlow("")
    private val _isPrayerFromApi = MutableStateFlow(false)

    val prayerSchedule: StateFlow<PrayerSchedule> = combine(
        _rawPrayerTimes,
        _hijriDate,
        _isPrayerFromApi,
        preferences
    ) { rawMap, hijri, fromApi, prefs ->
        val city = PrayerTimeCalculator.findCity(prefs.prayerCityName)
        val now = Calendar.getInstance()
        val effectiveMap = rawMap.ifEmpty { PrayerTimeCalculator.calculateDailyTimes(city, now) }
        val dateDisplay = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID")).format(now.time)

        val items = listOf(
            PrayerTimeItem(PrayerName.SUBUH, effectiveMap[PrayerName.SUBUH].orEmpty(), true, prefs.notifySubuh),
            PrayerTimeItem(PrayerName.TERBIT, effectiveMap[PrayerName.TERBIT].orEmpty(), false, false),
            PrayerTimeItem(PrayerName.DZUHUR, effectiveMap[PrayerName.DZUHUR].orEmpty(), true, prefs.notifyDzuhur),
            PrayerTimeItem(PrayerName.ASHAR, effectiveMap[PrayerName.ASHAR].orEmpty(), true, prefs.notifyAshar),
            PrayerTimeItem(PrayerName.MAGHRIB, effectiveMap[PrayerName.MAGHRIB].orEmpty(), true, prefs.notifyMaghrib),
            PrayerTimeItem(PrayerName.ISYA, effectiveMap[PrayerName.ISYA].orEmpty(), true, prefs.notifyIsya)
        )

        PrayerSchedule(
            city = city,
            dateDisplay = dateDisplay,
            hijriDateDisplay = hijri,
            times = items,
            isFromApi = fromApi
        )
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
    private var lastTriggeredMinuteKey: String? = null

    init {
        AdzanNotificationHelper.ensureChannel(application)
        audioManager.setOnAyahCompletedListener { surahNum, completedAyah ->
            if (_autoNextAyah.value) {
                val state = _readerState.value
                if (state is ReaderUiState.Success && state.surah.number == surahNum) {
                    val nextAyah = state.ayahs.find { it.ayahNumber == completedAyah + 1 }
                    if (nextAyah != null) {
                        playAyahAudio(state.surah, nextAyah)
                    }
                }
            }
        }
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
        val city = PrayerTimeCalculator.findCity(prefs.prayerCityName)
        val now = Calendar.getInstance()
        val map = PrayerTimeCalculator.calculateDailyTimes(city, now)
        val dateDisplay = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID")).format(now.time)
        return PrayerSchedule(
            city = city,
            dateDisplay = dateDisplay,
            hijriDateDisplay = "",
            times = listOf(
                PrayerTimeItem(PrayerName.SUBUH, map[PrayerName.SUBUH].orEmpty(), true, prefs.notifySubuh),
                PrayerTimeItem(PrayerName.TERBIT, map[PrayerName.TERBIT].orEmpty(), false, false),
                PrayerTimeItem(PrayerName.DZUHUR, map[PrayerName.DZUHUR].orEmpty(), true, prefs.notifyDzuhur),
                PrayerTimeItem(PrayerName.ASHAR, map[PrayerName.ASHAR].orEmpty(), true, prefs.notifyAshar),
                PrayerTimeItem(PrayerName.MAGHRIB, map[PrayerName.MAGHRIB].orEmpty(), true, prefs.notifyMaghrib),
                PrayerTimeItem(PrayerName.ISYA, map[PrayerName.ISYA].orEmpty(), true, prefs.notifyIsya)
            ),
            isFromApi = false
        )
    }

    private suspend fun refreshPrayerScheduleForPrefs(prefs: UserPreferences) {
        val city = PrayerTimeCalculator.findCity(prefs.prayerCityName)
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
        val city = PrayerTimeCalculator.findCity(prefs.prayerCityName)
        val now = Calendar.getInstance()
        val dateDisplay = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID")).format(now.time)
        return PrayerSchedule(
            city = city,
            dateDisplay = dateDisplay,
            hijriDateDisplay = hijri,
            times = listOf(
                PrayerTimeItem(PrayerName.SUBUH, map[PrayerName.SUBUH].orEmpty(), true, prefs.notifySubuh),
                PrayerTimeItem(PrayerName.TERBIT, map[PrayerName.TERBIT].orEmpty(), false, false),
                PrayerTimeItem(PrayerName.DZUHUR, map[PrayerName.DZUHUR].orEmpty(), true, prefs.notifyDzuhur),
                PrayerTimeItem(PrayerName.ASHAR, map[PrayerName.ASHAR].orEmpty(), true, prefs.notifyAshar),
                PrayerTimeItem(PrayerName.MAGHRIB, map[PrayerName.MAGHRIB].orEmpty(), true, prefs.notifyMaghrib),
                PrayerTimeItem(PrayerName.ISYA, map[PrayerName.ISYA].orEmpty(), true, prefs.notifyIsya)
            ),
            isFromApi = fromApi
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
                val todayKey = "%04d-%02d-%02d-%s".format(
                    now.get(Calendar.YEAR),
                    now.get(Calendar.MONTH) + 1,
                    now.get(Calendar.DAY_OF_MONTH),
                    nowHhMm
                )

                // Check if an enabled prayer hits exact HH:mm while app is open
                val matchingNow = schedule.times.find {
                    it.isReminderSupported && it.isReminderEnabled && it.time24 == nowHhMm
                }
                if (matchingNow != null && lastTriggeredMinuteKey != todayKey && now.get(Calendar.SECOND) <= 2) {
                    lastTriggeredMinuteKey = todayKey
                    val voice = PrayerTimeCalculator.adzanVoices.find { it.id == prefs.selectedAdzanId }
                        ?: PrayerTimeCalculator.adzanVoices.first()
                    AdzanAlarmScheduler.triggerImmediateReminder(
                        context = getApplication(),
                        prayerName = matchingNow.prayer.displayName,
                        prayerTime = matchingNow.time24,
                        cityName = schedule.city.name,
                        adzanEnabled = prefs.adzanSoundEnabled,
                        adzanUrl = voice.streamUrl
                    )
                    _snackbarMessage.value = "Waktu sholat ${matchingNow.prayer.displayName} telah tiba!"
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

    fun togglePrayerReminder(prayer: PrayerName, enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.updatePrayerReminder(prayer, enabled)
            _snackbarMessage.value = if (enabled) {
                "Pengingat adzan ${prayer.displayName} diaktifkan"
            } else {
                "Pengingat adzan ${prayer.displayName} dinonaktifkan"
            }
        }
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
            cityName = prefs.prayerCityName,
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
        _autoNextAyah.value = !_autoNextAyah.value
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

    override fun onCleared() {
        super.onCleared()
        audioManager.stop()
    }
}
