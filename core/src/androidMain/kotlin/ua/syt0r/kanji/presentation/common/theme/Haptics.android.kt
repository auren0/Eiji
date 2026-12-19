package ua.syt0r.kanji.presentation.common.theme

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

@Composable
actual fun rememberPlatformAppHapticFeedback(enabled: Boolean): AppHapticFeedback {
    if (!enabled) return NoOpAppHapticFeedback
    val view = LocalView.current
    return remember(view) {
        AndroidAppHapticFeedback(view = view)
    }
}

private class AndroidAppHapticFeedback(
    private val view: View
) : AppHapticFeedback {

    private val vibrator: Vibrator? by lazy(LazyThreadSafetyMode.NONE) {
        val appContext = view.context.applicationContext
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    override fun perform(type: AppHapticType) {
        val constant = when (type) {
            AppHapticType.Tick -> HapticFeedbackConstants.CLOCK_TICK
            AppHapticType.Confirm -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    HapticFeedbackConstants.CONFIRM
                } else {
                    HapticFeedbackConstants.CLOCK_TICK
                }
            }
            AppHapticType.Reject -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    HapticFeedbackConstants.REJECT
                } else {
                    HapticFeedbackConstants.CLOCK_TICK
                }
            }
        }

        val performed = view.performHapticFeedback(
            constant,
            HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
        )
        if (!performed) {
            performVibratorFallback(type)
        }
    }

    private fun performVibratorFallback(type: AppHapticType) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        runCatching {
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                    val effectId = when (type) {
                        AppHapticType.Tick -> VibrationEffect.EFFECT_TICK
                        AppHapticType.Confirm -> VibrationEffect.EFFECT_CLICK
                        AppHapticType.Reject -> VibrationEffect.EFFECT_DOUBLE_CLICK
                    }
                    v.vibrate(VibrationEffect.createPredefined(effectId))
                }

                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> {
                    v.vibrate(VibrationEffect.createOneShot(10L, VibrationEffect.DEFAULT_AMPLITUDE))
                }

                else -> {
                    @Suppress("DEPRECATION")
                    v.vibrate(10L)
                }
            }
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AndroidAppHapticFeedback) return false
        return view === other.view
    }

    override fun hashCode(): Int = view.hashCode()
}
