package ua.syt0r.kanji.presentation.common.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.sun.jna.Native
import com.sun.jna.platform.win32.User32
import com.sun.jna.platform.win32.WinDef
import com.sun.jna.platform.win32.WinNT
import com.sun.jna.ptr.IntByReference
import com.sun.jna.win32.StdCallLibrary
import ua.syt0r.kanji.core.logger.Logger
import java.awt.Window
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import javax.swing.RootPaneContainer
import javax.swing.SwingUtilities

val LocalDesktopWindow = compositionLocalOf<Window?> { null }

@Composable
actual fun PlatformWindowThemeEffect(
    isDarkTheme: Boolean,
    surfaceColor: Color,
    onSurfaceColor: Color
) {
    val window = LocalDesktopWindow.current ?: return
    val currentIsDark by rememberUpdatedState(isDarkTheme)
    val currentSurface by rememberUpdatedState(surfaceColor)
    val currentOnSurface by rememberUpdatedState(onSurfaceColor)

    LaunchedEffect(window, isDarkTheme, surfaceColor, onSurfaceColor) {
        applyOnEdt {
            applyDesktopWindowTitleBarTheme(
                window = window,
                isDarkTheme = isDarkTheme,
                surfaceColor = surfaceColor,
                onSurfaceColor = onSurfaceColor
            )
        }
    }

    DisposableEffect(window) {
        val listener = object : WindowAdapter() {
            override fun windowOpened(e: WindowEvent?) {
                applyDesktopWindowTitleBarTheme(
                    window = window,
                    isDarkTheme = currentIsDark,
                    surfaceColor = currentSurface,
                    onSurfaceColor = currentOnSurface
                )
            }
        }
        window.addWindowListener(listener)
        onDispose { window.removeWindowListener(listener) }
    }
}

private fun applyOnEdt(block: () -> Unit) {
    if (SwingUtilities.isEventDispatchThread()) {
        block()
    } else {
        SwingUtilities.invokeLater(block)
    }
}

private fun applyDesktopWindowTitleBarTheme(
    window: Window,
    isDarkTheme: Boolean,
    surfaceColor: Color,
    onSurfaceColor: Color
) {
    runCatching {
        val awtBg = java.awt.Color(surfaceColor.toArgb(), false)
        window.background = awtBg
        (window as? RootPaneContainer)?.contentPane?.background = awtBg
    }

    val osName = System.getProperty("os.name").orEmpty().lowercase()
    when {
        osName.contains("win") -> {
            applyWindowsDwmTitleBarTheme(
                window = window,
                isDarkTheme = isDarkTheme,
                captionColor = surfaceColor,
                textColor = onSurfaceColor
            )
        }

        osName.contains("mac") -> {
            runCatching {
                val appearance = if (isDarkTheme) "NSAppearanceNameDarkAqua" else "NSAppearanceNameAqua"
                (window as? RootPaneContainer)?.rootPane?.putClientProperty(
                    "apple.awt.windowAppearance",
                    appearance
                )
            }
        }
    }
}

private interface DwmApi : StdCallLibrary {
    fun DwmSetWindowAttribute(
        hwnd: WinDef.HWND,
        dwAttribute: Int,
        pvAttribute: IntByReference,
        cbAttribute: Int
    ): WinNT.HRESULT

    companion object {
        val INSTANCE: DwmApi? by lazy {
            runCatching { Native.load("dwmapi", DwmApi::class.java) }.getOrNull()
        }
    }
}

private const val DWMWA_USE_IMMERSIVE_DARK_MODE_BEFORE_20H1 = 19
private const val DWMWA_USE_IMMERSIVE_DARK_MODE = 20
private const val DWMWA_CAPTION_COLOR = 35
private const val DWMWA_TEXT_COLOR = 36

private const val SWP_NOSIZE = 0x0001
private const val SWP_NOMOVE = 0x0002
private const val SWP_NOZORDER = 0x0004
private const val SWP_NOACTIVATE = 0x0010
private const val SWP_FRAMECHANGED = 0x0020

internal fun Color.toWin32ColorRef(): Int {
    val argb = toArgb()
    val r = (argb shr 16) and 0xFF
    val g = (argb shr 8) and 0xFF
    val b = argb and 0xFF
    return (b shl 16) or (g shl 8) or r
}

private fun applyWindowsDwmTitleBarTheme(
    window: Window,
    isDarkTheme: Boolean,
    captionColor: Color,
    textColor: Color
) {
    if (!window.isDisplayable) return
    val dwm = DwmApi.INSTANCE ?: return

    runCatching {
        val pointer = Native.getComponentPointer(window) ?: return
        val hwnd = WinDef.HWND(pointer)

        val darkModeValue = IntByReference(if (isDarkTheme) 1 else 0)
        val darkHr = dwm.DwmSetWindowAttribute(
            hwnd = hwnd,
            dwAttribute = DWMWA_USE_IMMERSIVE_DARK_MODE,
            pvAttribute = darkModeValue,
            cbAttribute = Int.SIZE_BYTES
        )
        if (darkHr.toInt() < 0) {
            dwm.DwmSetWindowAttribute(
                hwnd = hwnd,
                dwAttribute = DWMWA_USE_IMMERSIVE_DARK_MODE_BEFORE_20H1,
                pvAttribute = darkModeValue,
                cbAttribute = Int.SIZE_BYTES
            )
        }

        // Supported on Windows 11 (build 22000+); safely ignored on Windows 10.
        dwm.DwmSetWindowAttribute(
            hwnd = hwnd,
            dwAttribute = DWMWA_CAPTION_COLOR,
            pvAttribute = IntByReference(captionColor.toWin32ColorRef()),
            cbAttribute = Int.SIZE_BYTES
        )
        dwm.DwmSetWindowAttribute(
            hwnd = hwnd,
            dwAttribute = DWMWA_TEXT_COLOR,
            pvAttribute = IntByReference(textColor.toWin32ColorRef()),
            cbAttribute = Int.SIZE_BYTES
        )

        User32.INSTANCE.SetWindowPos(
            hwnd,
            null,
            0,
            0,
            0,
            0,
            SWP_NOMOVE or SWP_NOSIZE or SWP_NOZORDER or SWP_NOACTIVATE or SWP_FRAMECHANGED
        )
    }.onFailure {
        Logger.d("Failed to apply Windows DWM title bar theme: ${it.message}")
    }
}
