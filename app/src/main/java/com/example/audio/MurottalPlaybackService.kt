package com.example.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.MediaPlayer
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.model.AudioPlaybackState
import com.example.data.model.Ayah
import com.example.data.remote.EquranApiService
import com.example.data.repository.QuranRepository
import com.example.data.seed.QuranCatalogData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MurottalPlaybackService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var repository: QuranRepository
    private var mediaPlayer: MediaPlayer? = null
    private var mediaSession: MediaSession? = null
    private var progressJob: Job? = null
    private var lyricsLoadJob: Job? = null
    private var audioFocusRequest: AudioFocusRequest? = null

    @Volatile
    private var isPrepared: Boolean = false

    @Volatile
    private var playWhenPrepared: Boolean = true

    private var pausedByFocusLoss: Boolean = false
    private var hasRetriedFallback: Boolean = false
    private var currentFallbackUrl: String? = null
    private var currentUrl: String = ""
    private var currentQariId: String = "05"

    private var loadedSurahNumber: Int? = null
    private var loadedAyahs: List<Ayah> = emptyList()
    private var ayahTimeline: List<AyahTimeSlice> = emptyList()
    private var lastNotifiedAyah: Int? = -1
    private var lastNotifiedPlaying: Boolean? = null
    private var lastNotifiedLyric: String? = null
    private var artworkBitmap: Bitmap? = null

    private data class AyahTimeSlice(
        val ayah: Ayah,
        val startFraction: Float,
        val endFraction: Float
    )

    private val becomingNoisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                pausePlayback()
            }
        }
    }
    private var isNoisyReceiverRegistered = false

    private val audioFocusListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS -> {
                pausedByFocusLoss = false
                pausePlayback()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                if (_state.value.isPlaying) {
                    pausedByFocusLoss = true
                    pausePlayback()
                }
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                runCatching { mediaPlayer?.setVolume(0.25f, 0.25f) }
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                runCatching { mediaPlayer?.setVolume(1.0f, 1.0f) }
                if (pausedByFocusLoss) {
                    pausedByFocusLoss = false
                    resumePlayback()
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        val db = AppDatabase.getInstance(applicationContext)
        repository = QuranRepository(db.quranDao(), EquranApiService.create())
        artworkBitmap = runCatching {
            BitmapFactory.decodeResource(resources, R.drawable.img_mosque_logo)
        }.getOrNull()
        ensureChannel()
        initMediaSession()
        registerNoisyReceiver()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopPlaybackAndSelf()
                return START_NOT_STICKY
            }
            ACTION_TOGGLE -> {
                promoteForegroundSafe()
                togglePlayPause()
                return START_STICKY
            }
            ACTION_NEXT -> {
                promoteForegroundSafe()
                skipNext()
                return START_STICKY
            }
            ACTION_PREV -> {
                promoteForegroundSafe()
                skipPrevious()
                return START_STICKY
            }
            ACTION_SEEK -> {
                val posMs = intent.getLongExtra(EXTRA_SEEK_POS_MS, 0L)
                seekTo(posMs)
                return START_STICKY
            }
            ACTION_PLAY_SURAH -> {
                val surahNum = intent.getIntExtra(EXTRA_SURAH_NUMBER, 1)
                val surahName = intent.getStringExtra(EXTRA_SURAH_NAME).orEmpty()
                val audioUrl = intent.getStringExtra(EXTRA_AUDIO_URL).orEmpty()
                val qariId = intent.getStringExtra(EXTRA_QARI_ID) ?: "05"
                handlePlaySurah(surahNum, surahName, audioUrl, qariId)
                return START_STICKY
            }
            ACTION_PLAY_AYAH -> {
                val surahNum = intent.getIntExtra(EXTRA_SURAH_NUMBER, 1)
                val surahName = intent.getStringExtra(EXTRA_SURAH_NAME).orEmpty()
                val ayahNum = intent.getIntExtra(EXTRA_AYAH_NUMBER, 1)
                val audioUrl = intent.getStringExtra(EXTRA_AUDIO_URL).orEmpty()
                val qariId = intent.getStringExtra(EXTRA_QARI_ID) ?: "05"
                handlePlayAyah(surahNum, surahName, ayahNum, audioUrl, qariId)
                return START_STICKY
            }
            else -> {
                if (_state.value.currentSurahNumber != null) {
                    promoteForegroundSafe()
                } else {
                    stopSelf()
                }
                return START_NOT_STICKY
            }
        }
    }

    private fun handlePlaySurah(
        surahNumber: Int,
        surahName: String,
        audioUrl: String,
        qariId: String
    ) {
        val resolvedUrl = audioUrl.ifBlank { QuranCatalogData.buildAudioFullUrl(surahNumber, qariId) }
        val fallbackUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/$surahNumber.mp3"
        val qariName = QuranCatalogData.qariOptions.find { it.id == qariId }?.name
            ?: "Misyari Rasyid Al-Afasi"

        val current = _state.value
        if (current.currentSurahNumber == surahNumber &&
            current.currentAyahNumber == null &&
            currentQariId == qariId &&
            mediaPlayer != null &&
            current.errorMessage == null
        ) {
            promoteForegroundSafe()
            togglePlayPause()
            return
        }

        currentQariId = qariId
        hasRetriedFallback = false
        currentFallbackUrl = fallbackUrl
        startPlayback(
            url = resolvedUrl,
            surahNumber = surahNumber,
            surahName = surahName,
            ayahNumber = null,
            qariId = qariId,
            qariName = qariName
        )
    }

    private fun handlePlayAyah(
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        audioUrl: String,
        qariId: String
    ) {
        val resolvedUrl = audioUrl.ifBlank { QuranCatalogData.buildAyahAudioUrl(surahNumber, ayahNumber, qariId) }
        val s = surahNumber.toString().padStart(3, '0')
        val a = ayahNumber.toString().padStart(3, '0')
        val fallbackUrl = "https://everyayah.com/data/Alafasy_128kbps/$s$a.mp3"
        val qariName = QuranCatalogData.qariOptions.find { it.id == qariId }?.name
            ?: "Misyari Rasyid Al-Afasi"

        val current = _state.value
        if (current.currentSurahNumber == surahNumber &&
            current.currentAyahNumber == ayahNumber &&
            currentQariId == qariId &&
            mediaPlayer != null &&
            current.errorMessage == null
        ) {
            promoteForegroundSafe()
            togglePlayPause()
            return
        }

        currentQariId = qariId
        hasRetriedFallback = false
        currentFallbackUrl = fallbackUrl
        startPlayback(
            url = resolvedUrl,
            surahNumber = surahNumber,
            surahName = surahName,
            ayahNumber = ayahNumber,
            qariId = qariId,
            qariName = qariName
        )
    }

    private fun startPlayback(
        url: String,
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int?,
        qariId: String,
        qariName: String
    ) {
        releasePlayer(keepAudioFocus = true)
        isPrepared = false
        playWhenPrepared = true
        pausedByFocusLoss = false
        currentUrl = url

        val catalogSurah = QuranCatalogData.all114Surahs.find { it.number == surahNumber }
        val resolvedSurahName = surahName.ifBlank { catalogSurah?.latinName ?: "Surah $surahNumber" }
        val totalAyahs = catalogSurah?.totalAyahs ?: loadedAyahs.size

        _state.value = AudioPlaybackState(
            isPlaying = false,
            isBuffering = true,
            currentSurahNumber = surahNumber,
            currentSurahName = resolvedSurahName,
            currentAyahNumber = ayahNumber,
            activeAyahNumber = ayahNumber ?: 1,
            totalAyahsInSurah = totalAyahs,
            lyricArabic = "",
            lyricLatin = "",
            lyricTranslation = "",
            qariName = qariName,
            positionMs = 0L,
            durationMs = 0L,
            errorMessage = null
        )

        ensureLyricsLoaded(surahNumber, qariId)
        syncLyricsForCurrentPosition(force = true)
        promoteForegroundSafe()
        updateMediaSessionState()

        val attrs = AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .build()
        requestPlaybackAudioFocus(attrs)

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(attrs)
                setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
                setDataSource(url)
                setOnPreparedListener { player ->
                    if (player !== mediaPlayer) return@setOnPreparedListener
                    isPrepared = true
                    val duration = runCatching { player.duration.toLong().coerceAtLeast(0L) }.getOrDefault(0L)
                    if (playWhenPrepared) {
                        runCatching { player.start() }
                        _state.update {
                            it.copy(
                                isPlaying = true,
                                isBuffering = false,
                                durationMs = duration
                            )
                        }
                        syncLyricsForCurrentPosition(force = true)
                        startProgressTicker()
                    } else {
                        _state.update {
                            it.copy(
                                isPlaying = false,
                                isBuffering = false,
                                durationMs = duration
                            )
                        }
                    }
                    refreshNotificationIfNeeded(force = true)
                    updateMediaSessionState()
                }
                setOnCompletionListener { player ->
                    if (player !== mediaPlayer) return@setOnCompletionListener
                    progressJob?.cancel()
                    val currentState = _state.value
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            positionMs = it.durationMs
                        )
                    }
                    if (_autoNextAyah.value) {
                        if (ayahNumber != null) {
                            val maxAyah = currentState.totalAyahsInSurah.takeIf { it > 0 } ?: loadedAyahs.size
                            if (ayahNumber < maxAyah) {
                                val nextAyahNum = ayahNumber + 1
                                val nextUrl = loadedAyahs.find { it.ayahNumber == nextAyahNum }?.audioUrl.orEmpty()
                                hasRetriedFallback = false
                                handlePlayAyah(
                                    surahNumber = surahNumber,
                                    surahName = resolvedSurahName,
                                    ayahNumber = nextAyahNum,
                                    audioUrl = nextUrl,
                                    qariId = qariId
                                )
                                return@setOnCompletionListener
                            } else if (surahNumber < 114) {
                                val nextSurah = QuranCatalogData.all114Surahs.find { it.number == surahNumber + 1 }
                                if (nextSurah != null) {
                                    hasRetriedFallback = false
                                    handlePlayAyah(
                                        surahNumber = nextSurah.number,
                                        surahName = nextSurah.latinName,
                                        ayahNumber = 1,
                                        audioUrl = QuranCatalogData.buildAyahAudioUrl(nextSurah.number, 1, qariId),
                                        qariId = qariId
                                    )
                                    return@setOnCompletionListener
                                }
                            }
                        } else if (surahNumber < 114) {
                            val nextSurah = QuranCatalogData.all114Surahs.find { it.number == surahNumber + 1 }
                            if (nextSurah != null) {
                                hasRetriedFallback = false
                                handlePlaySurah(
                                    surahNumber = nextSurah.number,
                                    surahName = nextSurah.latinName,
                                    audioUrl = QuranCatalogData.buildAudioFullUrl(nextSurah.number, qariId),
                                    qariId = qariId
                                )
                                return@setOnCompletionListener
                            }
                        }
                    }
                    refreshNotificationIfNeeded(force = true)
                    updateMediaSessionState()
                }
                setOnErrorListener { player, _, _ ->
                    if (player !== mediaPlayer) return@setOnErrorListener true
                    isPrepared = false
                    progressJob?.cancel()

                    val fallback = currentFallbackUrl
                    if (!hasRetriedFallback && !fallback.isNullOrBlank() && fallback != url) {
                        hasRetriedFallback = true
                        startPlayback(
                            url = fallback,
                            surahNumber = surahNumber,
                            surahName = resolvedSurahName,
                            ayahNumber = ayahNumber,
                            qariId = qariId,
                            qariName = qariName
                        )
                    } else {
                        releasePlayer(keepAudioFocus = false)
                        _state.update {
                            it.copy(
                                isPlaying = false,
                                isBuffering = false,
                                errorMessage = "Gagal memutar audio murattal. Pastikan perangkat terhubung ke internet."
                            )
                        }
                        refreshNotificationIfNeeded(force = true)
                        updateMediaSessionState()
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            isPrepared = false
            releasePlayer(keepAudioFocus = false)
            _state.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = "Audio tidak dapat diputar: ${e.localizedMessage ?: "koneksi terputus"}"
                )
            }
            refreshNotificationIfNeeded(force = true)
            updateMediaSessionState()
        }
    }

    private fun ensureLyricsLoaded(surahNumber: Int, qariId: String) {
        if (loadedSurahNumber == surahNumber && loadedAyahs.isNotEmpty()) {
            return
        }
        loadedSurahNumber = surahNumber
        loadedAyahs = emptyList()
        ayahTimeline = emptyList()

        lyricsLoadJob?.cancel()
        lyricsLoadJob = serviceScope.launch {
            // Fast offline seed lookup first so lyrics appear almost instantaneously
            val seedAyahs = QuranCatalogData.getOfflineFallbackAyahs(surahNumber).map {
                Ayah(
                    surahNumber = it.surahNumber,
                    ayahNumber = it.ayahNumber,
                    arabicText = it.arabicText,
                    latinText = it.latinText,
                    translationId = it.translationId,
                    tafsirText = it.tafsirText,
                    audioUrl = it.audioUrl
                )
            }
            if (seedAyahs.isNotEmpty() && loadedSurahNumber == surahNumber) {
                loadedAyahs = seedAyahs
                ayahTimeline = buildAyahTimeline(surahNumber, seedAyahs)
                syncLyricsForCurrentPosition(force = true)
            }

            // Load full surah ayahs from Room cache or EQuran.id API
            val result = repository.loadSurahAyahsAndTafsir(surahNumber, qariId)
            result.onSuccess { ayahs ->
                if (loadedSurahNumber == surahNumber && ayahs.isNotEmpty()) {
                    loadedAyahs = ayahs
                    ayahTimeline = buildAyahTimeline(surahNumber, ayahs)
                    _state.update {
                        it.copy(
                            totalAyahsInSurah = it.totalAyahsInSurah.coerceAtLeast(ayahs.size)
                        )
                    }
                    syncLyricsForCurrentPosition(force = true)
                    refreshNotificationIfNeeded(force = true)
                    updateMediaSessionState()
                }
            }
        }
    }

    private fun buildAyahTimeline(surahNumber: Int, ayahs: List<Ayah>): List<AyahTimeSlice> {
        if (ayahs.isEmpty()) return emptyList()
        val hasBismillahIntro = surahNumber != 1 && surahNumber != 9
        val bismillahWeight = if (hasBismillahIntro) 36f else 0f
        val weights = ayahs.map { ayah ->
            (ayah.arabicText.length.coerceAtLeast(16) + 12).toFloat()
        }
        val totalWeight = (bismillahWeight + weights.sum()).coerceAtLeast(1f)
        var acc = bismillahWeight
        return ayahs.mapIndexed { index, ayah ->
            val start = (acc / totalWeight).coerceIn(0f, 1f)
            acc += weights[index]
            val end = (acc / totalWeight).coerceIn(start, 1f)
            AyahTimeSlice(ayah = ayah, startFraction = start, endFraction = end)
        }
    }

    private fun syncLyricsForCurrentPosition(force: Boolean = false) {
        val current = _state.value
        val surahNum = current.currentSurahNumber ?: return
        if (loadedSurahNumber != surahNum || loadedAyahs.isEmpty()) return

        val explicitAyah = current.currentAyahNumber
        if (explicitAyah != null) {
            val ayah = loadedAyahs.find { it.ayahNumber == explicitAyah } ?: return
            if (force ||
                current.activeAyahNumber != explicitAyah ||
                current.lyricArabic != ayah.arabicText
            ) {
                _state.update {
                    it.copy(
                        activeAyahNumber = explicitAyah,
                        lyricArabic = ayah.arabicText,
                        lyricLatin = ayah.latinText,
                        lyricTranslation = ayah.translationId
                    )
                }
                updateMediaSessionState()
            }
            return
        }

        // Full surah mode: map playback progress fraction to estimated ayah lyrics
        val duration = current.durationMs
        val pos = current.positionMs
        val fraction = if (duration > 0L) (pos.toFloat() / duration.toFloat()).coerceIn(0f, 0.9999f) else 0f

        val firstStart = ayahTimeline.firstOrNull()?.startFraction ?: 0f
        if (surahNum != 1 && surahNum != 9 && fraction < firstStart * 0.85f && ayahTimeline.size > 1) {
            val bismillahAr = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ"
            val bismillahId = "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang."
            if (force || current.lyricArabic != bismillahAr) {
                _state.update {
                    it.copy(
                        activeAyahNumber = 1,
                        lyricArabic = bismillahAr,
                        lyricLatin = "Bismillāhir-raḥmānir-raḥīm",
                        lyricTranslation = bismillahId
                    )
                }
                updateMediaSessionState()
            }
            return
        }

        val matchedSlice = ayahTimeline.firstOrNull { fraction < it.endFraction } ?: ayahTimeline.lastOrNull()
        val matchedAyah = matchedSlice?.ayah ?: return
        if (force ||
            current.activeAyahNumber != matchedAyah.ayahNumber ||
            current.lyricArabic != matchedAyah.arabicText
        ) {
            _state.update {
                it.copy(
                    activeAyahNumber = matchedAyah.ayahNumber,
                    lyricArabic = matchedAyah.arabicText,
                    lyricLatin = matchedAyah.latinText,
                    lyricTranslation = matchedAyah.translationId
                )
            }
            refreshNotificationIfNeeded(force = false)
            updateMediaSessionState()
        }
    }

    private fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        if (!isPrepared) {
            playWhenPrepared = !playWhenPrepared
            _state.update { it.copy(isBuffering = playWhenPrepared) }
            refreshNotificationIfNeeded(force = true)
            updateMediaSessionState()
            return
        }
        if (runCatching { mp.isPlaying }.getOrDefault(false)) {
            pausePlayback()
        } else {
            resumePlayback()
        }
    }

    private fun pausePlayback() {
        val mp = mediaPlayer ?: return
        if (!isPrepared) return
        runCatching {
            if (mp.isPlaying) {
                mp.pause()
            }
        }
        progressJob?.cancel()
        _state.update { it.copy(isPlaying = false) }
        refreshNotificationIfNeeded(force = true)
        updateMediaSessionState()
    }

    private fun resumePlayback() {
        val mp = mediaPlayer ?: return
        if (!isPrepared) return
        val attrs = AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .build()
        requestPlaybackAudioFocus(attrs)
        runCatching {
            mp.setVolume(1.0f, 1.0f)
            mp.start()
        }
        _state.update { it.copy(isPlaying = true) }
        startProgressTicker()
        refreshNotificationIfNeeded(force = true)
        updateMediaSessionState()
    }

    private fun seekTo(positionMs: Long) {
        val mp = mediaPlayer ?: return
        if (!isPrepared) return
        val safePos = positionMs.coerceIn(0L, _state.value.durationMs.coerceAtLeast(positionMs))
        runCatching {
            mp.seekTo(safePos.toInt())
            _state.update { it.copy(positionMs = safePos) }
            syncLyricsForCurrentPosition(force = true)
            updateMediaSessionState()
        }
    }

    private fun skipNext() {
        val current = _state.value
        val surahNum = current.currentSurahNumber ?: return
        val surahName = current.currentSurahName
        val ayahNum = current.currentAyahNumber

        if (ayahNum != null) {
            val maxAyah = current.totalAyahsInSurah.takeIf { it > 0 } ?: loadedAyahs.size
            if (ayahNum < maxAyah) {
                val target = ayahNum + 1
                val url = loadedAyahs.find { it.ayahNumber == target }?.audioUrl.orEmpty()
                hasRetriedFallback = false
                handlePlayAyah(surahNum, surahName, target, url, currentQariId)
            } else if (surahNum < 114) {
                val nextSurah = QuranCatalogData.all114Surahs.find { it.number == surahNum + 1 } ?: return
                hasRetriedFallback = false
                handlePlayAyah(
                    surahNumber = nextSurah.number,
                    surahName = nextSurah.latinName,
                    ayahNumber = 1,
                    audioUrl = QuranCatalogData.buildAyahAudioUrl(nextSurah.number, 1, currentQariId),
                    qariId = currentQariId
                )
            }
        } else {
            // In full-surah mode, jump smoothly to the next ayah's estimated position
            val active = current.activeAyahNumber ?: 1
            val targetSlice = ayahTimeline.find { it.ayah.ayahNumber == active + 1 }
            if (targetSlice != null && current.durationMs > 0L) {
                val targetPos = (targetSlice.startFraction * current.durationMs).toLong()
                seekTo(targetPos)
            } else if (surahNum < 114) {
                val nextSurah = QuranCatalogData.all114Surahs.find { it.number == surahNum + 1 } ?: return
                hasRetriedFallback = false
                handlePlaySurah(
                    surahNumber = nextSurah.number,
                    surahName = nextSurah.latinName,
                    audioUrl = QuranCatalogData.buildAudioFullUrl(nextSurah.number, currentQariId),
                    qariId = currentQariId
                )
            }
        }
    }

    private fun skipPrevious() {
        val current = _state.value
        val surahNum = current.currentSurahNumber ?: return
        val surahName = current.currentSurahName
        val ayahNum = current.currentAyahNumber

        if (ayahNum != null) {
            if (current.positionMs > 3000L) {
                seekTo(0L)
            } else if (ayahNum > 1) {
                val target = ayahNum - 1
                val url = loadedAyahs.find { it.ayahNumber == target }?.audioUrl.orEmpty()
                hasRetriedFallback = false
                handlePlayAyah(surahNum, surahName, target, url, currentQariId)
            } else if (surahNum > 1) {
                val prevSurah = QuranCatalogData.all114Surahs.find { it.number == surahNum - 1 } ?: return
                val lastAyah = prevSurah.totalAyahs.coerceAtLeast(1)
                hasRetriedFallback = false
                handlePlayAyah(
                    surahNumber = prevSurah.number,
                    surahName = prevSurah.latinName,
                    ayahNumber = lastAyah,
                    audioUrl = QuranCatalogData.buildAyahAudioUrl(prevSurah.number, lastAyah, currentQariId),
                    qariId = currentQariId
                )
            } else {
                seekTo(0L)
            }
        } else {
            val active = current.activeAyahNumber ?: 1
            if (active > 1 && current.durationMs > 0L) {
                val targetSlice = ayahTimeline.find { it.ayah.ayahNumber == active - 1 }
                if (targetSlice != null) {
                    val targetPos = (targetSlice.startFraction * current.durationMs).toLong()
                    seekTo(targetPos)
                    return
                }
            } else if (surahNum > 1 && current.positionMs <= 3000L) {
                val prevSurah = QuranCatalogData.all114Surahs.find { it.number == surahNum - 1 } ?: return
                hasRetriedFallback = false
                handlePlaySurah(
                    surahNumber = prevSurah.number,
                    surahName = prevSurah.latinName,
                    audioUrl = QuranCatalogData.buildAudioFullUrl(prevSurah.number, currentQariId),
                    qariId = currentQariId
                )
                return
            }
            seekTo(0L)
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = serviceScope.launch {
            while (true) {
                val mp = mediaPlayer
                if (mp != null && isPrepared) {
                    val playing = runCatching { mp.isPlaying }.getOrDefault(false)
                    if (playing) {
                        val pos = runCatching { mp.currentPosition.toLong().coerceAtLeast(0L) }.getOrDefault(0L)
                        val dur = runCatching { mp.duration.toLong().coerceAtLeast(0L) }.getOrDefault(0L)
                        _state.update {
                            it.copy(
                                positionMs = pos,
                                durationMs = dur.coerceAtLeast(it.durationMs)
                            )
                        }
                        syncLyricsForCurrentPosition(force = false)
                    }
                }
                delay(350L)
            }
        }
    }

    private fun stopPlaybackAndSelf() {
        releasePlayer(keepAudioFocus = false)
        _state.value = AudioPlaybackState()
        lastNotifiedAyah = -1
        lastNotifiedPlaying = null
        lastNotifiedLyric = null
        mediaSession?.isActive = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun releasePlayer(keepAudioFocus: Boolean) {
        progressJob?.cancel()
        isPrepared = false
        playWhenPrepared = false
        if (!keepAudioFocus) {
            abandonPlaybackAudioFocus()
        }
        val mp = mediaPlayer
        mediaPlayer = null
        if (mp != null) {
            runCatching { mp.setOnPreparedListener(null) }
            runCatching { mp.setOnCompletionListener(null) }
            runCatching { mp.setOnErrorListener(null) }
            runCatching { mp.reset() }
            runCatching { mp.release() }
        }
    }

    private fun requestPlaybackAudioFocus(attrs: AudioAttributes) {
        val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = audioFocusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(attrs)
                    .setAcceptsDelayedFocusGain(true)
                    .setOnAudioFocusChangeListener(audioFocusListener)
                    .build().also { audioFocusRequest = it }
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(
                    audioFocusListener,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN
                )
            }
        }
    }

    private fun abandonPlaybackAudioFocus() {
        val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
                audioFocusRequest = null
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(audioFocusListener)
            }
        }
    }

    private fun initMediaSession() {
        mediaSession = MediaSession(this, "AlQuranMurottalSession").apply {
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() {
                    resumePlayback()
                }

                override fun onPause() {
                    pausePlayback()
                }

                override fun onSkipToNext() {
                    skipNext()
                }

                override fun onSkipToPrevious() {
                    skipPrevious()
                }

                override fun onSeekTo(pos: Long) {
                    seekTo(pos)
                }

                override fun onStop() {
                    stopPlaybackAndSelf()
                }
            })
            isActive = true
        }
    }

    private fun updateMediaSessionState() {
        val session = mediaSession ?: return
        val s = _state.value
        if (s.currentSurahNumber == null) {
            session.isActive = false
            return
        }
        session.isActive = true

        val title = buildString {
            append("QS. ")
            append(s.currentSurahName)
            val ayah = s.activeAyahNumber ?: s.currentAyahNumber
            if (ayah != null) append(" • Ayat $ayah")
        }
        val subtitle = s.lyricArabic.ifBlank { s.qariName }

        val metadataBuilder = MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, title)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, subtitle)
            .putString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE, title)
            .putString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE, subtitle)
            .putString(MediaMetadata.METADATA_KEY_DISPLAY_DESCRIPTION, s.qariName)
            .putString(MediaMetadata.METADATA_KEY_ALBUM, s.qariName)
            .putLong(MediaMetadata.METADATA_KEY_DURATION, s.durationMs.coerceAtLeast(0L))
        artworkBitmap?.let { bmp ->
            metadataBuilder.putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, bmp)
            metadataBuilder.putBitmap(MediaMetadata.METADATA_KEY_ART, bmp)
        }
        session.setMetadata(metadataBuilder.build())

        val pbState = when {
            s.isBuffering -> PlaybackState.STATE_BUFFERING
            s.isPlaying -> PlaybackState.STATE_PLAYING
            else -> PlaybackState.STATE_PAUSED
        }
        val actions = PlaybackState.ACTION_PLAY_PAUSE or
            PlaybackState.ACTION_PLAY or
            PlaybackState.ACTION_PAUSE or
            PlaybackState.ACTION_SKIP_TO_NEXT or
            PlaybackState.ACTION_SKIP_TO_PREVIOUS or
            PlaybackState.ACTION_SEEK_TO or
            PlaybackState.ACTION_STOP

        val playbackState = PlaybackState.Builder()
            .setActions(actions)
            .setState(pbState, s.positionMs.coerceAtLeast(0L), if (s.isPlaying) 1.0f else 0.0f)
            .build()
        session.setPlaybackState(playbackState)
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(CHANNEL_ID) != null) return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pemutar Murottal Al-Qur'an",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Kontrol murottal & lirik ayat berjalan di latar belakang"
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun promoteForegroundSafe() {
        val notification = buildMediaNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        val s = _state.value
        lastNotifiedAyah = s.activeAyahNumber ?: s.currentAyahNumber
        lastNotifiedPlaying = s.isPlaying
        lastNotifiedLyric = s.lyricArabic
    }

    private fun refreshNotificationIfNeeded(force: Boolean) {
        val s = _state.value
        if (s.currentSurahNumber == null) return
        val ayah = s.activeAyahNumber ?: s.currentAyahNumber
        if (!force &&
            ayah == lastNotifiedAyah &&
            s.isPlaying == lastNotifiedPlaying &&
            s.lyricArabic == lastNotifiedLyric
        ) {
            return
        }
        lastNotifiedAyah = ayah
        lastNotifiedPlaying = s.isPlaying
        lastNotifiedLyric = s.lyricArabic
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        runCatching { nm.notify(NOTIFICATION_ID, buildMediaNotification()) }
    }

    private fun buildMediaNotification(): Notification {
        val s = _state.value
        val activeAyah = s.activeAyahNumber ?: s.currentAyahNumber ?: 1
        val title = buildString {
            append("QS. ")
            append(s.currentSurahName.ifBlank { "Al-Qur'an" })
            append(" • Ayat ")
            append(activeAyah)
        }
        val lyricText = when {
            s.isBuffering -> "Memuat lantunan ayat..."
            s.lyricArabic.isNotBlank() -> s.lyricArabic
            else -> s.qariName
        }

        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_route", "reader")
            putExtra("open_surah_number", s.currentSurahNumber ?: 1)
            putExtra("open_ayah_number", activeAyah)
        }
        val openPending = PendingIntent.getActivity(
            this,
            201,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prevPending = serviceActionPendingIntent(ACTION_PREV, 202)
        val togglePending = serviceActionPendingIntent(ACTION_TOGGLE, 203)
        val nextPending = serviceActionPendingIntent(ACTION_NEXT, 204)
        val stopPending = serviceActionPendingIntent(ACTION_STOP, 205)

        val toggleIcon = if (s.isPlaying) {
            android.R.drawable.ic_media_pause
        } else {
            android.R.drawable.ic_media_play
        }
        val toggleLabel = if (s.isPlaying) "Jeda" else "Putar"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val prevAction = Notification.Action.Builder(
                android.R.drawable.ic_media_previous,
                "Sebelumnya",
                prevPending
            ).build()
            val toggleAction = Notification.Action.Builder(
                toggleIcon,
                toggleLabel,
                togglePending
            ).build()
            val nextAction = Notification.Action.Builder(
                android.R.drawable.ic_media_next,
                "Berikutnya",
                nextPending
            ).build()
            val stopAction = Notification.Action.Builder(
                android.R.drawable.ic_menu_close_clear_cancel,
                "Tutup",
                stopPending
            ).build()

            val style = Notification.MediaStyle()
                .setShowActionsInCompactView(0, 1, 2)
            mediaSession?.sessionToken?.let { style.setMediaSession(it) }

            return Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.img_mosque_logo)
                .setLargeIcon(artworkBitmap)
                .setContentTitle(title)
                .setContentText(lyricText)
                .setSubText(s.qariName)
                .setCategory(Notification.CATEGORY_TRANSPORT)
                .setShowWhen(false)
                .setOnlyAlertOnce(true)
                .setContentIntent(openPending)
                .setOngoing(s.isPlaying || s.isBuffering)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .addAction(prevAction)
                .addAction(toggleAction)
                .addAction(nextAction)
                .addAction(stopAction)
                .setStyle(style)
                .build()
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.img_mosque_logo)
            .setLargeIcon(artworkBitmap)
            .setContentTitle(title)
            .setContentText(lyricText)
            .setSubText(s.qariName)
            .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
            .setShowWhen(false)
            .setOnlyAlertOnce(true)
            .setContentIntent(openPending)
            .setOngoing(s.isPlaying || s.isBuffering)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(android.R.drawable.ic_media_previous, "Sebelumnya", prevPending)
            .addAction(toggleIcon, toggleLabel, togglePending)
            .addAction(android.R.drawable.ic_media_next, "Berikutnya", nextPending)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Tutup", stopPending)
            .build()
    }

    private fun serviceActionPendingIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, MurottalPlaybackService::class.java).apply {
            this.action = action
        }
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun registerNoisyReceiver() {
        if (isNoisyReceiverRegistered) return
        val filter = IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(becomingNoisyReceiver, filter, RECEIVER_NOT_EXPORTED)
            } else {
                registerReceiver(becomingNoisyReceiver, filter)
            }
            isNoisyReceiverRegistered = true
        }
    }

    override fun onDestroy() {
        if (isNoisyReceiverRegistered) {
            runCatching { unregisterReceiver(becomingNoisyReceiver) }
            isNoisyReceiverRegistered = false
        }
        releasePlayer(keepAudioFocus = false)
        mediaSession?.release()
        mediaSession = null
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "murottal_media_channel"
        const val NOTIFICATION_ID = 9002

        const val ACTION_PLAY_SURAH = "com.example.audio.ACTION_PLAY_SURAH"
        const val ACTION_PLAY_AYAH = "com.example.audio.ACTION_PLAY_AYAH"
        const val ACTION_TOGGLE = "com.example.audio.ACTION_TOGGLE"
        const val ACTION_NEXT = "com.example.audio.ACTION_NEXT"
        const val ACTION_PREV = "com.example.audio.ACTION_PREV"
        const val ACTION_SEEK = "com.example.audio.ACTION_SEEK"
        const val ACTION_STOP = "com.example.audio.ACTION_STOP"

        const val EXTRA_SURAH_NUMBER = "extra_surah_number"
        const val EXTRA_SURAH_NAME = "extra_surah_name"
        const val EXTRA_AYAH_NUMBER = "extra_ayah_number"
        const val EXTRA_AUDIO_URL = "extra_audio_url"
        const val EXTRA_QARI_ID = "extra_qari_id"
        const val EXTRA_SEEK_POS_MS = "extra_seek_pos_ms"

        private val _state = MutableStateFlow(AudioPlaybackState())
        val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

        private val _autoNextAyah = MutableStateFlow(true)
        val autoNextAyah: StateFlow<Boolean> = _autoNextAyah.asStateFlow()

        fun toggleAutoNextAyah() {
            _autoNextAyah.value = !_autoNextAyah.value
        }

        fun clearError() {
            _state.update { it.copy(errorMessage = null) }
        }

        fun playSurah(
            context: Context,
            surahNumber: Int,
            surahName: String,
            audioUrl: String,
            qariId: String
        ) {
            val intent = Intent(context, MurottalPlaybackService::class.java).apply {
                action = ACTION_PLAY_SURAH
                putExtra(EXTRA_SURAH_NUMBER, surahNumber)
                putExtra(EXTRA_SURAH_NAME, surahName)
                putExtra(EXTRA_AUDIO_URL, audioUrl)
                putExtra(EXTRA_QARI_ID, qariId)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun playAyah(
            context: Context,
            surahNumber: Int,
            surahName: String,
            ayahNumber: Int,
            audioUrl: String,
            qariId: String
        ) {
            val intent = Intent(context, MurottalPlaybackService::class.java).apply {
                action = ACTION_PLAY_AYAH
                putExtra(EXTRA_SURAH_NUMBER, surahNumber)
                putExtra(EXTRA_SURAH_NAME, surahName)
                putExtra(EXTRA_AYAH_NUMBER, ayahNumber)
                putExtra(EXTRA_AUDIO_URL, audioUrl)
                putExtra(EXTRA_QARI_ID, qariId)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun togglePlayPause(context: Context) {
            if (_state.value.currentSurahNumber == null) return
            val intent = Intent(context, MurottalPlaybackService::class.java).apply {
                action = ACTION_TOGGLE
            }
            runCatching { ContextCompat.startForegroundService(context, intent) }
        }

        fun nextAyah(context: Context) {
            if (_state.value.currentSurahNumber == null) return
            val intent = Intent(context, MurottalPlaybackService::class.java).apply {
                action = ACTION_NEXT
            }
            runCatching { ContextCompat.startForegroundService(context, intent) }
        }

        fun previousAyah(context: Context) {
            if (_state.value.currentSurahNumber == null) return
            val intent = Intent(context, MurottalPlaybackService::class.java).apply {
                action = ACTION_PREV
            }
            runCatching { ContextCompat.startForegroundService(context, intent) }
        }

        fun seekTo(context: Context, positionMs: Long) {
            if (_state.value.currentSurahNumber == null) return
            val intent = Intent(context, MurottalPlaybackService::class.java).apply {
                action = ACTION_SEEK
                putExtra(EXTRA_SEEK_POS_MS, positionMs)
            }
            runCatching { context.startService(intent) }
        }

        fun stop(context: Context) {
            val intent = Intent(context, MurottalPlaybackService::class.java).apply {
                action = ACTION_STOP
            }
            runCatching { context.startService(intent) }
        }
    }
}
