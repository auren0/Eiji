import androidx.compose.ui.graphics.Color
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import ua.syt0r.kanji.core.theme_manager.parseWindowsAbgrDword
import ua.syt0r.kanji.core.theme_manager.parseWindowsAccentPalette
import ua.syt0r.kanji.core.theme_manager.parseWindowsArgbDword
import ua.syt0r.kanji.presentation.common.theme.buildAccentColorScheme
import ua.syt0r.kanji.presentation.common.theme.toHexRgb
import ua.syt0r.kanji.presentation.common.theme.toHsl

class AccentColorPaletteTest {

    @Test
    fun `windows registry parsers decode ABGR, ARGB, and AccentPalette correctly`() {
        val abgr = parseWindowsAbgrDword("AccentColorMenu    REG_DWORD    0xff748501")
        assertNotNull(abgr)
        assertEquals("#018574", abgr!!.toHexRgb())

        val argb = parseWindowsArgbDword("ColorizationColor    REG_DWORD    0xc4018574")
        assertNotNull(argb)
        assertEquals("#018574", argb!!.toHexRgb())

        val palette = parseWindowsAccentPalette(
            "AccentPalette    REG_BINARY    77FEF7001AFDE90001B09C000185740001746300014E3A00002A1500D1343800"
        )
        assertNotNull(palette)
        assertEquals("#018574", palette!!.toHexRgb())

        val warmGrey = parseWindowsAbgrDword("AccentColorMenu    REG_DWORD    0xff585a5d")
        assertNotNull(warmGrey)
        assertEquals("#5D5A58", warmGrey!!.toHexRgb())
    }

    @Test
    fun `grey seed produces neutral monochrome color scheme without invented hue`() {
        val greySeeds = listOf(
            Color(0xFF767676),
            Color(0xFF7A7574), // Windows Storm grey (slight warm bias)
            Color(0xFF5D5A58)  // Windows Overcast grey
        )
        for (seed in greySeeds) {
            for (isDark in listOf(false, true)) {
                val scheme = buildAccentColorScheme(seed = seed, isDark = isDark, isOled = false)
                assertTrue(scheme.primary.toHsl().saturation < 0.01f, "primary should be neutral grey for $seed (isDark=$isDark)")
                assertTrue(scheme.primaryContainer.toHsl().saturation < 0.01f, "primaryContainer should be neutral grey")
                assertTrue(scheme.secondary.toHsl().saturation < 0.01f, "secondary should be neutral grey")
                assertTrue(scheme.tertiary.toHsl().saturation < 0.01f, "tertiary should be neutral grey")
            }
        }
    }

    @Test
    fun `neutral light theme uses white surfaces and cards with visible outline`() {
        val scheme = buildAccentColorScheme(seed = Color(0xFFFFFFFF), isDark = false, isOled = false)
        assertEquals(Color.White, scheme.background)
        assertEquals(Color.White, scheme.surface)
        assertEquals(Color.White, scheme.surfaceContainerLow)
        assertEquals(Color.White, scheme.surfaceContainer)
        assertTrue(scheme.outlineVariant != Color.White)
    }

    @Test
    fun `chromatic seed keeps its hue and saturation`() {
        val teal = Color(0xFF018574)
        val darkScheme = buildAccentColorScheme(seed = teal, isDark = true, isOled = false)
        assertTrue(darkScheme.primary.toHsl().saturation > 0.4f)
        assertEquals(172f, darkScheme.primary.toHsl().hue, 5f)
    }

}
