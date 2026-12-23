package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import com.example.game.RpgConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Offline procedural instrumental Lo-fi hip-hop music generator using AudioTrack.
 * Generates warm Rhodes-style maj7 chords, soft mellow bass, subtle vinyl dust,
 * and a relaxed 74 BPM boom-bap groove with zero external asset downloads.
 */
class LofiMusicPlayer(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("english_studio_audio", Context.MODE_PRIVATE)

    private val _enabled = MutableStateFlow(prefs.getBoolean(KEY_BGM_ENABLED, true))
    val enabled: StateFlow<Boolean> = _enabled.asStateFlow()

    private val _volume = MutableStateFlow(
        prefs.getFloat(KEY_BGM_VOLUME, RpgConfig.DEFAULT_BGM_VOLUME).coerceIn(0f, 1f)
    )
    val volume: StateFlow<Float> = _volume.asStateFlow()

    @Volatile private var currentVol: Float = _volume.value
    @Volatile private var isPausedByLifecycle: Boolean = false
    @Volatile private var shouldPlay: Boolean = _enabled.value

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playJob: Job? = null
    private var audioTrack: AudioTrack? = null

    fun start() {
        isPausedByLifecycle = false
        shouldPlay = _enabled.value
        if (shouldPlay && playJob?.isActive != true) {
            launchSynthLoop()
        }
    }

    fun pause() {
        isPausedByLifecycle = true
        stopTrack()
    }

    fun resume() {
        isPausedByLifecycle = false
        if (_enabled.value && playJob?.isActive != true) {
            shouldPlay = true
            launchSynthLoop()
        }
    }

    fun setEnabled(enable: Boolean) {
        _enabled.value = enable
        shouldPlay = enable
        prefs.edit().putBoolean(KEY_BGM_ENABLED, enable).apply()
        if (enable && !isPausedByLifecycle) {
            if (playJob?.isActive != true) launchSynthLoop()
        } else {
            stopTrack()
        }
    }

    fun setVolume(newVolume: Float) {
        val clamped = newVolume.coerceIn(0f, 1f)
        _volume.value = clamped
        currentVol = clamped
        prefs.edit().putFloat(KEY_BGM_VOLUME, clamped).apply()
        runCatching { audioTrack?.setVolume(clamped) }
    }

    fun release() {
        shouldPlay = false
        stopTrack()
        scope.cancel()
    }

    private fun stopTrack() {
        playJob?.cancel()
        playJob = null
        val t = audioTrack
        audioTrack = null
        if (t != null) {
            runCatching {
                t.pause()
                t.flush()
                t.release()
            }
        }
    }

    private fun launchSynthLoop() {
        playJob = scope.launch {
            val sampleRate = 22050
            val bpm = 74.0
            val beatSec = 60.0 / bpm
            val barSamples = (beatSec * 4.0 * sampleRate).toInt()
            val chunkSize = 1024

            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(chunkSize * 4)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (e: Exception) {
                Log.w("LofiMusicPlayer", "Unable to initialize AudioTrack", e)
                return@launch
            }

            audioTrack = track
            runCatching {
                track.setVolume(currentVol)
                track.play()
            }.onFailure {
                Log.w("LofiMusicPlayer", "Unable to start AudioTrack", it)
                runCatching { track.release() }
                audioTrack = null
                return@launch
            }

            // Cozy jazzy Lo-fi progression: Fmaj7 -> Em7 -> Dm7 -> Cmaj7 (in Hz)
            val chords = arrayOf(
                doubleArrayOf(174.61, 220.00, 261.63, 329.63), // Fmaj7
                doubleArrayOf(164.81, 196.00, 246.94, 293.66), // Em7
                doubleArrayOf(146.83, 174.61, 220.00, 261.63), // Dm7
                doubleArrayOf(130.81, 196.00, 246.94, 329.63)  // Cmaj7
            )
            val bassNotes = doubleArrayOf(87.31, 82.41, 73.42, 65.41)

            // Gentle top melody notes per chord (pentatonic warmth)
            val melodySeq = arrayOf(
                doubleArrayOf(523.25, 0.0, 440.0, 392.0, 349.23, 0.0, 392.0, 0.0),
                doubleArrayOf(493.88, 0.0, 392.0, 0.0, 329.63, 0.0, 293.66, 0.0),
                doubleArrayOf(440.00, 0.0, 349.23, 329.63, 293.66, 0.0, 329.63, 0.0),
                doubleArrayOf(392.00, 0.0, 329.63, 0.0, 261.63, 0.0, 246.94, 0.0)
            )

            val pcm = ShortArray(chunkSize)
            val rand = Random(42)
            var sampleIndex = 0L
            var lpFilter = 0.0
            var noiseLp = 0.0

            try {
                while (isActive && shouldPlay && !isPausedByLifecycle) {
                    val volScale = currentVol.toDouble()
                    for (i in 0 until chunkSize) {
                        val barTotal = (sampleIndex / barSamples).toInt()
                        val chordIdx = barTotal % chords.size
                        val posInBar = (sampleIndex % barSamples).toInt()
                        val tBar = posInBar.toDouble() / sampleRate.toDouble()
                        val barFrac = posInBar.toDouble() / barSamples.toDouble()
                        val tGlobal = sampleIndex.toDouble() / sampleRate.toDouble()

                        val chord = chords[chordIdx]
                        val bassHz = bassNotes[chordIdx]

                        // Subtle tape wow/flutter detune for authentic Lo-fi feel
                        val wobble = 1.0 + 0.0022 * sin(2.0 * PI * 0.42 * tGlobal)

                        // Electric piano chord with slow mellow attack & decay
                        val chordEnv = (1.0 - exp(-tBar * 9.0)) * exp(-tBar * 0.72)
                        var pad = 0.0
                        for (n in chord.indices) {
                            val hz = chord[n] * wobble
                            // Gentle arpeggiated strum offset
                            val noteT = (tBar - n * 0.028).coerceAtLeast(0.0)
                            val nEnv = if (tBar >= n * 0.028) (1.0 - exp(-noteT * 22.0)) * exp(-noteT * 0.85) else 0.0
                            val tone = sin(2.0 * PI * hz * tGlobal) + 0.22 * sin(4.0 * PI * hz * tGlobal)
                            pad += tone * nEnv
                        }
                        pad *= 0.145 * chordEnv.coerceAtLeast(0.35)

                        // Warm deep bass pulse on beats 1 and 3
                        val beatPos = barFrac * 4.0
                        val bassEnv = when {
                            beatPos < 1.8 -> (1.0 - exp(-beatPos * 18.0)) * exp(-beatPos * 1.45)
                            beatPos >= 2.5 -> {
                                val bt = beatPos - 2.5
                                (1.0 - exp(-bt * 18.0)) * exp(-bt * 1.8) * 0.8
                            }
                            else -> 0.0
                        }
                        val bass = sin(2.0 * PI * bassHz * tGlobal) * 0.20 * bassEnv

                        // Soft kalimba/Rhodes melody plucks on eighth notes
                        val stepIdx = (barFrac * 8.0).toInt().coerceIn(0, 7)
                        val stepStart = stepIdx / 8.0
                        val stepT = (barFrac - stepStart) * (beatSec * 4.0)
                        val melHz = melodySeq[chordIdx][stepIdx]
                        val melody = if (melHz > 0.0 && stepT >= 0.0) {
                            val mEnv = (1.0 - exp(-stepT * 42.0)) * exp(-stepT * 4.2)
                            (sin(2.0 * PI * melHz * wobble * tGlobal) + 0.15 * sin(4.0 * PI * melHz * tGlobal)) * 0.068 * mEnv
                        } else 0.0

                        // Mellow Lo-fi kick (beat 0 & 2.5)
                        val kickT = when {
                            beatPos < 0.28 -> beatPos * beatSec
                            beatPos in 2.5..2.78 -> (beatPos - 2.5) * beatSec
                            else -> -1.0
                        }
                        val kick = if (kickT >= 0.0) {
                            val f = 48.0 + 72.0 * exp(-kickT * 28.0)
                            sin(2.0 * PI * f * kickT) * exp(-kickT * 14.0) * 0.19
                        } else 0.0

                        // Soft brushed snare (beats 1 & 3)
                        val rawNoise = rand.nextDouble() * 2.0 - 1.0
                        noiseLp = noiseLp * 0.78 + rawNoise * 0.22
                        val snareT = when {
                            beatPos in 1.0..1.18 -> (beatPos - 1.0) * beatSec
                            beatPos in 3.0..3.18 -> (beatPos - 3.0) * beatSec
                            else -> -1.0
                        }
                        val snare = if (snareT >= 0.0) {
                            noiseLp * exp(-snareT * 26.0) * 0.11
                        } else 0.0

                        // Gentle swung hi-hat tick
                        val hhGrid = (barFrac * 8.0) % 1.0
                        val hhT = hhGrid * (beatSec * 0.5)
                        val hihat = (rawNoise - noiseLp) * exp(-hhT * 65.0) * 0.025

                        // Subtle cozy vinyl crackle
                        val crackle = if (rand.nextInt(4500) == 0) (rand.nextDouble() - 0.5) * 0.09 else 0.0
                        val hiss = rawNoise * 0.005

                        val mixed = pad + bass + melody + kick + snare + hihat + crackle + hiss

                        // Warm one-pole low-pass filter for classic muffled Lo-fi warmth
                        lpFilter = lpFilter * 0.64 + mixed * 0.36
                        val out = (lpFilter * volScale * 18500.0).coerceIn(-32000.0, 32000.0)
                        pcm[i] = out.toInt().toShort()
                        sampleIndex++
                    }

                    val written = track.write(pcm, 0, chunkSize)
                    if (written < 0) break
                }
            } catch (e: Exception) {
                Log.w("LofiMusicPlayer", "Lo-fi synth loop ended", e)
            } finally {
                if (audioTrack === track) {
                    audioTrack = null
                }
                runCatching {
                    track.pause()
                    track.flush()
                    track.release()
                }
            }
        }
    }

    companion object {
        private const val KEY_BGM_ENABLED = "lofi_bgm_enabled"
        private const val KEY_BGM_VOLUME = "lofi_bgm_volume"
    }
}
