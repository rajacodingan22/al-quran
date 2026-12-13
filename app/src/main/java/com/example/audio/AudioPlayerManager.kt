package com.example.audio

import android.content.Context
import com.example.data.model.AudioPlaybackState
import kotlinx.coroutines.flow.StateFlow

class AudioPlayerManager(private val context: Context) {
    val state: StateFlow<AudioPlaybackState> = MurottalPlaybackService.state
    val autoNextAyah: StateFlow<Boolean> = MurottalPlaybackService.autoNextAyah

    fun playSurah(
        surahNumber: Int,
        surahName: String,
        audioUrl: String,
        qariId: String
    ) {
        MurottalPlaybackService.playSurah(
            context = context,
            surahNumber = surahNumber,
            surahName = surahName,
            audioUrl = audioUrl,
            qariId = qariId
        )
    }

    fun playAyah(
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        audioUrl: String,
        qariId: String
    ) {
        MurottalPlaybackService.playAyah(
            context = context,
            surahNumber = surahNumber,
            surahName = surahName,
            ayahNumber = ayahNumber,
            audioUrl = audioUrl,
            qariId = qariId
        )
    }

    fun togglePlayPause() = MurottalPlaybackService.togglePlayPause(context)

    fun nextAyah() = MurottalPlaybackService.nextAyah(context)

    fun previousAyah() = MurottalPlaybackService.previousAyah(context)

    fun seekTo(positionMs: Long) = MurottalPlaybackService.seekTo(context, positionMs)

    fun stop() = MurottalPlaybackService.stop(context)

    fun clearError() = MurottalPlaybackService.clearError()

    fun toggleAutoNextAyah() = MurottalPlaybackService.toggleAutoNextAyah()
}
