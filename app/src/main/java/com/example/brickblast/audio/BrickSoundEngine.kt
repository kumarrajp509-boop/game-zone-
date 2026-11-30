package com.example.brickblast.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.performance.PerformanceConfigHolder
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Memory-safe, bounded-pool PCM synthesized audio & haptic engine for Brick Blast.
 * Uses a 2-thread daemon executor instead of spawning threads per hit, preventing
 * thread churn and AudioTrack exhaustion on low-RAM Android devices.
 */
class BrickSoundEngine(private val context: Context) {

    @Volatile var soundEnabled: Boolean = true
    @Volatile var vibrationEnabled: Boolean = true

    private val released = AtomicBoolean(false)
    private val lastHitMs = AtomicLong(0L)
    private val lastBoomMs = AtomicLong(0L)
    private val sampleRate = 22050

    private val audioExecutor: ExecutorService = Executors.newFixedThreadPool(2) { r ->
        Thread(r, "BrickAudioWorker").apply { isDaemon = true }
    }

    private fun isAudioAllowed(): Boolean =
        !released.get() && soundEnabled && PerformanceConfigHolder.current.soundEnabled

    private fun isHapticAllowed(): Boolean =
        !released.get() && vibrationEnabled && PerformanceConfigHolder.current.vibrationEnabled

    fun playTap() {
        if (!isAudioAllowed()) return
        submitAudio { playPcmSync(generateSineSweep(580.0, 740.0, 36, 0.22)) }
    }

    fun playBounce(combo: Int = 0) {
        if (!isAudioAllowed()) return
        val now = System.currentTimeMillis()
        val prev = lastHitMs.get()
        if (now - prev < 44L) return
        if (!lastHitMs.compareAndSet(prev, now)) return

        val pitchStep = (combo % 14) * 32.0
        val f0 = 380.0 + pitchStep
        submitAudio { playPcmSync(generateSineSweep(f0, f0 * 1.18, 42, 0.24)) }
    }

    fun playBrickBreak() {
        if (!isAudioAllowed()) return
        val now = System.currentTimeMillis()
        val prev = lastHitMs.get()
        if (now - prev < 40L) return
        lastHitMs.set(now)
        submitAudio { playPcmSync(generateSineSweep(680.0, 1040.0, 65, 0.28)) }
    }

    fun playPickup() {
        if (!isAudioAllowed()) return
        submitAudio {
            val count = (sampleRate * 90) / 1000
            val pcm = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = exp(-4.8 * (i.toDouble() / count))
                val sample = ((sin(2.0 * PI * 660.0 * t) + sin(2.0 * PI * 990.0 * t)) * 0.5) * env * 0.26
                pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playPcmSync(pcm)
        }
    }

    fun playLaser() {
        if (!isAudioAllowed()) return
        submitAudio { playPcmSync(generateSineSweep(1280.0, 260.0, 140, 0.30)) }
        hapticLight()
    }

    fun playExplosion() {
        if (!isAudioAllowed()) return
        val now = System.currentTimeMillis()
        val prev = lastBoomMs.get()
        if (now - prev < 100L) return
        lastBoomMs.set(now)
        submitAudio {
            val count = (sampleRate * 195) / 1000
            val pcm = ShortArray(count)
            val rng = Random.Default
            var phase = 0.0
            for (i in 0 until count) {
                val frac = i.toDouble() / count
                val env = exp(-5.2 * frac)
                val freq = 140.0 * (1.0 - frac * 0.65)
                phase += 2.0 * PI * freq / sampleRate
                val sample = (sin(phase) * 0.65 + (rng.nextDouble() * 2.0 - 1.0) * 0.45) * env * 0.35
                pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playPcmSync(pcm)
        }
        hapticHeavy()
    }

    fun playVictory() {
        if (!isAudioAllowed()) return
        submitAudio {
            val notes = listOf(523.25, 659.25, 783.99, 1046.50)
            for ((i, f) in notes.withIndex()) {
                if (released.get()) break
                playPcmSync(generateSineSweep(f, f * 1.01, if (i == 3) 240 else 105, 0.28))
            }
        }
        hapticHeavy()
    }

    fun playGameOver() {
        if (!isAudioAllowed()) return
        submitAudio {
            val notes = listOf(392.0, 349.23, 293.66, 220.0)
            for (f in notes) {
                if (released.get()) break
                playPcmSync(generateSineSweep(f, f * 0.94, 125, 0.25))
            }
        }
        hapticHeavy()
    }

    fun hapticLight() {
        if (!isHapticAllowed()) return
        vibrateMs(16L, 90)
    }

    fun hapticHeavy() {
        if (!isHapticAllowed()) return
        vibrateMs(40L, 175)
    }

    fun release() {
        if (released.compareAndSet(false, true)) {
            audioExecutor.shutdownNow()
        }
    }

    private fun submitAudio(block: () -> Unit) {
        if (released.get()) return
        try {
            audioExecutor.execute(block)
        } catch (_: Throwable) {
            // Safe ignore if shutting down
        }
    }

    private fun vibrateMs(ms: Long, amp: Int) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                mgr?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(ms, amp.coerceIn(1, 255)))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(ms)
                }
            }
        } catch (_: Throwable) {
        }
    }

    private fun generateSineSweep(freqStart: Double, freqEnd: Double, durationMs: Int, gain: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val pcm = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val frac = i.toDouble() / count.coerceAtLeast(1)
            val freq = freqStart + (freqEnd - freqStart) * frac
            phase += 2.0 * PI * freq / sampleRate
            val env = exp(-5.0 * frac) * (if (i < 60) i / 60.0 else 1.0)
            val sample = sin(phase) * env * gain
            pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return pcm
    }

    private fun playPcmSync(pcm: ShortArray) {
        var track: AudioTrack? = null
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
            val bufBytes = maxOf(minBuf, pcm.size * 2)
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
                .setBufferSizeInBytes(bufBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep((pcm.size * 1000L / sampleRate) + 14L)
        } catch (_: Throwable) {
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }
}
