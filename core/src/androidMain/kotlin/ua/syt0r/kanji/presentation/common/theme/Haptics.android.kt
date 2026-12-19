package ua.syt0r.kanji.presentation.common.theme

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView

@Composable
actual fun rememberPlatformAppHapticFeedback(enabled: Boolean): AppHapticFeedback {
    if (!enabled) return NoOpAppHapticFeedback
    val hapticFeedback = LocalHapticFeedback.current
    val view = LocalView.current
    return remember(hapticFeedback, view) {
        AndroidAppHapticFeedback(
            hapticFeedback = hapticFeedback,
            view = view
        )
    }
}

private class AndroidAppHapticFeedback(
    private val hapticFeedback: HapticFeedback,
    private val view: View
) : AppHapticFeedback {

    override fun perform(type: AppHapticType) {
        when (type) {
            AppHapticType.Tick -> {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }

            AppHapticType.Confirm -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                } else {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }

            AppHapticType.Reject -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    view.performHapticFeedback(HapticFeedbackConstants.REJECT)
                } else {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AndroidAppHapticFeedback) return false
        return hapticFeedback === other.hapticFeedback && view === other.view
    }

    override fun hashCode(): Int {
        return 31 * hapticFeedback.hashCode() + view.hashCode()
    }
}
