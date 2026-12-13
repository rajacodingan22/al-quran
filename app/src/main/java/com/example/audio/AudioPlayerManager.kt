package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.model.AudioPlaybackState
import com.example.data.seed.QuranCatalogData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AudioPlayerManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    @Volatile
    private var isPrepared: Boolean = false

    @Volatile
    private var playWhenPrepared: Boolean = true

    private var hasRetriedFallback: Boolean = false
    private var currentFallbackUrl: String? = null
    private var onAyahCompleted: ((Int, Int) -> Unit)? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun setOnAyahCompletedListener(listener: (surahNumber: Int, ayahNumber: Int) -> Unit) {
        onAyahCompleted = listener
    }

    fun playSurah(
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
            mediaPlayer != null &&
            current.errorMessage == null
        ) {
            togglePlayPause()
            return
        }

        hasRetriedFallback = false
        currentFallbackUrl = fallbackUrl
        startPlayback(
            url = resolvedUrl,
            surahNumber = surahNumber,
            surahName = surahName,
            ayahNumber = null,
            qariName = qariName
        )
    }

    fun playAyah(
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
            mediaPlayer != null &&
            current.errorMessage == null
        ) {
            togglePlayPause()
            return
        }

        hasRetriedFallback = false
        currentFallbackUrl = fallbackUrl
        startPlayback(
            url = resolvedUrl,
            surahNumber = surahNumber,
            surahName = surahName,
            ayahNumber = ayahNumber,
            qariName = qariName
        )
    }

    private fun startPlayback(
        url: String,
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int?,
        qariName: String
    ) {
        releasePlayer()
        isPrepared = false
        playWhenPrepared = true

        _state.value = AudioPlaybackState(
            isPlaying = false,
            isBuffering = true,
            currentSurahNumber = surahNumber,
            currentSurahName = surahName,
            currentAyahNumber = ayahNumber,
            qariName = qariName,
            positionMs = 0L,
            durationMs = 0L,
            errorMessage = null
        )

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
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
                }
                setOnCompletionListener { player ->
                    if (player !== mediaPlayer) return@setOnCompletionListener
                    progressJob?.cancel()
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            positionMs = it.durationMs
                        )
                    }
                    if (ayahNumber != null) {
                        onAyahCompleted?.invoke(surahNumber, ayahNumber)
                    }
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
                            surahName = surahName,
                            ayahNumber = ayahNumber,
                            qariName = qariName
                        )
                    } else {
                        releasePlayer()
                        _state.update {
                            it.copy(
                                isPlaying = false,
                                isBuffering = false,
                                errorMessage = "Gagal memutar audio murattal. Pastikan perangkat terhubung ke internet."
                            )
                        }
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            isPrepared = false
            releasePlayer()
            _state.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = "Audio tidak dapat diputar: ${e.localizedMessage ?: "koneksi terputus"}"
                )
            }
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        if (!isPrepared) {
            // Still in state 4 (PREPARING): toggle pending start flag without calling start()/pause()
            playWhenPrepared = !playWhenPrepared
            _state.update { it.copy(isBuffering = playWhenPrepared) }
            return
        }
        try {
            if (mp.isPlaying) {
                mp.pause()
                progressJob?.cancel()
                _state.update { it.copy(isPlaying = false) }
            } else {
                mp.start()
                _state.update { it.copy(isPlaying = true) }
                startProgressTicker()
            }
        } catch (_: Exception) {
        }
    }

    fun seekTo(positionMs: Long) {
        val mp = mediaPlayer ?: return
        if (!isPrepared) return
        try {
            mp.seekTo(positionMs.toInt())
            _state.update { it.copy(positionMs = positionMs) }
        } catch (_: Exception) {
        }
    }

    fun stop() {
        releasePlayer()
        _state.value = AudioPlaybackState()
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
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
                    }
                }
                delay(350)
            }
        }
    }

    private fun releasePlayer() {
        progressJob?.cancel()
        isPrepared = false
        playWhenPrepared = false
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
}
