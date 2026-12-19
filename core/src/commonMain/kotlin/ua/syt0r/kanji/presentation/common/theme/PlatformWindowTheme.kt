package ua.syt0r.kanji.presentation.common.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
expect fun PlatformWindowThemeEffect(
    isDarkTheme: Boolean,
    surfaceColor: Color,
    onSurfaceColor: Color
)
