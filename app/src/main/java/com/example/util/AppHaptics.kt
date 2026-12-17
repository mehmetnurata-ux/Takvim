package com.example.util

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

object AppHaptics {
    /**
     * Sharp, consistent single-mode keyboard tap vibration across the entire app.
     * Uses KEYBOARD_TAP exclusively for a crisp, tactile, uniform feedback.
     */
    fun performClick(view: View?, haptic: HapticFeedback? = null) {
        try {
            if (view != null) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            } else {
                haptic?.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        } catch (_: Exception) {}
    }

    /**
     * Keyboard tap tick for sliders, steppers, or reordering.
     */
    fun performTick(view: View?, haptic: HapticFeedback? = null) {
        try {
            if (view != null) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            } else {
                haptic?.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        } catch (_: Exception) {}
    }

    /**
     * Keyboard tap feedback for long presses.
     */
    fun performLongPress(view: View?, haptic: HapticFeedback? = null) {
        try {
            if (view != null) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            } else {
                haptic?.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        } catch (_: Exception) {}
    }
}
