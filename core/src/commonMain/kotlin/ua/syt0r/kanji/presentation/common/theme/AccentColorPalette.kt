package ua.syt0r.kanji.presentation.common.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import ua.syt0r.kanji.core.user_data.preferences.PreferencesAccentColor
import kotlin.math.abs
import kotlin.math.roundToInt

val DefaultFallbackAccentColor = Color(0xFFD9624C)

fun PreferencesAccentColor.presetColorOrNull(): Color? = when (this) {
    PreferencesAccentColor.System -> null
    PreferencesAccentColor.Coral -> Color(0xFFD9624C)
    PreferencesAccentColor.Crimson -> Color(0xFFFF5555)
    PreferencesAccentColor.Blue -> Color(0xFF2563EB)
    PreferencesAccentColor.Indigo -> Color(0xFF4F46E5)
    PreferencesAccentColor.Teal -> Color(0xFF0D9488)
    PreferencesAccentColor.Green -> Color(0xFF16A34A)
    PreferencesAccentColor.Amber -> Color(0xFFD97706)
    PreferencesAccentColor.Purple -> Color(0xFF9333EA)
    PreferencesAccentColor.Custom -> null
}

fun parseHexColorOrNull(hex: String): Color? {
    val clean = hex.trim().removePrefix("#")
    if (clean.length != 6) return null
    val rgb = clean.toLongOrNull(16) ?: return null
    val r = ((rgb shr 16) and 0xFF).toInt()
    val g = ((rgb shr 8) and 0xFF).toInt()
    val b = (rgb and 0xFF).toInt()
    return Color(r, g, b)
}

fun Color.toHexRgb(): String {
    val r = (red * 255f).roundToInt().coerceIn(0, 255)
    val g = (green * 255f).roundToInt().coerceIn(0, 255)
    val b = (blue * 255f).roundToInt().coerceIn(0, 255)
    fun Int.hex2(): String = toString(16).uppercase().padStart(2, '0')
    return "#${r.hex2()}${g.hex2()}${b.hex2()}"
}

data class HslColor(
    val hue: Float,        // 0..360
    val saturation: Float, // 0..1
    val lightness: Float   // 0..1
)

fun Color.toHsl(): HslColor {
    val r = red
    val g = green
    val b = blue
    val maxVal = maxOf(r, g, b)
    val minVal = minOf(r, g, b)
    val delta = maxVal - minVal
    val l = (maxVal + minVal) / 2f

    val s = if (delta == 0f) 0f else delta / (1f - abs(2f * l - 1f))
    val h = when {
        delta == 0f -> 0f
        maxVal == r -> 60f * (((g - b) / delta) % 6f)
        maxVal == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
    }.let { if (it < 0f) it + 360f else it }

    return HslColor(h, s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))
}

fun hslToColor(hue: Float, saturation: Float, lightness: Float): Color {
    val h = ((hue % 360f) + 360f) % 360f
    val s = saturation.coerceIn(0f, 1f)
    val l = lightness.coerceIn(0f, 1f)

    val c = (1f - abs(2f * l - 1f)) * s
    val x = c * (1f - abs((h / 60f) % 2f - 1f))
    val m = l - c / 2f

    val (r1, g1, b1) = when {
        h < 60f -> Triple(c, x, 0f)
        h < 120f -> Triple(x, c, 0f)
        h < 180f -> Triple(0f, c, x)
        h < 240f -> Triple(0f, x, c)
        h < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }

    return Color(
        red = (r1 + m).coerceIn(0f, 1f),
        green = (g1 + m).coerceIn(0f, 1f),
        blue = (b1 + m).coerceIn(0f, 1f)
    )
}

private fun Color.readableOnColor(): Color {
    return if (luminance() > 0.45f) Color(0xFF141414) else Color(0xFFFCFCFC)
}

