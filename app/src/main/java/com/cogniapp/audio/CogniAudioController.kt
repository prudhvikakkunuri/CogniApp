package com.cogniapp.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlin.concurrent.thread

/**
 * Controller providing gentle tactile haptic feedback and pleasant confirmation chimes for CogniApp.
 */
class CogniAudioController(private val context: Context) {

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    /**
     * Plays a gentle, pleasant confirmation chime when an answer matches.
     */
    fun playMatchedChime(hapticsAndSoundEnabled: Boolean) {
        if (!hapticsAndSoundEnabled) return

        triggerGentleHaptic()

        thread(name = "CogniChimeThread", isDaemon = true) {
            try {
                val sampleRate = 22050
                val durationMs = 260
                val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
                val buffer = ShortArray(numSamples)

                // Gentle two-tone chord (C5 523Hz + G5 784Hz) with soft exponential decay
                val f1 = 523.25
                val f2 = 783.99
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val decay = kotlin.math.exp(-10.0 * t)
                    val wave = (0.6 * kotlin.math.sin(2.0 * Math.PI * f1 * t) +
                            0.4 * kotlin.math.sin(2.0 * Math.PI * f2 * t)) * decay
                    val sample = (wave * 0.20 * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    buffer[i] = sample.toShort()
                }

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.play()
                Thread.sleep(durationMs.toLong() + 50L)
                track.stop()
                track.release()
            } catch (_: Exception) {}
        }
    }

    /**
     * Triggers a subtle tactile haptic tap on devices supporting vibration.
     */
    fun triggerGentleHaptic() {
        try {
            vibrator?.let { vib ->
                if (vib.hasVibrator()) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        vib.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
                    } else {
                        @Suppress("DEPRECATION")
                        vib.vibrate(35L)
                    }
                }
            }
        } catch (_: Exception) {}
    }

    /**
     * Releases audio controller resources cleanly on activity destroy.
     */
    fun release() {
        // No persistent background players to release
    }
}
