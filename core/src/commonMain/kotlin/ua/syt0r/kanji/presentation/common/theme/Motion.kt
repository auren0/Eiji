package ua.syt0r.kanji.presentation.common.theme

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer

val LocalReducedMotion = compositionLocalOf { false }

@Composable
expect fun rememberPlatformReducedMotion(): Boolean

object Motion {
    const val FastDurationMs = 150
    const val StandardDurationMs = 220
    const val ScreenTransitionMs = 260
    const val ProgressDurationMs = 320

    val StandardEasing: Easing = FastOutSlowInEasing
    val EmphasizedDecelerate: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

    fun duration(ms: Int, reducedMotion: Boolean): Int {
        return if (reducedMotion) 0 else ms
    }

    @Composable
    fun duration(ms: Int): Int {
        return duration(ms, LocalReducedMotion.current)
    }

    fun <T> tweenSpec(
        ms: Int = StandardDurationMs,
        easing: Easing = StandardEasing,
        reducedMotion: Boolean
    ): FiniteAnimationSpec<T> {
        return if (reducedMotion) snap() else tween(durationMillis = ms, easing = easing)
    }

    @Composable
    fun <T> tweenSpec(
        ms: Int = StandardDurationMs,
        easing: Easing = StandardEasing
    ): FiniteAnimationSpec<T> {
        return tweenSpec(ms = ms, easing = easing, reducedMotion = LocalReducedMotion.current)
    }

    fun fadeTransition(
        ms: Int = StandardDurationMs,
        reducedMotion: Boolean
    ): ContentTransform {
        if (reducedMotion) {
            return fadeIn(snap()) togetherWith fadeOut(snap())
        }
        val exitMs = (ms * 0.75f).toInt().coerceAtLeast(100)
        return fadeIn(tween(ms, easing = StandardEasing)) togetherWith
            fadeOut(tween(exitMs, easing = StandardEasing))
    }
}

fun Modifier.pressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.97f
): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    if (reducedMotion) return@composed this

    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = Motion.tweenSpec(
            ms = Motion.FastDurationMs,
            easing = Motion.EmphasizedDecelerate
        ),
        label = "pressScale"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
