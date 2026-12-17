package ua.syt0r.kanji.presentation.common.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import org.jetbrains.compose.resources.Font
import ua.syt0r.kanji.Res
import ua.syt0r.kanji.inter_variable
import ua.syt0r.kanji.noto_sans_jp_variable

@OptIn(ExperimentalTextApi::class)
@Composable
actual fun rememberAppFontFamily(): FontFamily {
    val interFonts = UsedFontWeights.map { weight ->
        Font(
            resource = Res.font.inter_variable,
            weight = weight,
            style = FontStyle.Normal,
            variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
        )
    }
    val notoJpFonts = UsedFontWeights.map { weight ->
        Font(
            resource = Res.font.noto_sans_jp_variable,
            weight = weight,
            style = FontStyle.Normal,
            variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
        )
    }

    val interFamily = remember(interFonts) { FontFamily(interFonts) }
    val notoJpFamily = remember(notoJpFonts) { FontFamily(notoJpFonts) }
    val fontFamilyResolver = LocalFontFamilyResolver.current

    // Preloading Noto Sans JP registers all used weights in Skiko's TypefaceFontProviderWithFallback,
    // which FontMgrWithFallback queries before OS system fonts for Japanese glyphs missing in Inter.
    LaunchedEffect(fontFamilyResolver, interFamily, notoJpFamily) {
        fontFamilyResolver.preload(interFamily)
        fontFamilyResolver.preload(notoJpFamily)
    }

    return interFamily
}
