package com.example.ludo.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.ludo.model.AudioGraphicsSettings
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
import kotlin.random.Random

/**
 * Pure Kotlin procedural PCM sound & ambient music synthesizer for Classic Ludo.
 * Zero external audio assets required; works 100% offline with mute & volume controls.
 */
class LudoSoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050

    @Volatile
    private var settings = AudioGraphicsSettings()

    private var musicJob: Job? = null

    fun updateSettings(newSettings: AudioGraphicsSettings) {
        settings = newSettings
        if (newSettings.isMuted || newSettings.musicVolume <= 0.02f) {
            stopBackgroundMusic()
        }
    }

    fun startBackgroundMusic() {
        if (musicJob?.isActive == true) return
        val current = settings
        if (current.isMuted || current.musicVolume <= 0.02f) return

        musicJob = scope.launch {
            // Soft pentatonic royal lounge arpeggio chords
            val melodyHz = listOf(
                261.63, 329.63, 392.00, 523.25,
                293.66, 349.23, 440.00, 587.33,
                220.00, 261.63, 329.63, 440.00,
                196.00, 246.94, 293.66, 392.00,
            )
            var idx = 0
            while (isActive) {
                val cfg = settings
                if (cfg.isMuted || cfg.musicVolume <= 0.02f || !PerformanceConfigHolder.current.soundEnabled) {
                    delay(450L)
                    continue
                }
                val freq = melodyHz[idx % melodyHz.size]
                idx++
                playBuffer(
                    generateWarmPadNote(
                        freqHz = freq,
                        durationMs = 620,
                        gain = cfg.musicVolume * 0.14f,
                    ),
                )
                delay(680L)
            }
        }
    }

    fun stopBackgroundMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    fun playButtonClick() {
        val vol = effectiveSfxVolume() ?: return
        scope.launch {
            playBuffer(generateTone(freqHz = 780.0, endFreqHz = 520.0, durationMs = 42, gain = vol * 0.35f))
        }
    }

    fun playDiceRoll() {
        val vol = effectiveSfxVolume() ?: return
        scope.launch {
            // 5 rapid wooden/ivory dice rattle knocks decelerating naturally
            val gaps = listOf(45L, 58L, 74L, 96L, 125L)
            gaps.forEachIndexed { idx, gap ->
                val pitch = 320.0 + Random.nextDouble(-55.0, 95.0) + idx * 25.0
                playBuffer(generatePercussiveKnock(pitch, durationMs = 34, gain = vol * (0.48f - idx * 0.04f)))
                delay(gap)
            }
        }
    }

    fun playTokenHop(stepIndex: Int) {
        val vol = effectiveSfxVolume() ?: return
        scope.launch {
            val baseFreq = 440.0 + (stepIndex.coerceIn(0, 6) * 48.0)
            playBuffer(generateTone(freqHz = baseFreq, endFreqHz = baseFreq * 1.18, durationMs = 68, gain = vol * 0.42f))
        }
    }

    fun playCapture() {
        val vol = effectiveSfxVolume() ?: return
        scope.launch {
            playBuffer(generateTone(freqHz = 620.0, endFreqHz = 135.0, durationMs = 210, gain = vol * 0.58f))
            delay(85L)
            playBuffer(generatePercussiveKnock(freqHz = 165.0, durationMs = 95, gain = vol * 0.52f))
        }
    }

    fun playHomeReached() {
        val vol = effectiveSfxVolume() ?: return
        scope.launch {
            val notes = listOf(523.25, 659.25, 783.99, 1046.50)
            notes.forEach { freq ->
                playBuffer(generateTone(freqHz = freq, endFreqHz = freq, durationMs = 105, gain = vol * 0.44f))
                delay(78L)
            }
        }
    }

    fun playVictoryFanfare() {
        val vol = effectiveSfxVolume() ?: return
        scope.launch {
            val fanfare = listOf(
                523.25 to 130,
                659.25 to 130,
                783.99 to 130,
                1046.50 to 260,
                783.99 to 120,
                1046.50 to 420,
            )
            for ((freq, dur) in fanfare) {
                playBuffer(generateWarmPadNote(freqHz = freq, durationMs = dur, gain = vol * 0.48f))
                delay((dur * 0.85f).toLong())
            }
        }
    }

    fun release() {
        stopBackgroundMusic()
        scope.cancel()
    }

    private fun effectiveSfxVolume(): Float? {
        val cfg = settings
        if (cfg.isMuted || cfg.sfxVolume <= 0.01f || !PerformanceConfigHolder.current.soundEnabled) return null
        return cfg.sfxVolume.coerceIn(0f, 1f)
    }

    private fun generateTone(
        freqHz: Double,
        endFreqHz: Double,
        durationMs: Int,
        gain: Float,
    ): ShortArray {
        val count = ((sampleRate * durationMs) / 1000).coerceAtLeast(64)
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = freqHz + (endFreqHz - freqHz) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * t) * exp(-2.2 * t)
            val sample = (sin(phase) * env * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            samples[i] = sample.toShort()
        }
        return samples
    }

    private fun generatePercussiveKnock(
        freqHz: Double,
        durationMs: Int,
        gain: Float,
    ): ShortArray {
        val count = ((sampleRate * durationMs) / 1000).coerceAtLeast(64)
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val env = exp(-8.0 * t)
            val body = sin(2.0 * PI * freqHz * (i.toDouble() / sampleRate))
            val click = (Random.nextDouble(-1.0, 1.0)) * exp(-18.0 * t) * 0.45
            val sample = ((body * 0.75 + click) * env * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            samples[i] = sample.toShort()
        }
        return samples
    }

    private fun generateWarmPadNote(
        freqHz: Double,
        durationMs: Int,
        gain: Float,
    ): ShortArray {
        val count = ((sampleRate * durationMs) / 1000).coerceAtLeast(128)
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val sec = i.toDouble() / sampleRate
            val env = sin(PI * t).coerceAtLeast(0.0)
            val wave = sin(2.0 * PI * freqHz * sec) * 0.72 +
                sin(2.0 * PI * freqHz * 2.0 * sec) * 0.22 +
                sin(2.0 * PI * freqHz * 0.5 * sec) * 0.14
            val sample = (wave * env * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            samples[i] = sample.toShort()
        }
        return samples
    }

    private suspend fun playBuffer(pcm: ShortArray) {
        var track: AudioTrack? = null
        try {
            val byteSize = pcm.size * 2
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(byteSize)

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
            val sleepMs = (pcm.size * 1000L / sampleRate) + 20L
            delay(sleepMs)
        } catch (_: Throwable) {
            // Gracefully ignore audio backend unavailability on headless devices
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
                // Ignore teardown error
            }
        }
    }
}