fun ColorScheme.toOledColorScheme(): ColorScheme = copy(
    background = Color.Black,
    onBackground = Color(0xFFF5F5F5),
    surface = Color.Black,
    onSurface = Color(0xFFF5F5F5),
    surfaceDim = Color(0xFF080808),
    surfaceBright = Color(0xFF1A1A1A),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0A0A0A),
    surfaceContainer = Color(0xFF101010),
    surfaceContainerHigh = Color(0xFF161616),
    surfaceContainerHighest = Color(0xFF1C1C1C),
    surfaceVariant = Color(0xFF141414),
    onSurfaceVariant = Color(0xFFB8B8B8),
    outline = Color(0xFF6E6E6E),
    outlineVariant = Color(0xFF262626),
    surfaceTint = Color.Transparent
)

fun buildAccentColorScheme(
    seed: Color,
    isDark: Boolean,
    isOled: Boolean
): ColorScheme {
    val hsl = seed.toHsl()
    val chroma = maxOf(seed.red, seed.green, seed.blue) - minOf(seed.red, seed.green, seed.blue)
    val isNeutral = hsl.saturation < 0.08f || chroma < 0.06f

    val scheme = if (isNeutral) {
        if (!isDark) {
            val primaryLightness = hsl.lightness.coerceIn(0.30f, 0.44f)
            val primary = hslToColor(0f, 0f, primaryLightness)
            val primaryContainer = hslToColor(0f, 0f, 0.89f)
            val onPrimaryContainer = hslToColor(0f, 0f, 0.14f)
            val secondary = hslToColor(0f, 0f, 0.42f)
            val secondaryContainer = hslToColor(0f, 0f, 0.91f)
            val onSecondaryContainer = hslToColor(0f, 0f, 0.18f)
            val tertiary = hslToColor(0f, 0f, 0.36f)
            val tertiaryContainer = hslToColor(0f, 0f, 0.87f)
            val onTertiaryContainer = hslToColor(0f, 0f, 0.15f)
            val inversePrimary = hslToColor(0f, 0f, 0.78f)

            lightColorScheme(
                primary = primary,
                onPrimary = primary.readableOnColor(),
                primaryContainer = primaryContainer,
                onPrimaryContainer = onPrimaryContainer,
                secondary = secondary,
                onSecondary = secondary.readableOnColor(),
                secondaryContainer = secondaryContainer,
                onSecondaryContainer = onSecondaryContainer,
                tertiary = tertiary,
                onTertiary = tertiary.readableOnColor(),
                tertiaryContainer = tertiaryContainer,
                onTertiaryContainer = onTertiaryContainer,
                error = md_theme_light_error,
                errorContainer = md_theme_light_errorContainer,
                onError = md_theme_light_onError,
                onErrorContainer = md_theme_light_onErrorContainer,
                background = md_theme_light_background,
                onBackground = md_theme_light_onBackground,
                surface = md_theme_light_surface,
                onSurface = md_theme_light_onSurface,
                surfaceVariant = md_theme_light_surfaceVariant,
                onSurfaceVariant = md_theme_light_onSurfaceVariant,
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFF5F6F7),
                surfaceContainer = Color(0xFFF0F1F3),
                surfaceContainerHigh = Color(0xFFE9EBEE),
                surfaceContainerHighest = md_theme_light_surfaceVariant,
                surfaceDim = lightSurfaceDim,
                outline = Color(0xFF76767A),
                outlineVariant = md_theme_light_outline_variant,
                inverseOnSurface = Color(0xFFF4F4F6),
                inverseSurface = Color(0xFF2C2C2E),
                inversePrimary = inversePrimary,
            )
        } else {
            val primaryLightness = hsl.lightness.coerceIn(0.68f, 0.80f)
            val primary = hslToColor(0f, 0f, primaryLightness)
            val primaryContainer = hslToColor(0f, 0f, 0.24f)
            val onPrimaryContainer = hslToColor(0f, 0f, 0.93f)
            val secondary = hslToColor(0f, 0f, 0.68f)
            val secondaryContainer = hslToColor(0f, 0f, 0.22f)
            val onSecondaryContainer = hslToColor(0f, 0f, 0.90f)
            val tertiary = hslToColor(0f, 0f, 0.74f)
            val tertiaryContainer = hslToColor(0f, 0f, 0.26f)
            val onTertiaryContainer = hslToColor(0f, 0f, 0.92f)
            val inversePrimary = hslToColor(0f, 0f, 0.36f)

            darkColorScheme(
                primary = primary,
                onPrimary = primary.readableOnColor(),
                primaryContainer = primaryContainer,
                onPrimaryContainer = onPrimaryContainer,
                secondary = secondary,
                onSecondary = secondary.readableOnColor(),
                secondaryContainer = secondaryContainer,
                onSecondaryContainer = onSecondaryContainer,
                tertiary = tertiary,
                onTertiary = tertiary.readableOnColor(),
                tertiaryContainer = tertiaryContainer,
                onTertiaryContainer = onTertiaryContainer,
                error = md_theme_dark_error,
                errorContainer = md_theme_dark_errorContainer,
                onError = md_theme_dark_onError,
                onErrorContainer = md_theme_dark_onErrorContainer,
                background = Color(0xFF161618),
                onBackground = Color(0xFFECECED),
                surface = Color(0xFF161618),
                surfaceDim = Color(0xFF1C1C1F),
                onSurface = Color(0xFFFCFCFC),
                surfaceVariant = Color(0xFF28282C),
                surfaceContainerLowest = Color(0xFF111113),
                surfaceContainerLow = Color(0xFF1B1B1E),
                surfaceContainer = Color(0xFF1F1F23),
                surfaceContainerHigh = Color(0xFF252529),
                surfaceContainerHighest = Color(0xFF2B2B30),
                onSurfaceVariant = Color(0xFFC8C8CC),
                outline = Color(0xFF8E8E93),
                outlineVariant = Color(0xFF38383D),
                inverseOnSurface = Color(0xFF161618),
                inverseSurface = Color(0xFFECECED),
                inversePrimary = inversePrimary,
            )
        }
    } else if (!isDark) {
        val baseSat = hsl.saturation.coerceIn(0.08f, 0.90f)
        val primary = hslToColor(hsl.hue, baseSat, hsl.lightness.coerceIn(0.36f, 0.50f))
        val primaryContainer = hslToColor(hsl.hue, (baseSat * 0.75f).coerceIn(0.08f, 0.75f), 0.90f)
        val onPrimaryContainer = hslToColor(hsl.hue, baseSat.coerceIn(0.10f, 0.85f), 0.18f)
        val secondary = hslToColor(hsl.hue, (baseSat * 0.45f).coerceIn(0.06f, 0.50f), 0.44f)
        val secondaryContainer = hslToColor(hsl.hue, (baseSat * 0.40f).coerceIn(0.06f, 0.45f), 0.91f)
        val onSecondaryContainer = hslToColor(hsl.hue, (baseSat * 0.50f).coerceIn(0.08f, 0.55f), 0.18f)
        val tertiary = hslToColor(hsl.hue + 35f, (baseSat * 0.65f).coerceIn(0.08f, 0.70f), 0.44f)
        val tertiaryContainer = hslToColor(hsl.hue + 35f, (baseSat * 0.55f).coerceIn(0.06f, 0.60f), 0.91f)
        val onTertiaryContainer = hslToColor(hsl.hue + 35f, (baseSat * 0.65f).coerceIn(0.08f, 0.70f), 0.18f)
        val inversePrimary = hslToColor(hsl.hue, baseSat.coerceIn(0.08f, 0.80f), 0.78f)

        lightColorScheme(
            primary = primary,
            onPrimary = primary.readableOnColor(),
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = secondary.readableOnColor(),
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = tertiary,
            onTertiary = tertiary.readableOnColor(),
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = onTertiaryContainer,
            error = md_theme_light_error,
            errorContainer = md_theme_light_errorContainer,
            onError = md_theme_light_onError,
            onErrorContainer = md_theme_light_onErrorContainer,
            background = md_theme_light_background,
            onBackground = md_theme_light_onBackground,
            surface = md_theme_light_surface,
            onSurface = md_theme_light_onSurface,
            surfaceVariant = md_theme_light_surfaceVariant,
            onSurfaceVariant = md_theme_light_onSurfaceVariant,
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF5F6F7),
            surfaceContainer = Color(0xFFF0F1F3),
            surfaceContainerHigh = Color(0xFFE9EBEE),
            surfaceContainerHighest = md_theme_light_surfaceVariant,
            surfaceDim = lightSurfaceDim,
            outline = md_theme_light_outline,
            outlineVariant = md_theme_light_outline_variant,
            inverseOnSurface = md_theme_light_inverseOnSurface,
            inverseSurface = md_theme_light_inverseSurface,
            inversePrimary = inversePrimary,
        )
    } else {
        val baseSat = hsl.saturation.coerceIn(0.08f, 0.90f)
        val primary = hslToColor(hsl.hue, baseSat, 0.68f)
        val primaryContainer = hslToColor(hsl.hue, (baseSat * 0.75f).coerceIn(0.08f, 0.75f), 0.26f)
        val onPrimaryContainer = hslToColor(hsl.hue, (baseSat * 0.80f).coerceIn(0.08f, 0.85f), 0.92f)
        val secondary = hslToColor(hsl.hue, (baseSat * 0.45f).coerceIn(0.06f, 0.50f), 0.72f)
        val secondaryContainer = hslToColor(hsl.hue, (baseSat * 0.40f).coerceIn(0.06f, 0.45f), 0.24f)
        val onSecondaryContainer = hslToColor(hsl.hue, (baseSat * 0.50f).coerceIn(0.08f, 0.55f), 0.90f)
        val tertiary = hslToColor(hsl.hue + 35f, (baseSat * 0.60f).coerceIn(0.08f, 0.70f), 0.70f)
        val tertiaryContainer = hslToColor(hsl.hue + 35f, (baseSat * 0.55f).coerceIn(0.06f, 0.60f), 0.26f)
        val onTertiaryContainer = hslToColor(hsl.hue + 35f, (baseSat * 0.65f).coerceIn(0.08f, 0.70f), 0.90f)
        val inversePrimary = hslToColor(hsl.hue, baseSat.coerceIn(0.08f, 0.80f), 0.42f)

        darkColorScheme(
            primary = primary,
            onPrimary = primary.readableOnColor(),
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = secondary.readableOnColor(),
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = tertiary,
            onTertiary = tertiary.readableOnColor(),
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = onTertiaryContainer,
            error = md_theme_dark_error,
            errorContainer = md_theme_dark_errorContainer,
            onError = md_theme_dark_onError,
            onErrorContainer = md_theme_dark_onErrorContainer,
            background = Color(0xFF161618),
            onBackground = Color(0xFFECECED),
            surface = Color(0xFF161618),
            surfaceDim = Color(0xFF1C1C1F),
            onSurface = Color(0xFFFCFCFC),
            surfaceVariant = Color(0xFF28282C),
            surfaceContainerLowest = Color(0xFF111113),
            surfaceContainerLow = Color(0xFF1B1B1E),
            surfaceContainer = Color(0xFF1F1F23),
            surfaceContainerHigh = Color(0xFF252529),
            surfaceContainerHighest = Color(0xFF2B2B30),
            onSurfaceVariant = Color(0xFFC8C8CC),
            outline = Color(0xFF8E8E93),
            outlineVariant = Color(0xFF38383D),
            inverseOnSurface = Color(0xFF161618),
            inverseSurface = Color(0xFFECECED),
            inversePrimary = inversePrimary,
        )
    }
    return if (isOled) scheme.toOledColorScheme() else scheme
}
