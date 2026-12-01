package com.example.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

fun interface AlignmentHapticPlayer {
  fun playAlignmentCue()
}

/**
 * Plays a single gentle haptic pulse using Android VibratorManager / Vibrator APIs.
 */
class AndroidAlignmentHapticPlayer(context: Context) : AlignmentHapticPlayer {
  private val appContext = context.applicationContext

  private val vibrator: Vibrator? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
      manager?.defaultVibrator
    } else {
      @Suppress("DEPRECATION")
      appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

  override fun playAlignmentCue() {
    val vib = vibrator ?: return
    if (!vib.hasVibrator()) return

    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vib.vibrate(
          VibrationEffect.createOneShot(
            PULSE_DURATION_MS,
            VibrationEffect.DEFAULT_AMPLITUDE,
          ),
        )
      } else {
        @Suppress("DEPRECATION")
        vib.vibrate(PULSE_DURATION_MS)
      }
    }
  }

  companion object {
    private const val PULSE_DURATION_MS = 45L
  }
}
