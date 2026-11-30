package com.example.mathmaster.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.performance.PerformanceConfigHolder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Pure-Kotlin procedural PCM audio feedback engine for Math Master.
 */
class MathSoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050

    @Volatile
    var enabled: Boolean = true

    private fun isAudioAllowed(): Boolean = enabled && PerformanceConfigHolder.current.soundEnabled

    fun release() {
        scope.cancel()
    }

    fun playTap() {
        if (!isAudioAllowed()) return
        scope.launch {
            playBuffer(tone(740.0, 560.0, 36, 0.25f))
        }
    }

    fun playCorrect(streak: Int) {
        if (!isAudioAllowed()) return
        scope.launch {
            val base = 523.25 + (streak.coerceIn(0, 8) * 38.0)
            playBuffer(tone(base, base * 1.25, 90, 0.36f))
            delay(65L)
            playBuffer(tone(base * 1.25, base * 1.5, 110, 0.34f))
        }
    }

    fun playWrong() {
        if (!isAudioAllowed()) return
        scope.launch {
            playBuffer(tone(260.0, 155.0, 190, 0.42f))
        }
    }

    fun playLifeline() {
        if (!isAudioAllowed()) return
        scope.launch {
            playBuffer(tone(660.0, 990.0, 120, 0.34f))
        }
    }

    fun playTimerWarn() {
        if (!isAudioAllowed()) return
        scope.launch {
            playBuffer(tone(880.0, 880.0, 45, 0.22f))
        }
    }

    fun playFinishFanfare() {
        if (!isAudioAllowed()) return
        scope.launch {
            val notes = listOf(523.25, 659.25, 783.99, 1046.50)
            notes.forEach { hz ->
                playBuffer(tone(hz, hz, 120, 0.38f))
                delay(95L)
            }
        }
    }

    private fun tone(startHz: Double, endHz: Double, durationMs: Int, gain: Float): ShortArray {
        val count = ((sampleRate * durationMs) / 1000).coerceAtLeast(64)
        val buf = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * t) * exp(-2.0 * t)
            buf[i] = (sin(phase) * env * gain * Short.MAX_VALUE)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return buf
    }

    private suspend fun playBuffer(pcm: ShortArray) {
        var track: AudioTrack? = null
        try {
            val bytes = pcm.size * 2
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(bytes)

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
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            delay((pcm.size * 1000L / sampleRate) + 20L)
        } catch (_: Throwable) {
            // Gracefully ignore audio unavailability
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
                // Ignore
            }
        }
    }
}
