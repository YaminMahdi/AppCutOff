package com.mlab.cutoff.presentation.components

import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView
import androidx.core.view.HapticFeedbackConstantsCompat
import androidx.core.view.ViewCompat

/** Touch feedback, following the phone's own setting. Older Android versions get the closest effect they have. */
class Haptics(private val view: View) {
    /** A button, card or menu item. */
    fun click() = perform(HapticFeedbackConstantsCompat.CONTEXT_CLICK)

    /** Moving between choices, such as tabs. */
    fun tick() = perform(HapticFeedbackConstantsCompat.SEGMENT_TICK)

    fun toggle(on: Boolean) =
        perform(if (on) HapticFeedbackConstantsCompat.TOGGLE_ON else HapticFeedbackConstantsCompat.TOGGLE_OFF)

    /** Something that can't be undone was confirmed. */
    fun confirm() = perform(HapticFeedbackConstantsCompat.CONFIRM)

    private fun perform(constant: Int) {
        ViewCompat.performHapticFeedback(view, constant)
    }
}

@Composable
fun rememberHaptics(): Haptics {
    val view = LocalView.current
    return remember(view) { Haptics(view) }
}
