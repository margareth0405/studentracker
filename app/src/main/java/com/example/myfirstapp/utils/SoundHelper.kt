package com.example.myfirstapp.utils

import android.content.Context
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator

object SoundHelper {

    fun playAlert(context: Context) {

        // 🔊 PLAY SOUND
        val mediaPlayer = MediaPlayer.create(
            context,
            android.provider.Settings.System.DEFAULT_NOTIFICATION_URI
        )

        mediaPlayer.start()

        mediaPlayer.setOnCompletionListener {
            it.release()
        }

        // 📳 GET VIBRATOR (FIXED)
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

        // 📳 VIBRATION PATTERN
        val pattern = longArrayOf(0, 300, 200, 300)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createWaveform(pattern, -1)
            )
        } else {
            vibrator.vibrate(pattern, -1)
        }
    }
}