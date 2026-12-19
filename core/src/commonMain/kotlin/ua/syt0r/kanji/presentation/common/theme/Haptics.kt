package ua.syt0r.kanji.presentation.common.theme

import androidx.compose.foundation.Indication
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.currentValueOf
import kotlinx.coroutines.launch

enum class AppHapticType {
    Tick,
    Confirm,
    Reject
}

interface AppHapticFeedback {
    fun perform(type: AppHapticType = AppHapticType.Tick)
}

object NoOpAppHapticFeedback : AppHapticFeedback {
    override fun perform(type: AppHapticType) = Unit
}

val LocalAppHapticFeedback = compositionLocalOf<AppHapticFeedback> { NoOpAppHapticFeedback }
val LocalHapticFeedbackEnabled = compositionLocalOf { false }
val LocalHapticIndicationSuppressed = compositionLocalOf { false }

@Composable
expect fun rememberPlatformAppHapticFeedback(enabled: Boolean): AppHapticFeedback

@Composable
fun rememberHapticIndication(
    delegate: Indication,
    hapticFeedback: AppHapticFeedback
): Indication {
    if (hapticFeedback === NoOpAppHapticFeedback || delegate !is IndicationNodeFactory) {
        return delegate
    }
    return remember(delegate, hapticFeedback) {
        HapticIndicationNodeFactory(
            delegate = delegate,
            hapticFeedback = hapticFeedback
        )
    }
}

private class HapticIndicationNodeFactory(
    private val delegate: IndicationNodeFactory,
    private val hapticFeedback: AppHapticFeedback
) : IndicationNodeFactory {

    override fun create(interactionSource: InteractionSource): DelegatableNode {
        return HapticIndicationNode(
            delegateNode = delegate.create(interactionSource),
            interactionSource = interactionSource,
            hapticFeedback = hapticFeedback
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is HapticIndicationNodeFactory) return false
        return delegate == other.delegate && hapticFeedback == other.hapticFeedback
    }

    override fun hashCode(): Int {
        var result = delegate.hashCode()
        result = 31 * result + hapticFeedback.hashCode()
        return result
    }
}

private class HapticIndicationNode(
    delegateNode: DelegatableNode,
    private val interactionSource: InteractionSource,
    private val hapticFeedback: AppHapticFeedback
) : DelegatingNode(), CompositionLocalConsumerModifierNode {

    init {
        delegate(delegateNode)
    }

    override fun onAttach() {
        coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                if (interaction is PressInteraction.Release) {
                    if (!currentValueOf(LocalHapticIndicationSuppressed)) {
                        hapticFeedback.perform(AppHapticType.Tick)
                    }
                }
            }
        }
    }
}
