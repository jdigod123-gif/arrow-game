package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.game.GameThemeId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Zero-asset procedural ambient background music synthesizer.
 * Streams a soothing, theme-adaptive chord pad & gentle melodic motif using AudioTrack.
 */
class AmbientMusicEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050
    private var playbackJob: Job? = null

    @Volatile
    private var musicEnabled: Boolean = true

    @Volatile
    private var appInForeground: Boolean = true

    @Volatile
    private var activeTheme: GameThemeId = GameThemeId.WARM_PAPER

    private enum class Mood {
        WARM_LOFI,
        MIDNIGHT_AMBIENT,
        AURA_DREAM
    }

    private fun moodForTheme(theme: GameThemeId): Mood = when (theme) {
        GameThemeId.WARM_PAPER, GameThemeId.MATCHA_ZEN -> Mood.WARM_LOFI
        GameThemeId.MIDNIGHT_OLED, GameThemeId.CYBER_SUNSET -> Mood.MIDNIGHT_AMBIENT
        GameThemeId.Y2K_AURA -> Mood.AURA_DREAM
    }

    // 4-bar progressions: each chord has 4 warm voicing frequencies (Hz)
    private val warmChords = arrayOf(
        doubleArrayOf(130.81, 196.00, 246.94, 293.66), // Cmaj9
        doubleArrayOf(110.00, 164.81, 196.00, 246.94), // Am9
        doubleArrayOf(87.31, 164.81, 196.00, 220.00),  // Fmaj9
        doubleArrayOf(98.00, 164.81, 196.00, 246.94)   // G6
    )
    private val warmMotif = doubleArrayOf(
        523.25, 659.25, 587.33, 783.99,
        659.25, 523.25, 440.00, 587.33,
        523.25, 659.25, 783.99, 659.25,
        587.33, 493.88, 523.25, 392.00
    )

    private val midnightChords = arrayOf(
        doubleArrayOf(73.42, 146.83, 174.61, 220.00),  // Dm
        doubleArrayOf(116.54, 174.61, 220.00, 261.63), // Bbmaj9
        doubleArrayOf(98.00, 146.83, 174.61, 233.08),  // Gm7
        doubleArrayOf(110.00, 164.81, 196.00, 293.66)  // A7sus4
    )
    private val midnightMotif = doubleArrayOf(
        440.00, 523.25, 587.33, 440.00,
        523.25, 659.25, 587.33, 349.23,
        392.00, 440.00, 523.25, 587.33,
        440.00, 392.00, 329.63, 293.66
    )

    private val auraChords = arrayOf(
        doubleArrayOf(82.41, 164.81, 207.65, 246.94),  // Emaj
        doubleArrayOf(138.59, 164.81, 207.65, 246.94), // C#m7
        doubleArrayOf(110.00, 164.81, 207.65, 246.94), // Amaj9
        doubleArrayOf(123.47, 185.00, 207.65, 246.94)  // B6
    )
    private val auraMotif = doubleArrayOf(
        659.25, 739.99, 830.61, 987.77,
        830.61, 739.99, 659.25, 493.88,
        554.37, 659.25, 739.99, 830.61,
        739.99, 659.25, 493.88, 659.25
    )

    fun setTheme(themeId: GameThemeId) {
        activeTheme = themeId
    }

    fun setEnabled(enabled: Boolean) {
        musicEnabled = enabled
        updatePlaybackState()
    }

    fun setForeground(inForeground: Boolean) {
        appInForeground = inForeground
        updatePlaybackState()
    }

    fun release() {
        playbackJob?.cancel()
        playbackJob = null
    }

    private fun updatePlaybackState() {
        val shouldPlay = musicEnabled && appInForeground
        if (shouldPlay && playbackJob?.isActive != true) {
            startStream()
        } else if (!shouldPlay) {
            playbackJob?.cancel()
            playbackJob = null
        }
    }

    private fun startStream() {
        playbackJob?.cancel()
        playbackJob = scope.launch {
            var track: AudioTrack? = null
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)

                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .setBufferSizeInBytes(minBuf * 2)
                    .build()

                track.play()

                val chunkSamples = 2048
                val buffer = ShortArray(chunkSamples)
                val padPhases = DoubleArray(4)
                var motifPhase = 0.0
                var lfoPhase = 0.0
                var sampleIndex = 0L
                var smoothGain = 0.0
                var lpFilter = 0.0

                // Each bar = 3.2 seconds; each motif pluck step = 0.8 seconds (16 steps = 4 bars)
                val barSamples = (sampleRate * 3.2).toLong()
                val stepSamples = (sampleRate * 0.8).toLong()

                while (isActive && musicEnabled && appInForeground) {
                    val mood = moodForTheme(activeTheme)
                    val chords = when (mood) {
                        Mood.WARM_LOFI -> warmChords
                        Mood.MIDNIGHT_AMBIENT -> midnightChords
                        Mood.AURA_DREAM -> auraChords
                    }
                    val motif = when (mood) {
                        Mood.WARM_LOFI -> warmMotif
                        Mood.MIDNIGHT_AMBIENT -> midnightMotif
                        Mood.AURA_DREAM -> auraMotif
                    }

                    for (i in 0 until chunkSamples) {
                        val barIdx = ((sampleIndex / barSamples) % chords.size).toInt()
                        val chord = chords[barIdx]
                        val barPosSec = (sampleIndex % barSamples).toDouble() / sampleRate
                        // Soft breathing chord pad swell inside each bar
                        val barAttack = (barPosSec / 0.35).coerceAtMost(1.0)
                        val barRelease = ((3.2 - barPosSec) / 0.35).coerceIn(0.25, 1.0)
                        val chordEnv = barAttack * barRelease

                        lfoPhase += 2.0 * PI * 0.22 / sampleRate
                        val shimmer = 0.88 + 0.12 * sin(lfoPhase)

                        var padSum = 0.0
                        for (v in 0 until 4) {
                            padPhases[v] += 2.0 * PI * chord[v] / sampleRate
                            if (padPhases[v] > 2.0 * PI) padPhases[v] -= 2.0 * PI
                            val baseSine = sin(padPhases[v])
                            val softOvertone = when (mood) {
                                Mood.WARM_LOFI -> 0.16 * sin(padPhases[v] * 2.0)
                                Mood.MIDNIGHT_AMBIENT -> 0.10 * sin(padPhases[v] * 3.0)
                                Mood.AURA_DREAM -> 0.20 * sin(padPhases[v] * 2.0)
                            }
                            val voiceWeight = if (v == 0) 0.36 else 0.22
                            padSum += (baseSine + softOvertone) * voiceWeight
                        }

                        // Gentle felt-kalimba / glass bell melody pluck on beat steps
                        val stepIdx = ((sampleIndex / stepSamples) % motif.size).toInt()
                        val stepTimeSec = (sampleIndex % stepSamples).toDouble() / sampleRate
                        val playStep = stepIdx % 2 == 0 || stepIdx == 3 || stepIdx == 11
                        val noteFreq = motif[stepIdx]
                        motifPhase += 2.0 * PI * noteFreq / sampleRate
                        if (motifPhase > 2.0 * PI) motifPhase -= 2.0 * PI

                        val pluck = if (playStep) {
                            val pAtt = (stepTimeSec / 0.015).coerceAtMost(1.0)
                            val pDec = exp(-stepTimeSec * 4.8)
                            pAtt * pDec * (0.78 * sin(motifPhase) + 0.22 * sin(motifPhase * 2.0)) * 0.24
                        } else {
                            0.0
                        }

                        val raw = padSum * chordEnv * shimmer * 0.58 + pluck
                        // Gentle warm 1-pole low-pass filter for silky cozy tone
                        val lpCoeff = when (mood) {
                            Mood.WARM_LOFI -> 0.18
                            Mood.MIDNIGHT_AMBIENT -> 0.14
                            Mood.AURA_DREAM -> 0.25
                        }
                        lpFilter += lpCoeff * (raw - lpFilter)

                        // Smooth fade-in to avoid clicks
                        smoothGain += (0.20 - smoothGain) * 0.0005
                        val out = (lpFilter * smoothGain).coerceIn(-1.0, 1.0)
                        buffer[i] = (out * Short.MAX_VALUE).toInt().toShort()
                        sampleIndex++
                    }

                    track.write(buffer, 0, buffer.size)
                }
            } catch (_: Throwable) {
                // Safe no-op in headless/test environments without audio output
            } finally {
                runCatching {
                    track?.pause()
                    track?.flush()
                    track?.stop()
                    track?.release()
                }
            }
        }
    }
}
