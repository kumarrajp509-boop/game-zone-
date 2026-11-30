package com.example.squaremaster.audio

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

class SquareSoundEngine(context: Context) {

    private val appContext = context.applicationContext
    private val executor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "SquareMasterAudio").apply { isDaemon = true }
    }

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    private var released: Boolean = false

    private val vibrator: Vibrator? by lazy {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        }.getOrNull()
    }

    fun playTap() {
        playNotes(listOf(660.0 to 32), gain = 0.14)
        vibrate(12L, 60)
    }

    fun playCorrect() {
        playNotes(listOf(587.33 to 65, 880.0 to 105), gain = 0.22)
        vibrate(25L, 120)
    }

    fun playWrong() {
        playNotes(listOf(270.0 to 85, 200.0 to 120), gain = 0.2)
        vibrate(48L, 150)
    }

    fun playTimerTick() {
        playNotes(listOf(960.0 to 28), gain = 0.13)
        vibrate(10L, 50)
    }

    fun playVictory() {
        playNotes(listOf(523.25 to 75, 659.25 to 75, 783.99 to 85, 1046.5 to 160), gain = 0.24)
        vibrate(55L, 175)
    }

    private fun vibrate(ms: Long, amplitude: Int) {
        if (released || !PerformanceConfigHolder.current.vibrationEnabled) return
        runCatching {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(ms, amplitude.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(ms)
            }
        }
    }

    private fun playNotes(notes: List<Pair<Double, Int>>, gain: Double) {
        if (released || !soundEnabled || !PerformanceConfigHolder.current.soundEnabled) return
        runCatching {
            executor.execute {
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
                    i < 100 -> i / 100.0
                    i > count - 160 -> ((count - i).coerceAtLeast(0)) / 160.0
                    else -> 1.0
                }
                val s = sin(2.0 * PI * freq * i / sampleRate) * gain * env
                pcm[offset + i] = (s * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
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
            Thread.sleep(notes.sumOf { it.second }.toLong() + 20L)
        } catch (_: Throwable) {
            // Ignore interrupted playback
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }

    fun release() {
        released = true
        runCatching { executor.shutdownNow() }
    }
}
