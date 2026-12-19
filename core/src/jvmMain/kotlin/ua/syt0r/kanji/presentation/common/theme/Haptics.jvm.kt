package ua.syt0r.kanji.presentation.common.theme

import androidx.compose.runtime.Composable

@Composable
actual fun rememberPlatformAppHapticFeedback(enabled: Boolean): AppHapticFeedback =
    NoOpAppHapticFeedback
