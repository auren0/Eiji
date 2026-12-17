package ua.syt0r.kanji.presentation.common.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import ua.syt0r.kanji.core.logger.Logger
import java.util.concurrent.TimeUnit

@Volatile
private var cachedDesktopReducedMotion: Boolean? = null

@Composable
actual fun rememberPlatformReducedMotion(): Boolean {
    val reducedMotion by produceState(initialValue = cachedDesktopReducedMotion ?: false) {
        if (cachedDesktopReducedMotion != null) {
            value = cachedDesktopReducedMotion!!
            return@produceState
        }
        val detected = withTimeoutOrNull(1500L) {
            withContext(Dispatchers.IO) { detectDesktopReducedMotion() }
        } ?: false
        cachedDesktopReducedMotion = detected
        value = detected
    }
    return reducedMotion
}

private fun detectDesktopReducedMotion(): Boolean {
    val osName = System.getProperty("os.name")?.lowercase().orEmpty()
    val result = when {
        osName.contains("win") -> detectWindowsReducedMotion()
        osName.contains("linux") -> detectLinuxReducedMotion()
        else -> false
    }
    val msg = "[Motion] Desktop reducedMotion=$result (os=$osName)"
    Logger.d(msg)
    println(msg)
    return result
}

private fun detectWindowsReducedMotion(): Boolean = runCatching {
    // Windows 10/11 "Animation effects" (SPI_GETCLIENTAREAANIMATION) is stored in
    // HKCU\Control Panel\Desktop\UserPreferencesMask byte 4 bit 0x10 (1 = enabled, 0 = disabled).
    val process = ProcessBuilder(
        "reg", "query",
        "HKCU\\Control Panel\\Desktop",
        "/v", "UserPreferencesMask"
    ).redirectErrorStream(true).start()
    if (!process.waitFor(2, TimeUnit.SECONDS)) {
        process.destroyForcibly()
        return false
    }
    val output = process.inputStream.bufferedReader().use { it.readText() }
    if (process.exitValue() != 0) return false
    val hex = Regex("REG_BINARY\\s+([0-9a-fA-F]+)", RegexOption.IGNORE_CASE)
        .find(output)
        ?.groupValues?.get(1)
        ?: return false
    if (hex.length < 10) return false
    val byte4 = hex.substring(8, 10).toIntOrNull(16) ?: return false
    val clientAreaAnimationEnabled = (byte4 and 0x10) != 0
    val msg = "[Motion] Windows UserPreferencesMask=$hex byte4=0x${byte4.toString(16)} clientAreaAnimationEnabled=$clientAreaAnimationEnabled"
    Logger.d(msg)
    println(msg)
    !clientAreaAnimationEnabled
}.getOrDefault(false)

private fun detectLinuxReducedMotion(): Boolean = runCatching {
    val process = ProcessBuilder(
        "gsettings", "get",
        "org.gnome.desktop.interface", "enable-animations"
    ).redirectErrorStream(true).start()
    if (!process.waitFor(2, TimeUnit.SECONDS)) {
        process.destroyForcibly()
        return false
    }
    val output = process.inputStream.bufferedReader().use { it.readText() }.trim()
    process.exitValue() == 0 && output.equals("false", ignoreCase = true)
}.getOrDefault(false)
