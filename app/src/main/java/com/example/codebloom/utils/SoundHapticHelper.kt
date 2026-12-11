package com.example.codebloom.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.codebloom.R
import com.example.codebloom.data.prefs.SessionManager

/** Small game sound and haptic helper. Both effects follow the user's profile toggle. */
class SoundHapticHelper(context: Context) {
    private val appContext = context.applicationContext
    private val session = SessionManager(appContext)
    private var released = false
    private val soundPool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val sounds = listOf(
        soundPool.load(appContext, R.raw.sfx_correct, 1),
        soundPool.load(appContext, R.raw.sfx_wrong, 1),
        soundPool.load(appContext, R.raw.sfx_victory, 1),
        soundPool.load(appContext, R.raw.sfx_collapse, 1)
    )

    fun playCorrect() = play(sounds[0], 45L)
    fun playWrong() = play(sounds[1], 140L)
    fun playVictory() = play(sounds[2], 90L)
    fun playCollapse() = play(sounds[3], 260L)

    private fun play(soundId: Int, vibrationMs: Long) {
        if (released || !session.isSoundHapticEnabled()) return
        soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
        vibrate(vibrationMs)
    }

    @Suppress("DEPRECATION")
    private fun vibrate(durationMs: Long) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return
        if (!vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            vibrator.vibrate(durationMs)
        }
    }

    fun release() {
        if (!released) {
            released = true
            soundPool.release()
        }
    }
}
