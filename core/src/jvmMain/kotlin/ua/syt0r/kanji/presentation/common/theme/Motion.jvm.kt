package ua.syt0r.kanji.presentation.common.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

@Volatile
private var cachedDesktopReducedMotion: Boolean? = null

@Composable
actual fun rememberPlatformReducedMotion(): Boolean {
    val reducedMotion by produceState(initialValue = cachedDesktopReducedMotion ?: false) {
        if (cachedDesktopReducedMotion != null) {
            value = cachedDesktopReducedMotion!!
            return@produceState
        }
        val detected = withTimeoutOrNull(500L) {
            withContext(Dispatchers.IO) { detectDesktopReducedMotion() }
        } ?: false
        cachedDesktopReducedMotion = detected
        value = detected
    }
    return reducedMotion
}

private fun detectDesktopReducedMotion(): Boolean {
    val osName = System.getProperty("os.name")?.lowercase().orEmpty()
    return when {
        osName.contains("win") -> detectWindowsReducedMotion()
        osName.contains("linux") -> detectLinuxReducedMotion()
        else -> false
    }
}

private fun detectWindowsReducedMotion(): Boolean = runCatching {
    val process = ProcessBuilder(
        "reg", "query",
        "HKCU\\Control Panel\\Desktop\\WindowMetrics",
        "/v", "MinAnimate"
    ).redirectErrorStream(true).start()
    val output = process.inputStream.bufferedReader().use { it.readText() }
    val exitCode = process.waitFor()
    if (exitCode != 0) return false
    val line = output.lines().firstOrNull { it.contains("MinAnimate", ignoreCase = true) }
        ?: return false
    line.trim().endsWith("0")
}.getOrDefault(false)

private fun detectLinuxReducedMotion(): Boolean = runCatching {
    val process = ProcessBuilder(
        "gsettings", "get",
        "org.gnome.desktop.interface", "enable-animations"
    ).redirectErrorStream(true).start()
    val output = process.inputStream.bufferedReader().use { it.readText() }.trim()
    val exitCode = process.waitFor()
    exitCode == 0 && output.equals("false", ignoreCase = true)
}.getOrDefault(false)
