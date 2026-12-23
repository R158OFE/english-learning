package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.exp
import kotlin.math.sin

private const val PREFS_NAME = "english_studio_feedback"
private const val KEY_SOUND = "tap_sound_enabled"
private const val KEY_HAPTIC = "tap_haptic_enabled"
private const val SAMPLE_RATE = 22050
private const val MIN_GAP_MS = 45L

class TapFeedbackController(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private val _soundEnabled = MutableStateFlow(prefs.getBoolean(KEY_SOUND, true))
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    private val _hapticEnabled = MutableStateFlow(prefs.getBoolean(KEY_HAPTIC, true))
    val hapticEnabled: StateFlow<Boolean> = _hapticEnabled.asStateFlow()

    private val vibrator: Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (_: Exception) {
        null
    }

    private var clickTrack: AudioTrack? = null
    private var softPopTrack: AudioTrack? = null
    private var lastTriggerMs = 0L

    init {
        clickTrack = buildStaticToneTrack(generateKeyTickPcm(freqStart = 760.0, freqEnd = 240.0, durationMs = 20, gain = 0.22))
        softPopTrack = buildStaticToneTrack(generateKeyTickPcm(freqStart = 540.0, freqEnd = 820.0, durationMs = 34, gain = 0.20))
    }

    fun setSoundEnabled(enabled: Boolean) {
        _soundEnabled.value = enabled
        prefs.edit().putBoolean(KEY_SOUND, enabled).apply()
    }

    fun setHapticEnabled(enabled: Boolean) {
        _hapticEnabled.value = enabled
        prefs.edit().putBoolean(KEY_HAPTIC, enabled).apply()
    }

    fun click() {
        val now = SystemClock.uptimeMillis()
        if (now - lastTriggerMs < MIN_GAP_MS) return
        lastTriggerMs = now

        if (_hapticEnabled.value) {
            vibrateGentleTick(stronger = false)
        }
        if (_soundEnabled.value) {
            playStatic(clickTrack)
        }
    }

    fun successTick() {
        val now = SystemClock.uptimeMillis()
        if (now - lastTriggerMs < MIN_GAP_MS) return
        lastTriggerMs = now

        if (_hapticEnabled.value) {
            vibrateGentleTick(stronger = true)
        }
        if (_soundEnabled.value) {
            playStatic(softPopTrack)
        }
    }

    private fun vibrateGentleTick(stronger: Boolean) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        try {
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                    val effectId = if (stronger) VibrationEffect.EFFECT_CLICK else VibrationEffect.EFFECT_TICK
                    v.vibrate(VibrationEffect.createPredefined(effectId))
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> {
                    val ms = if (stronger) 16L else 10L
                    val amp = if (stronger) 75 else 42
                    v.vibrate(VibrationEffect.createOneShot(ms, amp))
                }
                else -> {
                    @Suppress("DEPRECATION")
                    v.vibrate(if (stronger) 14L else 8L)
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun playStatic(track: AudioTrack?) {
        val t = track ?: return
        if (audioManager?.ringerMode == AudioManager.RINGER_MODE_SILENT) return
        try {
            if (t.playState == AudioTrack.PLAYSTATE_PLAYING) {
                t.stop()
            }
            t.reloadStaticData()
            t.play()
        } catch (_: Exception) {
        }
    }

    private fun buildStaticToneTrack(pcm: ShortArray): AudioTrack? {
        return try {
            val byteSize = pcm.size * 2
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(byteSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
                .apply {
                    write(pcm, 0, pcm.size)
                }
        } catch (_: Exception) {
            null
        }
    }

    private fun generateKeyTickPcm(
        freqStart: Double,
        freqEnd: Double,
        durationMs: Int,
        gain: Double
    ): ShortArray {
        val count = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val progress = i.toDouble() / count
            val freq = freqStart + (freqEnd - freqStart) * progress
            phase += 2.0 * Math.PI * freq / SAMPLE_RATE
            // Smooth rapid attack + exponential decay gives a crisp, soft mechanical key-tap feel
            val attack = (i / (SAMPLE_RATE * 0.0018)).coerceAtMost(1.0)
            val decay = exp(-6.5 * progress)
            val sample = (sin(phase) * attack * decay * gain * Short.MAX_VALUE)
            out[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    fun release() {
        try {
            clickTrack?.release()
            softPopTrack?.release()
        } catch (_: Exception) {
        }
        clickTrack = null
        softPopTrack = null
    }
}

val LocalTapFeedback = staticCompositionLocalOf<TapFeedbackController?> { null }
