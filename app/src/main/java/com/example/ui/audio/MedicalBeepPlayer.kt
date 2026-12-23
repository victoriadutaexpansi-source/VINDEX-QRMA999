package com.example.ui.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Generates clean, low-latency medical monitor "tit..tit..tit" tones using PCM AudioTrack
 * with smooth fade-in/fade-out envelopes to eliminate clicking artifacts.
 */
class MedicalBeepPlayer {
    private val sampleRate = 22_050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val scanBeepSamples: ShortArray = buildTone(
        frequencyHz = 1046.5, // C6 clinical pulse beep
        durationMs = 85,
        volume = 0.28,
    )

    private val organBeepSamples: ShortArray = buildTone(
        frequencyHz = 1318.5, // E6 lock-on organ beep
        durationMs = 70,
        volume = 0.26,
    )

    private val completeChimeSamples: ShortArray = concat(
        buildTone(frequencyHz = 1046.5, durationMs = 95, volume = 0.28),
        ShortArray((sampleRate * 0.045).toInt()),
        buildTone(frequencyHz = 1568.0, durationMs = 150, volume = 0.30),
    )

    fun playScanBeep() {
        playSamples(scanBeepSamples)
    }

    fun playOrganBeep() {
        playSamples(organBeepSamples)
    }

    fun playCompleteChime() {
        playSamples(completeChimeSamples)
    }

    fun release() {
        scope.cancel()
    }

    private fun playSamples(samples: ShortArray) {
        scope.launch {
            var track: AudioTrack? = null
            try {
                val byteSize = samples.size * 2
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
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
                    .setBufferSizeInBytes(byteSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                val waitMs = ((samples.size.toDouble() / sampleRate) * 1000.0).toLong() + 60L
                delay(waitMs)
            } catch (_: Throwable) {
                // Safely ignore audio failures on restricted or muted environments
            } finally {
                runCatching {
                    track?.stop()
                    track?.release()
                }
            }
        }
    }

    private fun buildTone(
        frequencyHz: Double,
        durationMs: Int,
        volume: Double,
    ): ShortArray {
        val count = ((sampleRate * durationMs) / 1000.0).toInt().coerceAtLeast(1)
        val fadeSamples = (sampleRate * 0.008).toInt().coerceAtMost(count / 4)
        val out = ShortArray(count)
        for (i in 0 until count) {
            val env = when {
                fadeSamples > 0 && i < fadeSamples -> i.toDouble() / fadeSamples
                fadeSamples > 0 && i >= count - fadeSamples -> (count - 1 - i).toDouble() / fadeSamples
                else -> 1.0
            }
            val wave = sin(2.0 * PI * frequencyHz * i / sampleRate)
            out[i] = (wave * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return out
    }

    private fun concat(vararg arrays: ShortArray): ShortArray {
        val total = arrays.sumOf { it.size }
        val result = ShortArray(total)
        var offset = 0
        for (arr in arrays) {
            arr.copyInto(result, offset)
            offset += arr.size
        }
        return result
    }
}
