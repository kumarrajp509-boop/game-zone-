package com.example.sciencemaster.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.performance.PerformanceConfigHolder
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.sin

class ScienceSoundEngine(context: Context) {

    private val appContext = context.applicationContext
    private val audioExecutor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "ScienceMasterAudio").apply { isDaemon = true }
    }

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var vibrationEnabled: Boolean = true

    @Volatile
    private var released: Boolean = false

    private val vibrator: Vibrator? by lazy {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        }.getOrNull()
    }

    fun playTap() {
        playToneSequence(listOf(640.0 to 36), gain = 0.16)
        vibrate(14L, 65)
    }

    fun playCorrect() {
        playToneSequence(listOf(587.33 to 70, 880.0 to 110), gain = 0.24)
        vibrate(28L, 120)
    }

    fun playWrong() {
        playToneSequence(listOf(280.0 to 90, 210.0 to 130), gain = 0.22)
        vibrate(55L, 160)
    }

    fun playTimerTick() {
        playToneSequence(listOf(980.0 to 32), gain = 0.15)
        vibrate(12L, 55)
    }

    fun playLevelVictory() {
        playToneSequence(
            listOf(523.25 to 80, 659.25 to 80, 783.99 to 90, 1046.5 to 170),
            gain = 0.26,
        )
        vibrate(65L, 180)
    }

    private fun vibrate(durationMs: Long, amplitude: Int) {
        if (released || !vibrationEnabled || !PerformanceConfigHolder.current.vibrationEnabled) return
        runCatching {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(durationMs)
            }
        }
    }

    private fun playToneSequence(notes: List<Pair<Double, Int>>, gain: Double) {
        if (released || !soundEnabled || !PerformanceConfigHolder.current.soundEnabled) return
        runCatching {
            audioExecutor.execute {
                if (released) return@execute
                playPcm(notes, gain)
            }
        }
    }

    private fun playPcm(notes: List<Pair<Double, Int>>, gain: Double) {
        val sampleRate = 22050
        val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
        if (totalSamples <= 0) return
        val pcm = ShortArray(totalSamples)
        var offset = 0
        for ((freq, ms) in notes) {
            val count = (sampleRate * ms) / 1000
            for (i in 0 until count) {
                val env = when {
                    i < 120 -> i / 120.0
                    i > count - 180 -> ((count - i).coerceAtLeast(0)) / 180.0
                    else -> 1.0
                }
                val sample = sin(2.0 * PI * freq * i / sampleRate) * gain * env
                pcm[offset + i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            offset += count
        }

        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(pcm.size * 2)

        val track = runCatching {
            AudioTrack.Builder()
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
        }.getOrNull() ?: return

        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            val totalMs = notes.sumOf { it.second }.toLong()
            Thread.sleep(totalMs + 25L)
        } catch (_: Throwable) {
            // Ignore interrupted playback on shutdown
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }

    fun release() {
        released = true
        runCatching { audioExecutor.shutdownNow() }
    }
}
