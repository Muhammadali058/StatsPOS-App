package com.graphees.statspos.presentation.ui.components.barcode

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import androidx.core.content.ContextCompat

private const val BEEP_MS = 150
private const val VIBRATION_MS = 100L

/**
 * Short beep and vibration for a successful scan. The beep uses the notification volume,
 * so it stays quiet when the phone is on silent.
 */
fun playScanFeedback(context: Context) {
    // Feedback is optional: a sound or vibration problem must never block the scan itself
    try {
        val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, ToneGenerator.MAX_VOLUME)
        tone.startTone(ToneGenerator.TONE_PROP_BEEP, BEEP_MS)
        // Released later, because the scanner closes while the beep is still playing
        Handler(Looper.getMainLooper()).postDelayed({ tone.release() }, BEEP_MS + 100L)
    } catch (e: RuntimeException) {
        Log.w("ScanFeedback", "Unable to play beep", e)
    }

    try {
        ContextCompat.getSystemService(context, Vibrator::class.java)
            ?.takeIf { it.hasVibrator() }
            ?.vibrate(
                VibrationEffect.createOneShot(VIBRATION_MS, VibrationEffect.DEFAULT_AMPLITUDE)
            )
    } catch (e: RuntimeException) {
        Log.w("ScanFeedback", "Unable to vibrate", e)
    }
}
