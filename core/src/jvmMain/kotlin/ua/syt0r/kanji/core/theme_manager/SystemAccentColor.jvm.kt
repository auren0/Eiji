package ua.syt0r.kanji.core.theme_manager

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalWindowInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ua.syt0r.kanji.core.logger.Logger
import ua.syt0r.kanji.presentation.common.theme.toHexRgb
import ua.syt0r.kanji.presentation.common.theme.toHsl
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

private val accentScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
private val desktopSystemAccentFlow = MutableStateFlow<Color?>(null)
private val initialLoadDone = AtomicBoolean(false)

fun refreshDesktopSystemAccentAsync() {
    accentScope.launch {
        refreshDesktopSystemAccentNow()
    }
}

internal fun refreshDesktopSystemAccentNow(): Color? {
    val detected = detectDesktopSystemAccentColor()
    desktopSystemAccentFlow.value = detected
    initialLoadDone.set(true)
    return detected
}

@Composable
actual fun rememberSystemAccentColorScheme(isDarkTheme: Boolean): ColorScheme? = null

@Composable
actual fun rememberSystemAccentSeedColor(): Color? {
    val accent by desktopSystemAccentFlow.collectAsState()
    val windowInfo = LocalWindowInfo.current

    LaunchedEffect(Unit) {
        if (!initialLoadDone.get()) {
            withContext(Dispatchers.IO) { refreshDesktopSystemAccentNow() }
        }
    }

    LaunchedEffect(windowInfo.isWindowFocused) {
        if (windowInfo.isWindowFocused) {
            withContext(Dispatchers.IO) { refreshDesktopSystemAccentNow() }
        }
    }

    return accent
}

private fun detectDesktopSystemAccentColor(): Color? {
    val osName = System.getProperty("os.name").orEmpty().lowercase()
    return when {
        osName.contains("win") -> readWindowsAccentColor()
        osName.contains("linux") -> readLinuxXdgPortalAccentColor()
        else -> null
    }
}

private fun queryWindowsRegistryValue(keyPath: String, valueName: String): String? = runCatching {
    val process = ProcessBuilder("reg", "query", keyPath, "/v", valueName)
        .redirectErrorStream(true)
        .start()

    if (!process.waitFor(2, TimeUnit.SECONDS)) {
        process.destroyForcibly()
        return@runCatching null
    }

    val output = process.inputStream.bufferedReader().use { it.readText() }
    if (process.exitValue() != 0) return@runCatching null

    output.lines()
        .firstOrNull { it.contains(valueName, ignoreCase = true) }
        ?.trim()
}.getOrNull()

internal fun parseWindowsAbgrDword(rawLine: String): Color? {
    val match = Regex("0x([0-9a-fA-F]{1,8})").find(rawLine) ?: return null
    val abgr = match.groupValues[1].toLong(16)
    val r = (abgr and 0xFF).toInt()
    val g = ((abgr shr 8) and 0xFF).toInt()
    val b = ((abgr shr 16) and 0xFF).toInt()
    return Color(red = r, green = g, blue = b)
}

internal fun parseWindowsArgbDword(rawLine: String): Color? {
    val match = Regex("0x([0-9a-fA-F]{1,8})").find(rawLine) ?: return null
    val argb = match.groupValues[1].toLong(16)
    val r = ((argb shr 16) and 0xFF).toInt()
    val g = ((argb shr 8) and 0xFF).toInt()
    val b = (argb and 0xFF).toInt()
    return Color(red = r, green = g, blue = b)
}

internal fun parseWindowsAccentPalette(rawLine: String): Color? {
    // AccentPalette is 8 x 4-byte RGBA entries (64 hex chars). Index 3 (chars 24..31) is the base accent.
    val hex = Regex("REG_BINARY\\s+([0-9a-fA-F]+)", RegexOption.IGNORE_CASE)
        .find(rawLine)
        ?.groupValues?.get(1)
        ?: return null
    if (hex.length < 32) return null
    val baseHex = hex.substring(24, 30)
    val r = baseHex.substring(0, 2).toIntOrNull(16) ?: return null
    val g = baseHex.substring(2, 4).toIntOrNull(16) ?: return null
    val b = baseHex.substring(4, 6).toIntOrNull(16) ?: return null
    return Color(red = r, green = g, blue = b)
}

private fun readWindowsAccentColor(): Color? {
    val explorerKey = "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Explorer\\Accent"
    val dwmKey = "HKCU\\Software\\Microsoft\\Windows\\DWM"

    val rawAccentMenu = queryWindowsRegistryValue(explorerKey, "AccentColorMenu")
    val rawAccentPalette = queryWindowsRegistryValue(explorerKey, "AccentPalette")
    val rawDwmAccent = queryWindowsRegistryValue(dwmKey, "AccentColor")
    val rawDwmColorization = queryWindowsRegistryValue(dwmKey, "ColorizationColor")

    val fromAccentMenu = rawAccentMenu?.let { parseWindowsAbgrDword(it) }
    val fromAccentPalette = rawAccentPalette?.let { parseWindowsAccentPalette(it) }
    val fromDwmAccent = rawDwmAccent?.let { parseWindowsAbgrDword(it) }
    val fromDwmColorization = rawDwmColorization?.let { parseWindowsArgbDword(it) }

    val resolved = fromAccentMenu ?: fromAccentPalette ?: fromDwmAccent ?: fromDwmColorization
    val hsl = resolved?.toHsl()
    val logMessage = buildString {
        append("[SystemAccent] Windows registry raw: ")
        append("Explorer\\AccentColorMenu=[$rawAccentMenu -> ${fromAccentMenu?.toHexRgb()}], ")
        append("Explorer\\AccentPalette=[$rawAccentPalette -> ${fromAccentPalette?.toHexRgb()}], ")
        append("DWM\\AccentColor=[$rawDwmAccent -> ${fromDwmAccent?.toHexRgb()}], ")
        append("DWM\\ColorizationColor=[$rawDwmColorization -> ${fromDwmColorization?.toHexRgb()}] ")
        append("=> resolved=${resolved?.toHexRgb()} ")
        if (hsl != null) {
            append("(H=${hsl.hue.toInt()}, S=${"%.2f".format(hsl.saturation)}, L=${"%.2f".format(hsl.lightness)})")
        }
    }
    Logger.d(logMessage)
    println(logMessage)

    return resolved
}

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

    val output = process.inputStream.bufferedReader().use { it.readText() }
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
