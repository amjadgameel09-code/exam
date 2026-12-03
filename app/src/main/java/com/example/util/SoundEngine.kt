package com.example.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * Pure-Kotlin offline audio synthesizer using Android AudioTrack (16-bit PCM).
 * Mirrors src/utils/soundEngine.ts with warm sine + harmonic chimes and smooth ADSR envelopes.
 * Uses USAGE_MEDIA so chimes play reliably and clearly on Android devices and emulators.
 */
class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    companion object {
        private const val SAMPLE_RATE = 44100
    }

    /**
     * 1. Exam Completion Chime: C5 -> E5 -> G5 -> C6 warm harmonic arpeggio.
     */
    fun playExamComplete(enabled: Boolean = true) {
        if (!enabled) return
        scope.launch {
            val notes = listOf(
                ToneSpec(freqHz = 523.25, startSec = 0.00, durationSec = 0.70, volume = 0.34), // C5
                ToneSpec(freqHz = 659.25, startSec = 0.11, durationSec = 0.72, volume = 0.34), // E5
                ToneSpec(freqHz = 783.99, startSec = 0.22, durationSec = 0.76, volume = 0.36), // G5
                ToneSpec(freqHz = 1046.50, startSec = 0.34, durationSec = 1.05, volume = 0.40) // C6
            )
            playMix(totalDurationSec = 1.45, tones = notes)
        }
    }

    /**
     * 2. Timer Finished Alert: Clear, dignified triple soft-bell chime.
     */
    fun playTimerEnd(enabled: Boolean = true) {
        if (!enabled) return
        scope.launch {
            val notes = listOf(
                ToneSpec(freqHz = 659.25, startSec = 0.00, durationSec = 0.42, volume = 0.28),
                ToneSpec(freqHz = 880.00, startSec = 0.00, durationSec = 0.48, volume = 0.36),
                ToneSpec(freqHz = 659.25, startSec = 0.38, durationSec = 0.42, volume = 0.28),
                ToneSpec(freqHz = 880.00, startSec = 0.38, durationSec = 0.48, volume = 0.36),
                ToneSpec(freqHz = 659.25, startSec = 0.76, durationSec = 0.65, volume = 0.26),
                ToneSpec(freqHz = 880.00, startSec = 0.76, durationSec = 0.80, volume = 0.38)
            )
            playMix(totalDurationSec = 1.62, tones = notes)
        }
    }

    /**
     * 3. Step Advance Soft Tick: Subtle, crisp UI chime when advancing questions.
     */
    fun playStepNext(enabled: Boolean = true) {
        if (!enabled) return
        scope.launch {
            val notes = listOf(
                ToneSpec(freqHz = 783.99, startSec = 0.00, durationSec = 0.09, volume = 0.20),
                ToneSpec(freqHz = 1046.50, startSec = 0.03, durationSec = 0.11, volume = 0.18)
            )
            playMix(totalDurationSec = 0.16, tones = notes)
        }
    }

    private data class ToneSpec(
        val freqHz: Double,
        val startSec: Double,
        val durationSec: Double,
        val volume: Double
    )

    private suspend fun playMix(totalDurationSec: Double, tones: List<ToneSpec>) {
        var audioTrack: AudioTrack? = null
        try {
            val totalSamples = (SAMPLE_RATE * totalDurationSec).toInt()
            val mixBuffer = DoubleArray(totalSamples)

            for (tone in tones) {
                val startSample = (tone.startSec * SAMPLE_RATE).toInt().coerceAtLeast(0)
                val toneSamples = (tone.durationSec * SAMPLE_RATE).toInt()
                val endSample = min(totalSamples, startSample + toneSamples)
                val attackSamples = (0.012 * SAMPLE_RATE).toInt().coerceAtLeast(1)

                for (i in startSample until endSample) {
                    val localIdx = i - startSample
                    val t = localIdx.toDouble() / SAMPLE_RATE

                    val attackEnv = if (localIdx < attackSamples) {
                        localIdx.toDouble() / attackSamples.toDouble()
                    } else 1.0
                    val decayRate = 4.6 / tone.durationSec
                    val decayEnv = exp(-decayRate * t)
                    val releaseFade = if (endSample - i < 400) {
                        (endSample - i).toDouble() / 400.0
                    } else 1.0
                    val env = attackEnv * decayEnv * releaseFade

                    val phase = 2.0 * PI * tone.freqHz * t
                    val fundamental = sin(phase)
                    val secondHarmonic = 0.22 * sin(2.0 * phase) * exp(-2.5 * t)
                    val thirdWarmth = 0.06 * sin(3.0 * phase) * exp(-5.0 * t)

                    mixBuffer[i] += (fundamental + secondHarmonic + thirdWarmth) * env * tone.volume
                }
            }

            val pcm = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val sample = mixBuffer[i].coerceIn(-0.92, 0.92)
                pcm[i] = (sample * Short.MAX_VALUE).toInt().toShort()
            }

            val byteCount = pcm.size * 2
            audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(byteCount)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack.write(pcm, 0, pcm.size)
            audioTrack.play()
            delay((totalDurationSec * 1000).toLong() + 80L)
        } catch (_: Throwable) {
            // Gracefully ignore audio hardware unavailability
        } finally {
            runCatching {
                audioTrack?.stop()
                audioTrack?.release()
            }
        }
    }
}
