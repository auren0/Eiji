package ua.syt0r.kanji.presentation.common.theme

import android.content.Context
import android.graphics.Typeface
import android.graphics.fonts.Font as NativeAndroidFont
import android.graphics.fonts.FontFamily as NativeAndroidFontFamily
import android.graphics.fonts.FontStyle as NativeAndroidFontStyle
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.AndroidFont
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.Font
import ua.syt0r.kanji.Res
import ua.syt0r.kanji.inter_variable
import java.nio.ByteBuffer

private val fontLoadMutex = Mutex()
private var cachedFontBuffers: Pair<ByteBuffer, ByteBuffer>? = null
private val cachedCompositeTypefaces = mutableMapOf<Int, Typeface>()

@OptIn(ExperimentalTextApi::class)
@Composable
actual fun rememberAppFontFamily(): FontFamily {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        return remember {
            FontFamily(
                UsedFontWeights.map { weight ->
                    InterNotoCompositeAndroidFont(weight = weight)
                }
            )
        }
    }

    val interFonts = UsedFontWeights.map { weight ->
        Font(
            resource = Res.font.inter_variable,
            weight = weight,
            style = FontStyle.Normal,
            variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
        )
    }
    return remember(interFonts) { FontFamily(interFonts) }
}

@OptIn(ExperimentalTextApi::class)
@RequiresApi(Build.VERSION_CODES.Q)
private class InterNotoCompositeAndroidFont(
    override val weight: FontWeight,
    override val style: FontStyle = FontStyle.Normal
) : AndroidFont(
    loadingStrategy = FontLoadingStrategy.Async,
    typefaceLoader = InterNotoTypefaceLoader,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is InterNotoCompositeAndroidFont) return false
        return weight == other.weight && style == other.style
    }

    override fun hashCode(): Int = 31 * weight.hashCode() + style.hashCode()
}

@RequiresApi(Build.VERSION_CODES.Q)
private object InterNotoTypefaceLoader : AndroidFont.TypefaceLoader {

    override fun loadBlocking(context: Context, font: AndroidFont): Typeface? {
        return cachedCompositeTypefaces[font.weight.weight]
    }

    @OptIn(ExperimentalResourceApi::class)
    override suspend fun awaitLoad(context: Context, font: AndroidFont): Typeface? {
        val weight = font.weight.weight
        cachedCompositeTypefaces[weight]?.let { return it }

        return withContext(Dispatchers.IO) {
            fontLoadMutex.withLock {
                cachedCompositeTypefaces[weight]?.let { return@withLock it }

                val (interBuf, notoBuf) = cachedFontBuffers ?: run {
                    val interBytes = Res.readBytes("font/inter_variable.ttf")
                    val notoBytes = Res.readBytes("font/noto_sans_jp_variable.ttf")
                    val ib = ByteBuffer.allocateDirect(interBytes.size).apply {
                        put(interBytes)
                        flip()
                    }
                    val nb = ByteBuffer.allocateDirect(notoBytes.size).apply {
                        put(notoBytes)
                        flip()
                    }
                    Pair(ib, nb).also { cachedFontBuffers = it }
                }

                val interFont = NativeAndroidFont.Builder(interBuf.duplicate())
                    .setWeight(weight)
                    .setSlant(NativeAndroidFontStyle.FONT_SLANT_UPRIGHT)
                    .setFontVariationSettings("'wght' $weight")
                    .build()
                val notoFont = NativeAndroidFont.Builder(notoBuf.duplicate())
                    .setWeight(weight)
                    .setSlant(NativeAndroidFontStyle.FONT_SLANT_UPRIGHT)
                    .setFontVariationSettings("'wght' $weight")
                    .build()

                val interFamily = NativeAndroidFontFamily.Builder(interFont).build()
                val notoFamily = NativeAndroidFontFamily.Builder(notoFont).build()

                Typeface.CustomFallbackBuilder(interFamily)
                    .addCustomFallback(notoFamily)
                    .setStyle(NativeAndroidFontStyle(weight, NativeAndroidFontStyle.FONT_SLANT_UPRIGHT))
                    .build()
                    .also { cachedCompositeTypefaces[weight] = it }
            }
        }
    }

}
