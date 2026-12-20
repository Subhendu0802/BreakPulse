package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Generates soft, calming acoustic marimba/bell-like tones offline with zero bundled audio files.
 */
object CalmFeedback {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private const val SAMPLE_RATE = 22050

    fun playPop(enabled: Boolean, combo: Int = 1) {
        if (!enabled) return
        val semitones = (combo - 1).coerceIn(0, 8)
        val pentatonicOffsets = intArrayOf(0, 2, 4, 7, 9, 12, 14, 16, 19)
        val freq = 392.0 * Math.pow(2.0, pentatonicOffsets[semitones] / 12.0)
        playTone(freqHz = freq, durationMs = 140, volume = 0.22)
    }

    fun playSoftTap(enabled: Boolean) {
        if (!enabled) return
        playTone(freqHz = 330.0, durationMs = 80, volume = 0.14)
    }

    fun playPerfect(enabled: Boolean) {
        if (!enabled) return
        playChord(listOf(523.25, 659.25, 783.99), durationMs = 340, volume = 0.16)
    }

    fun playError(enabled: Boolean) {
        if (!enabled) return
        playTone(freqHz = 210.0, durationMs = 150, volume = 0.16)
    }

    fun playComplete(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            playToneBlocking(523.25, 160, 0.18)
            playToneBlocking(659.25, 160, 0.18)
            playToneBlocking(783.99, 320, 0.20)
        }
    }

    fun playBreathCue(enabled: Boolean, rising: Boolean) {
        if (!enabled) return
        playTone(freqHz = if (rising) 396.0 else 288.0, durationMs = 260, volume = 0.14)
    }

    fun hapticTap(haptic: HapticFeedback, enabled: Boolean) {
        if (enabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun hapticStrong(haptic: HapticFeedback, enabled: Boolean) {
        if (enabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    private fun playTone(freqHz: Double, durationMs: Int, volume: Double) {
        scope.launch {
            playToneBlocking(freqHz, durationMs, volume)
        }
    }

    private fun playChord(freqs: List<Double>, durationMs: Int, volume: Double) {
        scope.launch {
            try {
                val sampleCount = (SAMPLE_RATE * durationMs) / 1000
                val buffer = ShortArray(sampleCount)
                for (i in 0 until sampleCount) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val env = envelope(i, sampleCount)
                    var sum = 0.0
                    for (f in freqs) {
                        sum += sin(2.0 * PI * f * t)
                    }
                    val sample = (sum / freqs.size) * env * volume * Short.MAX_VALUE
                    buffer[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                emitPcm(buffer)
            } catch (_: Exception) {
                // Gracefully ignore audio errors on headless/muted devices
            }
        }
    }

    private fun playToneBlocking(freqHz: Double, durationMs: Int, volume: Double) {
        try {
            val sampleCount = (SAMPLE_RATE * durationMs) / 1000
            val buffer = ShortArray(sampleCount)
            for (i in 0 until sampleCount) {
                val t = i.toDouble() / SAMPLE_RATE
                val env = envelope(i, sampleCount)
                val wave = sin(2.0 * PI * freqHz * t) + 0.18 * sin(4.0 * PI * freqHz * t)
                val sample = (wave / 1.18) * env * volume * Short.MAX_VALUE
                buffer[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            emitPcm(buffer)
        } catch (_: Exception) {
            // Gracefully ignore audio errors on headless/muted devices
        }
    }

    private fun envelope(index: Int, total: Int): Double {
        val attackSamples = (SAMPLE_RATE * 0.008).toInt().coerceAtLeast(1)
        val attack = if (index < attackSamples) index.toDouble() / attackSamples else 1.0
        val decayProgress = index.toDouble() / total.coerceAtLeast(1)
        val decay = exp(-3.8 * decayProgress)
        return attack * decay
    }

    private fun emitPcm(buffer: ShortArray) {
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(buffer.size * 2)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(buffer, 0, buffer.size)
        track.play()
        val sleepMs = ((buffer.size.toLong() * 1000L) / SAMPLE_RATE) + 30L
        Thread.sleep(sleepMs)
        track.stop()
        track.release()
    }
}
