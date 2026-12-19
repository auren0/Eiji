package ua.syt0r.kanji.presentation.common.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

@Composable
actual fun rememberPlatformAppHapticFeedback(enabled: Boolean): AppHapticFeedback {
    if (!enabled) return NoOpAppHapticFeedback
    val hapticFeedback = LocalHapticFeedback.current
    return remember(hapticFeedback) {
        object : AppHapticFeedback {
            override fun perform(type: AppHapticType) {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }
}
