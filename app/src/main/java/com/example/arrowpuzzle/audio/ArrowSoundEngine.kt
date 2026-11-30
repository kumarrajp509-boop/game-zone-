package com.example.arrowpuzzle.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.performance.PerformanceConfigHolder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Memory-safe, coroutine-based PCM sound & optional ambient music engine for Arrow Puzzle.
 * Honors global PerformanceConfigHolder sound switch and guarantees AudioTrack release.
 */
class ArrowSoundEngine {
    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var musicEnabled: Boolean = false
        set(value) {
            if (field == value) return
            field = value
            if (value) startAmbientMusic() else stopAmbientMusic()
        }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var musicJob: Job? = null

    private fun isAudioAllowed(): Boolean = soundEnabled && PerformanceConfigHolder.current.soundEnabled

    fun playTap() {
        if (!isAudioAllowed()) return
        playTone(620.0, 40, 0.14f)
    }

    fun playSlideOut(comboStep: Int) {
        if (!isAudioAllowed()) return
        val base = (440.0 + (comboStep.coerceAtMost(12) * 32.0))
        scope.launch {
            playSweep(base, base * 1.42, 95, 0.22f)
        }
    }

    fun playBlocked() {
        if (!isAudioAllowed()) return
        scope.launch {
            playSweep(175.0, 175.0, 90, 0.20f)
        }
    }

    fun playHint() {
        if (!isAudioAllowed()) return
        scope.launch {
            playSweep(740.0, 740.0, 75, 0.18f)
            playSweep(987.77, 987.77, 110, 0.18f)
        }
    }

    fun playUndo() {
        if (!isAudioAllowed()) return
        scope.launch {
            playSweep(540.0, 390.0, 75, 0.16f)
        }
    }

    fun playVictory() {
        if (!isAudioAllowed()) return
        scope.launch {
            val notes = listOf(523.25, 659.25, 783.99, 1046.50)
            notes.forEachIndexed { idx, freq ->
                playSweep(freq, freq, if (idx == notes.lastIndex) 260 else 95, 0.24f)
            }
        }
    }

    fun stopAll() {
        stopAmbientMusic()
    }

    fun release() {
        stopAmbientMusic()
        scope.cancel()
    }

    private fun startAmbientMusic() {
        musicJob?.cancel()
        musicJob = scope.launch {
            val chord = listOf(261.63, 329.63, 392.00, 329.63, 293.66, 392.00, 440.00, 392.00)
            var idx = 0
            while (isActive && musicEnabled) {
                if (isAudioAllowed()) {
                    playSweep(chord[idx % chord.size], chord[idx % chord.size], 420, 0.055f)
                    idx++
                }
                delay(780L)
            }
        }
    }

    private fun stopAmbientMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    private fun playTone(freqHz: Double, durationMs: Int, gain: Float) {
        scope.launch {
            playSweep(freqHz, freqHz, durationMs, gain)
        }
    }

    private suspend fun playSweep(startHz: Double, endHz: Double, durationMs: Int, gain: Float) {
        var track: AudioTrack? = null
        try {
            val sampleRate = 22050
            val totalSamples = (sampleRate * durationMs) / 1000
            if (totalSamples <= 0) return
            val pcm = ShortArray(totalSamples)
            var phase = 0.0
            for (i in 0 until totalSamples) {
                val t = i.toDouble() / totalSamples.toDouble()
                val freq = startHz + (endHz - startHz) * t
                val env = (1.0 - exp(-t * 28.0)) * exp(-t * 3.8)
                phase += (2.0 * PI * freq) / sampleRate
                pcm[i] = (sin(phase) * env * gain * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(maxOf(minBuf, pcm.size * 2))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            delay(durationMs.toLong() + 20L)
        } catch (_: Throwable) {
            // Safe fallback if audio device unavailable
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }
}
