package ua.syt0r.kanji.core.theme_manager

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import java.util.concurrent.TimeUnit

private val cachedDesktopSystemAccent: Color? by lazy {
    detectDesktopSystemAccentColor()
}

@Composable
actual fun rememberSystemAccentColorScheme(isDarkTheme: Boolean): ColorScheme? = null

@Composable
actual fun rememberSystemAccentSeedColor(): Color? {
    return remember { cachedDesktopSystemAccent }
}

private fun detectDesktopSystemAccentColor(): Color? {
    val osName = System.getProperty("os.name").orEmpty().lowercase()
    return when {
        osName.contains("win") -> readWindowsAccentColor()
        osName.contains("linux") -> readLinuxXdgPortalAccentColor()
        else -> null
    }
}

private fun readWindowsAccentColor(): Color? = runCatching {
    val process = ProcessBuilder(
        "reg", "query",
        "HKCU\\Software\\Microsoft\\Windows\\DWM",
        "/v", "AccentColor"
    ).redirectErrorStream(true).start()

    if (!process.waitFor(2, TimeUnit.SECONDS)) {
        process.destroyForcibly()
        return@runCatching null
    }

    val output = process.inputStream.bufferedReader().readText()
    val match = Regex("0x([0-9a-fA-F]{6,8})").find(output) ?: return@runCatching null
    val abgr = match.groupValues[1].toLong(16)
    val r = (abgr and 0xFF).toInt()
    val g = ((abgr shr 8) and 0xFF).toInt()
    val b = ((abgr shr 16) and 0xFF).toInt()
    Color(red = r, green = g, blue = b)
}.getOrNull()

private fun readLinuxXdgPortalAccentColor(): Color? = runCatching {
    val process = ProcessBuilder(
        "dbus-send",
        "--session",
        "--print-reply=literal",
        "--dest=org.freedesktop.portal.Desktop",
        "/org/freedesktop/portal/desktop",
        "org.freedesktop.portal.Settings.Read",
        "string:org.freedesktop.appearance",
        "string:accent-color"
    ).redirectErrorStream(true).start()

    if (!process.waitFor(2, TimeUnit.SECONDS)) {
        process.destroyForcibly()
        return@runCatching null
    }

    val output = process.inputStream.bufferedReader().readText()
    val floats = Regex("double\\s+([0-9]*\\.?[0-9]+)")
        .findAll(output)
        .map { it.groupValues[1].toFloat() }
        .toList()
    if (floats.size < 3) return@runCatching null
    val r = floats[0].coerceIn(0f, 1f)
    val g = floats[1].coerceIn(0f, 1f)
    val b = floats[2].coerceIn(0f, 1f)
    Color(red = r, green = g, blue = b)
}.getOrNull()
