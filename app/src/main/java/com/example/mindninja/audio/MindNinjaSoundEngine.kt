package com.example.mindninja.audio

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
import kotlin.math.sin

/**
 * Memory-safe, coroutine-based neon sound engine for MIND NINJA.
 * Honors global PerformanceConfigHolder sound switch and guarantees AudioTrack release.
 */
class MindNinjaSoundEngine {

    @Volatile
    var enabled: Boolean = true

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val musicalNotesHz = doubleArrayOf(
        261.63, // C4
        329.63, // E4
        392.00, // G4
        493.88, // B4
        587.33, // D5
        698.46, // F5
    )

    fun release() {
        scope.cancel()
    }

    fun playTap() = playToneSequence(listOf(620.0 to 36))

    fun playPadTone(padIndex: Int) {
        val freq = musicalNotesHz[padIndex.coerceIn(0, musicalNotesHz.lastIndex)]
        playToneSequence(listOf(freq to 190))
    }

    fun playCorrect(streak: Int) {
        val base = 540.0 + (streak.coerceAtMost(8) * 32.0)
        playToneSequence(listOf(base to 70, (base * 1.25) to 110))
    }

    fun playWrong() {
        playToneSequence(listOf(230.0 to 95, 165.0 to 140))
    }

    fun playBossStrike() {
        playToneSequence(listOf(420.0 to 55, 680.0 to 65, 920.0 to 110))
    }

    fun playTimerWarn() {
        playToneSequence(listOf(880.0 to 45))
    }

    fun playVictory() {
        playToneSequence(listOf(523.25 to 90, 659.25 to 90, 783.99 to 110, 1046.50 to 210))
    }

    private fun playToneSequence(notes: List<Pair<Double, Int>>) {
        if (!enabled || !PerformanceConfigHolder.current.soundEnabled) return
        scope.launch {
            var track: AudioTrack? = null
            try {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (_, ms) -> (sampleRate * ms) / 1000 }
                if (totalSamples <= 0) return@launch

                val buffer = ShortArray(totalSamples)
                var offset = 0
                for ((freq, ms) in notes) {
                    val count = (sampleRate * ms) / 1000
                    for (i in 0 until count) {
                        val env = when {
                            i < count / 10 -> i.toDouble() / (count / 10.0).coerceAtLeast(1.0)
                            i > count * 0.78 -> ((count - i).toDouble() / (count * 0.22).coerceAtLeast(1.0)).coerceIn(0.0, 1.0)
                            else -> 1.0
                        }
                        val sample = sin(2.0 * PI * freq * i / sampleRate) * env * 0.34
                        buffer[offset + i] = (sample * Short.MAX_VALUE).toInt().toShort()
                    }
                    offset += count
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
                    .setBufferSizeInBytes(maxOf(minBuf, buffer.size * 2))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.play()
                val durationMs = notes.sumOf { it.second }.toLong() + 40L
                delay(durationMs)
            } catch (_: Throwable) {
                // Ignore audio unavailability in headless environments
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }
}
