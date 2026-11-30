package com.example.cubemaster.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.performance.PerformanceConfigHolder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

class CubeSoundEngine(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var soundEnabled: Boolean = true

    fun playTap() {
        playTone(freqHz = 720.0, durationMs = 34, volume = 0.22f)
        vibrate(10L)
    }

    fun playCorrect() {
        playChord(listOf(587.33, 880.0, 1174.66), durationMs = 150, volume = 0.28f)
        vibrate(18L)
    }

    fun playWrong() {
        playTone(freqHz = 210.0, durationMs = 180, volume = 0.28f)
        vibrate(32L)
    }

    fun playTimerTick() {
        playTone(freqHz = 980.0, durationMs = 24, volume = 0.16f)
    }

    fun playVictory() {
        playChord(listOf(523.25, 659.25, 783.99, 1046.5), durationMs = 280, volume = 0.30f)
        vibrate(35L)
    }

    private fun playTone(freqHz: Double, durationMs: Int, volume: Float) {
        if (!soundEnabled || !PerformanceConfigHolder.current.soundEnabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val count = (sampleRate * durationMs) / 1000
                val pcm = ShortArray(count)
                for (i in 0 until count) {
                    val env = 1.0 - (i.toDouble() / count)
                    val sample = sin(2.0 * PI * freqHz * i / sampleRate) * env * volume
                    pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                emitPcm(pcm, sampleRate)
            }
        }
    }

    private fun playChord(freqs: List<Double>, durationMs: Int, volume: Float) {
        if (!soundEnabled || !PerformanceConfigHolder.current.soundEnabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val count = (sampleRate * durationMs) / 1000
                val pcm = ShortArray(count)
                val norm = 1.0 / freqs.size.coerceAtLeast(1)
                for (i in 0 until count) {
                    val env = 1.0 - (i.toDouble() / count)
                    var sum = 0.0
                    for (f in freqs) {
                        sum += sin(2.0 * PI * f * i / sampleRate)
                    }
                    val sample = sum * norm * env * volume
                    pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                emitPcm(pcm, sampleRate)
            }
        }
    }

    private fun emitPcm(pcm: ShortArray, sampleRate: Int) {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(pcm.size * 2)
        val track = AudioTrack.Builder()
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
        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(((pcm.size * 1000L) / sampleRate) + 25L)
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }

    private fun vibrate(ms: Long) {
        if (!PerformanceConfigHolder.current.vibrationEnabled) return
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(ms)
            }
        }
    }

    fun release() {
        scope.cancel()
    }
}
