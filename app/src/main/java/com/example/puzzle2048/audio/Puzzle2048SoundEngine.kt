package com.example.puzzle2048.audio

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
import kotlin.math.ln
import kotlin.math.sin

/**
 * Memory-safe, bounded-pool synthesized audio, optional ambient music loop & haptic engine
 * for 2048 Puzzle Master. Honors both game-level and global Game Zone performance settings.
 */
class Puzzle2048SoundEngine(private val context: Context) {

    @Volatile var soundEnabled: Boolean = true
    @Volatile var vibrationEnabled: Boolean = true
    @Volatile private var musicRequested: Boolean = false

    private val released = AtomicBoolean(false)
    private val musicRunning = AtomicBoolean(false)
    private val lastSwipeMs = AtomicLong(0L)
    private val sampleRate = 22050

    private val sfxExecutor: ExecutorService = Executors.newFixedThreadPool(2) { r ->
        Thread(r, "Puzzle2048Audio").apply { isDaemon = true }
    }

    private val vibrator: Vibrator? by lazy {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                mgr?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        }.getOrNull()
    }

    @Volatile
    private var musicThread: Thread? = null

    private fun isAudioAllowed(): Boolean =
        !released.get() && soundEnabled && PerformanceConfigHolder.current.soundEnabled

    private fun isHapticAllowed(): Boolean =
        !released.get() && vibrationEnabled && PerformanceConfigHolder.current.vibrationEnabled

    fun syncMusicState(enabled: Boolean, appForeground: Boolean = true) {
        musicRequested = enabled
        if (enabled && appForeground && !released.get() && PerformanceConfigHolder.current.soundEnabled) {
            startAmbientMusicLoop()
        } else {
            stopAmbientMusicLoop()
        }
    }

    fun pauseMusic() {
        stopAmbientMusicLoop()
    }

    fun resumeMusicIfEnabled() {
        if (musicRequested && !released.get() && PerformanceConfigHolder.current.soundEnabled) {
            startAmbientMusicLoop()
        }
    }

    fun playTap() {
        if (!isAudioAllowed()) return
        submitSfx { playPcmSync(generateSineSweep(540.0, 680.0, 34, 0.20)) }
    }

    fun playSwipe() {
        hapticMove()
        if (!isAudioAllowed()) return
        val now = System.currentTimeMillis()
        val prev = lastSwipeMs.get()
        if (now - prev < 45L) return
        if (!lastSwipeMs.compareAndSet(prev, now)) return
        submitSfx { playPcmSync(generateSineSweep(260.0, 390.0, 46, 0.16)) }
    }

    fun playMerge(mergedValue: Int, mergeCount: Int = 1) {
        hapticMerge(mergedValue = mergedValue, mergeCount = mergeCount)
        if (!isAudioAllowed()) return
        val power = (ln(mergedValue.coerceAtLeast(4).toDouble()) / ln(2.0)).toInt().coerceIn(2, 13)
        // Pleasant pentatonic climb as tile values double
        val pentatonic = doubleArrayOf(329.63, 392.00, 440.00, 523.25, 587.33, 659.25, 783.99, 880.00, 1046.50, 1174.66, 1318.51, 1567.98)
        val baseFreq = pentatonic[(power - 2).coerceIn(0, pentatonic.lastIndex)]
        submitSfx {
            val count = (sampleRate * 95) / 1000
            val pcm = ShortArray(count)
            for (i in 0 until count) {
                val frac = i.toDouble() / count
                val t = i.toDouble() / sampleRate
                val env = exp(-5.0 * frac) * (if (i < 55) i / 55.0 else 1.0)
                val sample = (sin(2.0 * PI * baseFreq * t) * 0.72 + sin(2.0 * PI * baseFreq * 1.5 * t) * 0.28) * env * 0.27
                pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playPcmSync(pcm)
        }
    }

    fun playUndo() {
        if (isHapticAllowed()) vibrateMs(16L, 80)
        if (!isAudioAllowed()) return
        submitSfx { playPcmSync(generateSineSweep(640.0, 420.0, 72, 0.22)) }
    }

    fun play2048Fanfare() {
        hapticMilestone2048()
        if (!isAudioAllowed()) return
        submitSfx {
            val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50, 1318.51)
            for ((idx, freq) in notes.withIndex()) {
                if (released.get()) break
                playPcmSync(generateSineSweep(freq, freq * 1.015, if (idx == notes.lastIndex) 260 else 105, 0.30))
            }
        }
    }

    fun playGameOver() {
        if (isHapticAllowed()) vibrateMs(45L, 175)
        if (!isAudioAllowed()) return
        submitSfx {
            val notes = doubleArrayOf(392.00, 349.23, 293.66, 220.00)
            for (freq in notes) {
                if (released.get()) break
                playPcmSync(generateSineSweep(freq, freq * 0.96, 130, 0.24))
            }
        }
    }

    /** Crisp subtle tick on every valid tile slide move. */
    fun hapticMove() {
        if (!isHapticAllowed()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibratePredefinedOrFallback(VibrationEffect.EFFECT_TICK, 10L, 58)
        } else {
            vibrateMs(10L, 58)
        }
    }

    /** Tactile merge feedback scaled by merged tile tier and multi-merge combos. */
    fun hapticMerge(mergedValue: Int, mergeCount: Int = 1) {
        if (!isHapticAllowed()) return
        when {
            mergedValue >= 2048 -> hapticMilestone2048()
            mergeCount >= 2 -> {
                // Satisfying double-pulse rhythm for multi-merge combos
                val peakAmp = if (mergedValue >= 128) 200 else 155
                vibrateWaveform(
                    timings = longArrayOf(0L, 14L, 32L, 22L),
                    amplitudes = intArrayOf(0, 110, 0, peakAmp),
                )
            }
            mergedValue >= 512 -> vibrateMs(30L, 195)
            mergedValue >= 128 -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    vibratePredefinedOrFallback(VibrationEffect.EFFECT_HEAVY_CLICK, 24L, 160)
                } else {
                    vibrateMs(24L, 160)
                }
            }
            else -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    vibratePredefinedOrFallback(VibrationEffect.EFFECT_CLICK, 16L, 115)
                } else {
                    vibrateMs(16L, 115)
                }
            }
        }
    }

    /** Celebratory rising 3-pulse haptic pattern when reaching 2048 or clearing a challenge. */
    fun hapticMilestone2048() {
        if (!isHapticAllowed()) return
        vibrateWaveform(
            timings = longArrayOf(0L, 22L, 42L, 32L, 42L, 60L),
            amplitudes = intArrayOf(0, 135, 0, 195, 0, 255),
        )
    }

    fun hapticLight() {
        if (isHapticAllowed()) vibrateMs(12L, 75)
    }

    fun release() {
        if (released.compareAndSet(false, true)) {
            stopAmbientMusicLoop()
            sfxExecutor.shutdownNow()
        }
    }

    private fun startAmbientMusicLoop() {
        if (!musicRunning.compareAndSet(false, true)) return
        val thread = Thread({
            // Calm, warm pentatonic ambient pad notes (very low volume & low CPU)
            val chordRoots = doubleArrayOf(261.63, 293.66, 329.63, 392.00, 329.63, 293.66)
            var idx = 0
            while (musicRunning.get() && !released.get() && musicRequested && PerformanceConfigHolder.current.soundEnabled) {
                val root = chordRoots[idx % chordRoots.size]
                val fifth = root * 1.5
                val durationMs = 1200
                val count = (sampleRate * durationMs) / 1000
                val pcm = ShortArray(count)
                for (i in 0 until count) {
                    val frac = i.toDouble() / count
                    val t = i.toDouble() / sampleRate
                    val env = sin(PI * frac) * 0.55
                    val sample = (sin(2.0 * PI * root * t) * 0.65 + sin(2.0 * PI * fifth * t) * 0.35) * env * 0.085
                    pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                if (!musicRunning.get() || released.get()) break
                playPcmSync(pcm)
                idx++
            }
            musicRunning.set(false)
        }, "Puzzle2048Music").apply { isDaemon = true }
        musicThread = thread
        thread.start()
    }

    private fun stopAmbientMusicLoop() {
        musicRunning.set(false)
        musicThread?.interrupt()
        musicThread = null
    }

    private fun submitSfx(block: () -> Unit) {
        if (released.get()) return
        try {
            sfxExecutor.execute(block)
        } catch (_: Throwable) {
        }
    }

    private fun vibratePredefinedOrFallback(effectId: Int, fallbackMs: Long, fallbackAmp: Int) {
        try {
            val vib = vibrator ?: return
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vib.vibrate(VibrationEffect.createPredefined(effectId))
            } else {
                vibrateMs(fallbackMs, fallbackAmp)
            }
        } catch (_: Throwable) {
            vibrateMs(fallbackMs, fallbackAmp)
        }
    }

    private fun vibrateWaveform(timings: LongArray, amplitudes: IntArray) {
        try {
            val vib = vibrator ?: return
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (vib.hasAmplitudeControl()) {
                    vib.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
                } else {
                    vib.vibrate(VibrationEffect.createWaveform(timings, -1))
                }
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(timings, -1)
            }
        } catch (_: Throwable) {
        }
    }

    private fun vibrateMs(ms: Long, amp: Int) {
        try {
            val vib = vibrator ?: return
            if (vib.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val effectiveAmp = if (vib.hasAmplitudeControl()) {
                        amp.coerceIn(1, 255)
                    } else {
                        VibrationEffect.DEFAULT_AMPLITUDE
                    }
                    vib.vibrate(VibrationEffect.createOneShot(ms, effectiveAmp))
                } else {
                    @Suppress("DEPRECATION")
                    vib.vibrate(ms)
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
            val env = exp(-4.8 * frac) * (if (i < 50) i / 50.0 else 1.0)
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
            Thread.sleep((pcm.size * 1000L / sampleRate) + 12L)
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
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
