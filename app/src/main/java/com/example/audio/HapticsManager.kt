package com.example.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class HapticsManager(context: Context) {

    private val vibrator: Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (_: Throwable) {
        null
    }

    @Volatile
    var isEnabled: Boolean = true

    fun tapPop(isStreak: Boolean) {
        if (!isEnabled) return
        if (isStreak) {
            vibrateWaveform(longArrayOf(0, 14, 28, 18), intArrayOf(0, 120, 0, 180))
        } else {
            vibrateOneShot(14L, 95)
        }
    }

    fun blockedRattle() {
        if (!isEnabled) return
        vibrateWaveform(longArrayOf(0, 26, 26, 36), intArrayOf(0, 200, 0, 240))
    }

    fun hintPulse() {
        if (!isEnabled) return
        vibrateOneShot(18L, 110)
    }

    fun levelComplete() {
        if (!isEnabled) return
        vibrateWaveform(longArrayOf(0, 20, 40, 24, 40, 42), intArrayOf(0, 110, 0, 155, 0, 220))
    }

    private fun vibrateOneShot(durationMs: Long, amplitude: Int) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(durationMs)
            }
        } catch (_: Throwable) {
            // Safe no-op if emulator lacks vibrator
        }
    }

    private fun vibrateWaveform(timings: LongArray, amplitudes: IntArray) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(timings, -1)
            }
        } catch (_: Throwable) {
            // Safe no-op if emulator lacks vibrator
        }
    }
}
