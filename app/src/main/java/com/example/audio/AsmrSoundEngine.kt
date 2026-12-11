package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Zero-asset procedural ASMR synthesizer powered by Android AudioTrack.
 * Generates crisp wooden marimba whoosh-pops on a C-major pentatonic scale,
 * muted collision thuds, crystalline hint chimes, and warm victory arpeggios.
 */
class AsmrSoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 44100

    @Volatile
    var isEnabled: Boolean = true

    // Two octaves of C Major Pentatonic for ascending Flow Combo feedback
    private val pentatonicHz = doubleArrayOf(
        523.25, // C5
        587.33, // D5
        659.25, // E5
        783.99, // G5
        880.00, // A5
        1046.50, // C6
        1174.66, // D6
        1318.51, // E6
        1567.98, // G6
        1760.00  // A6
    )

    fun playSlidePop(comboIndex: Int) {
        if (!isEnabled) return
        val noteIndex = comboIndex.coerceIn(0, pentatonicHz.lastIndex)
        val freq = pentatonicHz[noteIndex]
        scope.launch {
            val pcm = synthesizeMarimbaWhoosh(freq)
            playPcmBuffer(pcm)
        }
    }

    fun playBlockedThud() {
        if (!isEnabled) return
        scope.launch {
            val pcm = synthesizeBlockedThud()
            playPcmBuffer(pcm)
        }
    }

    fun playHintChime() {
        if (!isEnabled) return
        scope.launch {
            val pcm = synthesizeHintChime()
            playPcmBuffer(pcm)
        }
    }

    fun playShuffleSweep() {
        if (!isEnabled) return
        scope.launch {
            val pcm = synthesizeShuffleSweep()
            playPcmBuffer(pcm)
        }
    }

    fun playLevelComplete() {
        if (!isEnabled) return
        scope.launch {
            val pcm = synthesizeVictoryArpeggio()
            playPcmBuffer(pcm)
        }
    }

    fun playCoinSparkle() {
        if (!isEnabled) return
        scope.launch {
            val pcm = synthesizeCoinSparkle()
            playPcmBuffer(pcm)
        }
    }

    private fun synthesizeMarimbaWhoosh(freq: Double): ShortArray {
        val durationSec = 0.20
        val count = (sampleRate * durationSec).toInt()
        val samples = ShortArray(count)
        val rng = Random(freq.toInt())
        var smoothNoise = 0.0

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            // Fast 3ms attack to avoid any click, smooth exponential marimba decay
            val attack = (t / 0.0035).coerceAtMost(1.0)
            val bodyEnv = exp(-t * 19.0)
            val knockEnv = exp(-t * 85.0)
            val whooshEnv = exp(-((t - 0.045) * (t - 0.045)) / 0.0018)

            // Warm marimba fundamental + gentle octave + wooden mallet transient
            val fundamental = sin(2.0 * PI * freq * t)
            val overtone = 0.24 * sin(2.0 * PI * (freq * 2.0) * t)
            val woodenKnock = 0.18 * sin(2.0 * PI * (freq * 3.98) * t) * knockEnv

            // Soft low-pass filtered breathy whoosh
            val rawNoise = rng.nextDouble() * 2.0 - 1.0
            smoothNoise = smoothNoise * 0.82 + rawNoise * 0.18
            val whoosh = smoothNoise * 0.16 * whooshEnv

            val mixed = attack * ((fundamental + overtone) * bodyEnv * 0.62 + woodenKnock + whoosh)
            samples[i] = (mixed.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.72).toInt().toShort()
        }
        return samples
    }

    private fun synthesizeBlockedThud(): ShortArray {
        val durationSec = 0.17
        val count = (sampleRate * durationSec).toInt()
        val samples = ShortArray(count)
        var phase = 0.0

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val attack = (t / 0.002).coerceAtMost(1.0)
            val env = exp(-t * 24.0)
            // Pitch drops quickly for tactile muted thud
            val instantFreq = 148.0 * exp(-t * 9.5) + 46.0
            phase += 2.0 * PI * instantFreq / sampleRate

            // Subtle double rattle pulse
            val rattle = if (t in 0.035..0.055 || t in 0.075..0.095) {
                0.22 * sin(2.0 * PI * 210.0 * t) * exp(-t * 16.0)
            } else {
                0.0
            }
            val tone = sin(phase) * env * 0.78 + 0.20 * sin(phase * 1.5) * env + rattle
            samples[i] = (attack * tone).coerceIn(-1.0, 1.0).times(Short.MAX_VALUE * 0.75).toInt().toShort()
        }
        return samples
    }

    private fun synthesizeHintChime(): ShortArray {
        val durationSec = 0.34
        val count = (sampleRate * durationSec).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val attack = (t / 0.005).coerceAtMost(1.0)
            val env1 = exp(-t * 10.5)
            val env2 = exp(-t * 14.0)
            val bell = 0.55 * sin(2.0 * PI * 1318.51 * t) * env1 +
                0.32 * sin(2.0 * PI * 1975.53 * t) * env2 +
                0.15 * sin(2.0 * PI * 2637.02 * t) * exp(-t * 22.0)
            samples[i] = (attack * bell).coerceIn(-1.0, 1.0).times(Short.MAX_VALUE * 0.58).toInt().toShort()
        }
        return samples
    }

    private fun synthesizeShuffleSweep(): ShortArray {
        val notes = doubleArrayOf(587.33, 783.99, 1046.50)
        val durationSec = 0.28
        val count = (sampleRate * durationSec).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var acc = 0.0
            for (n in notes.indices) {
                val nt = t - n * 0.055
                if (nt >= 0.0) {
                    val att = (nt / 0.004).coerceAtMost(1.0)
                    acc += att * sin(2.0 * PI * notes[n] * nt) * exp(-nt * 20.0) * 0.45
                }
            }
            samples[i] = acc.coerceIn(-1.0, 1.0).times(Short.MAX_VALUE * 0.65).toInt().toShort()
        }
        return samples
    }

    private fun synthesizeVictoryArpeggio(): ShortArray {
        val chord = doubleArrayOf(523.25, 659.25, 783.99, 987.77, 1174.66, 1567.98)
        val durationSec = 0.78
        val count = (sampleRate * durationSec).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var acc = 0.0
            for (n in chord.indices) {
                val nt = t - n * 0.068
                if (nt >= 0.0) {
                    val att = (nt / 0.005).coerceAtMost(1.0)
                    val env = exp(-nt * 6.5)
                    acc += att * env * (
                        0.68 * sin(2.0 * PI * chord[n] * nt) +
                            0.20 * sin(2.0 * PI * chord[n] * 2.0 * nt) * exp(-nt * 12.0)
                        ) * 0.34
                }
            }
            samples[i] = acc.coerceIn(-1.0, 1.0).times(Short.MAX_VALUE * 0.72).toInt().toShort()
        }
        return samples
    }

    private fun synthesizeCoinSparkle(): ShortArray {
        val notes = doubleArrayOf(987.77, 1318.51)
        val durationSec = 0.24
        val count = (sampleRate * durationSec).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var acc = 0.0
            for (n in notes.indices) {
                val nt = t - n * 0.06
                if (nt >= 0.0) {
                    val att = (nt / 0.003).coerceAtMost(1.0)
                    acc += att * sin(2.0 * PI * notes[n] * nt) * exp(-nt * 18.0) * 0.50
                }
            }
            samples[i] = acc.coerceIn(-1.0, 1.0).times(Short.MAX_VALUE * 0.65).toInt().toShort()
        }
        return samples
    }

    private fun playPcmBuffer(pcm: ShortArray) {
        try {
            val byteSize = pcm.size * 2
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
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(byteSize)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()

            val durationMs = (pcm.size * 1000L) / sampleRate + 60L
            Thread.sleep(durationMs)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Safely ignore on devices/headless test environments without audio hardware
        }
    }
}
