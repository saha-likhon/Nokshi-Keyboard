package com.likhon.nokshikeyboard.ui

import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import com.likhon.nokshikeyboard.core.model.KeyStyle
import com.likhon.nokshikeyboard.core.settings.HapticLevel
import com.likhon.nokshikeyboard.core.settings.KeyboardSettings
import com.likhon.nokshikeyboard.core.settings.SoundPack

/**
 * Vibration and click sounds for key presses, following the user's settings and the phone's:
 * - "Phone default" vibration uses the system keyboard haptic first, with a short motor
 *   pulse as a stand-in when the phone doesn't act on it; custom strengths (Light, Medium,
 *   Strong) vibrate whatever the phone's touch-feedback setting says.
 * - Sounds play only in normal ringer mode and when Do Not Disturb isn't silencing things.
 * - Space, Enter and Backspace sound (and feel) slightly different from letters.
 */
class KeyFeedback(context: Context, private val settings: () -> KeyboardSettings) {

    private val appContext = context.applicationContext
    private val audio = context.getSystemService(AudioManager::class.java)
    private val notifications = context.getSystemService(NotificationManager::class.java)
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Vibrator::class.java)
    }

    fun keyDown(view: View, style: KeyStyle) {
        val extra = if (style == KeyStyle.CHARACTER) 0L else 3L
        haptic(view, HapticFeedbackConstants.KEYBOARD_TAP, extra)
        sound(style)
    }

    /**
     * One cursor or selection step: trackpad, space-bar and backspace swipes, Enter slide.
     * Uses Android's text-cursor haptic, a crisp light tick (CLOCK_TICK is barely felt on Pixels).
     */
    fun tick(view: View) = haptic(
        view,
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) HapticFeedbackConstants.TEXT_HANDLE_MOVE else HapticFeedbackConstants.CLOCK_TICK,
        -2,
    )

    fun longPress(view: View) = haptic(view, HapticFeedbackConstants.LONG_PRESS, 10)

    private fun haptic(view: View, systemConstant: Int, extraMillis: Long) {
        val level = settings().haptics
        when (level) {
            HapticLevel.OFF -> Unit
            HapticLevel.SYSTEM -> {
                // Some phones (Xiaomi / HyperOS, for one) don't act on the keyboard haptic types even
                // with touch feedback on; then a short motor pulse stands in for it. The pulse goes
                // out unlabelled, so it is felt even when the phone's own touch-feedback switch is
                // off — a vibration labelled for touch would be filtered out by that switch, and
                // the keyboard's vibration setting, not the phone's switch, decides here.
                if (!view.performHapticFeedback(systemConstant)) pulse(HapticLevel.MEDIUM, extraMillis)
            }
            // Light, Medium, Strong: the user picked a strength in Nokshi, so it vibrates even when the
            // phone's own touch-feedback switch is off or missing (some phones hide it).
            else -> pulse(level, extraMillis)
        }
    }

    /** A short pulse from the vibration motor, unlabelled so the phone's touch-feedback switch doesn't filter it out. */
    private fun pulse(level: HapticLevel, extraMillis: Long) {
        val v = vibrator?.takeIf { it.hasVibrator() } ?: return
        val ms = (level.millis + extraMillis).coerceAtLeast(4)
        val amplitude = if (v.hasAmplitudeControl()) level.amplitude else VibrationEffect.DEFAULT_AMPLITUDE
        v.vibrate(VibrationEffect.createOneShot(ms, amplitude))
    }

    private fun sound(style: KeyStyle) {
        val s = settings()
        if (!s.keySound || s.soundVolume <= 0f) return
        val a = audio ?: return
        if (a.ringerMode != AudioManager.RINGER_MODE_NORMAL) return
        if (notifications != null && notifications.currentInterruptionFilter > NotificationManager.INTERRUPTION_FILTER_ALL) return
        if (s.soundPack != SoundPack.SYSTEM) {
            val kind = when (style) {
                KeyStyle.DELETE -> SoundPackPlayer.Kind.DELETE
                KeyStyle.SPACE -> SoundPackPlayer.Kind.SPACE
                KeyStyle.ENTER, KeyStyle.ENTER_ACTION -> SoundPackPlayer.Kind.ENTER
                else -> SoundPackPlayer.Kind.STANDARD
            }
            packs.play(s.soundPack, kind, s.soundVolume)
            return
        }
        val effect = when (style) {
            KeyStyle.DELETE -> AudioManager.FX_KEYPRESS_DELETE
            KeyStyle.SPACE -> AudioManager.FX_KEYPRESS_SPACEBAR
            KeyStyle.ENTER, KeyStyle.ENTER_ACTION -> AudioManager.FX_KEYPRESS_RETURN
            else -> AudioManager.FX_KEYPRESS_STANDARD
        }
        a.playSoundEffect(effect, s.soundVolume)
    }

    /** Nokshi's own sound packs (made on first use). */
    private val packs by lazy { SoundPackPlayer(appContext) }

    /** Gets the chosen pack ready, so the first key press already sounds. */
    fun prepareSounds() {
        val s = settings()
        if (s.keySound && s.soundPack != SoundPack.SYSTEM) packs.prepare(s.soundPack)
    }
}
