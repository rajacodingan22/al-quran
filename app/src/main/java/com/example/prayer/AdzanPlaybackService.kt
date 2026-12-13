package com.example.prayer

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.audiofx.LoudnessEnhancer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AdzanPlaybackService : Service() {
    private var mediaPlayer: MediaPlayer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var triedFallback = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopAdzanAndSelf()
            return START_NOT_STICKY
        }

        val prayerName = intent?.getStringExtra(EXTRA_PRAYER_NAME) ?: "Sholat"
        val prayerTime = intent?.getStringExtra(EXTRA_PRAYER_TIME) ?: ""
        val cityName = intent?.getStringExtra(EXTRA_CITY_NAME) ?: "Jakarta"
        val streamUrl = intent?.getStringExtra(EXTRA_STREAM_URL).orEmpty()

        val notification = AdzanNotificationHelper.buildPrayerNotification(
            context = this,
            prayerName = prayerName,
            prayerTime = prayerTime,
            cityName = cityName,
            isPlayingAdzan = true
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                AdzanNotificationHelper.SERVICE_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(AdzanNotificationHelper.SERVICE_NOTIFICATION_ID, notification)
        }

        _activePrayerName.value = prayerName
        triedFallback = false
        startAdzanAudio(streamUrl)

        return START_NOT_STICKY
    }

    private fun startAdzanAudio(streamUrl: String) {
        releasePlayer()
        if (streamUrl.isBlank()) {
            playOfflineChime()
            return
        }

        val attrs = AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .build()

        requestPlaybackAudioFocus(attrs)

        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(attrs)
                setDataSource(streamUrl)
                setOnPreparedListener { player ->
                    runCatching {
                        player.setVolume(1.0f, 1.0f)
                        attachLoudnessBoost(player)
                        player.start()
                    }
                }
                setOnCompletionListener {
                    stopAdzanAndSelf()
                }
                setOnErrorListener { _, _, _ ->
                    if (!triedFallback) {
                        triedFallback = true
                        playOfflineChime()
                    } else {
                        stopAdzanAndSelf()
                    }
                    true
                }
                prepareAsync()
            }
        } catch (_: Exception) {
            playOfflineChime()
        }
    }

    private fun playOfflineChime() {
        releasePlayer()
        val attrs = AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .build()

        requestPlaybackAudioFocus(attrs)

        try {
            val uri = Uri.parse("android.resource://$packageName/${R.raw.adzan_reminder}")
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(attrs)
                setDataSource(applicationContext, uri)
                setOnPreparedListener { player ->
                    runCatching {
                        player.setVolume(1.0f, 1.0f)
                        attachLoudnessBoost(player)
                        player.start()
                    }
                }
                setOnCompletionListener {
                    stopAdzanAndSelf()
                }
                setOnErrorListener { _, _, _ ->
                    stopAdzanAndSelf()
                    true
                }
                prepareAsync()
            }
        } catch (_: Exception) {
            stopAdzanAndSelf()
        }
    }

    private fun attachLoudnessBoost(player: MediaPlayer) {
        runCatching {
            loudnessEnhancer?.release()
            loudnessEnhancer = LoudnessEnhancer(player.audioSessionId).apply {
                setTargetGain(1200) // +12 dB boost so adzan sounds clear and audible
                enabled = true
            }
        }
    }

    private fun requestPlaybackAudioFocus(attrs: AudioAttributes) {
        val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                    .setAudioAttributes(attrs)
                    .setWillPauseWhenDucked(false)
                    .build()
                audioFocusRequest = req
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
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
                am.abandonAudioFocus(null)
            }
        }
    }

    private fun stopAdzanAndSelf() {
        releasePlayer()
        _activePrayerName.value = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun releasePlayer() {
        runCatching {
            loudnessEnhancer?.enabled = false
            loudnessEnhancer?.release()
        }
        loudnessEnhancer = null
        abandonPlaybackAudioFocus()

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

    override fun onDestroy() {
        releasePlayer()
        _activePrayerName.value = null
        super.onDestroy()
    }

    companion object {
        const val ACTION_PLAY = "com.example.action.PLAY_ADZAN"
        const val ACTION_STOP = "com.example.action.STOP_ADZAN"
        const val EXTRA_PRAYER_NAME = "extra_prayer_name"
        const val EXTRA_PRAYER_TIME = "extra_prayer_time"
        const val EXTRA_CITY_NAME = "extra_city_name"
        const val EXTRA_STREAM_URL = "extra_stream_url"

        private val _activePrayerName = MutableStateFlow<String?>(null)
        val activePrayerName: StateFlow<String?> = _activePrayerName.asStateFlow()

        fun startAdzan(
            context: Context,
            prayerName: String,
            prayerTime: String,
            cityName: String,
            streamUrl: String
        ) {
            val intent = Intent(context, AdzanPlaybackService::class.java).apply {
                action = ACTION_PLAY
                putExtra(EXTRA_PRAYER_NAME, prayerName)
                putExtra(EXTRA_PRAYER_TIME, prayerTime)
                putExtra(EXTRA_CITY_NAME, cityName)
                putExtra(EXTRA_STREAM_URL, streamUrl)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stopAdzan(context: Context) {
            val intent = Intent(context, AdzanPlaybackService::class.java).apply {
                action = ACTION_STOP
            }
            runCatching { context.startService(intent) }
        }
    }
}
