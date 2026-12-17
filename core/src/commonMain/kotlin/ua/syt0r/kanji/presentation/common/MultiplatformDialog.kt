package ua.syt0r.kanji.presentation.common

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion

private const val DialogExitDurationMs = 170
private const val DialogScrimMaxAlpha = 0.52f

@Stable
internal class AnimatedDialogEntry(
    val id: Long,
    onDismissRequest: () -> Unit,
    containerColor: Color,
    content: @Composable () -> Unit
) {
    var onDismissRequest: () -> Unit = onDismissRequest
    val containerColorState: MutableState<Color> = mutableStateOf(containerColor)
    val contentState: MutableState<@Composable () -> Unit> = mutableStateOf(content)
    val isVisibleState: MutableState<Boolean> = mutableStateOf(true)
}

@Stable
class DialogOverlayHostState {
    private var nextId: Long = 1L
    internal val entries = mutableStateListOf<AnimatedDialogEntry>()

    internal fun allocateId(): Long = nextId++

    internal fun show(entry: AnimatedDialogEntry) {
        if (entries.none { it.id == entry.id }) {
            entries.add(entry)
        } else {
            entry.isVisibleState.value = true
        }
    }

    internal fun dismiss(id: Long) {
        entries.firstOrNull { it.id == id }?.let { entry ->
            entry.isVisibleState.value = false
        }
    }

    internal fun removeFinished(id: Long) {
        entries.removeAll { it.id == id && !it.isVisibleState.value }
    }
}

val LocalDialogOverlayHost = compositionLocalOf<DialogOverlayHostState?> { null }

@Composable
fun DialogOverlayHost(
    hostState: DialogOverlayHostState = remember { DialogOverlayHostState() },
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalDialogOverlayHost provides hostState) {
        Box(modifier = Modifier.fillMaxSize()) {
            content()

            if (hostState.entries.isNotEmpty()) {
                val topVisibleEntry = hostState.entries.lastOrNull { it.isVisibleState.value }
                Popup(
                    alignment = Alignment.Center,
                    properties = PopupProperties(
                        focusable = true,
                        dismissOnBackPress = true,
                        dismissOnClickOutside = false
                    ),
                    onDismissRequest = {
                        topVisibleEntry?.onDismissRequest?.invoke()
                    }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        hostState.entries.forEach { entry ->
                            key(entry.id) {
                                AnimatedDialogLayer(
                                    entry = entry,
                                    onExitFinished = { hostState.removeFinished(entry.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedDialogLayer(
    entry: AnimatedDialogEntry,
    onExitFinished: () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val isVisible = entry.isVisibleState.value
    val visibleState = remember { MutableTransitionState(false) }

    LaunchedEffect(isVisible) {
        visibleState.targetState = isVisible
    }

    LaunchedEffect(visibleState.isIdle, visibleState.currentState, isVisible) {
        if (!isVisible && visibleState.isIdle && !visibleState.currentState) {
            onExitFinished()
        }
    }

    val transition = rememberTransition(visibleState, label = "MultiplatformDialogTransition")

    val scrimAlpha by transition.animateFloat(
        transitionSpec = {
            if (reducedMotion) snap()
            else if (targetState) tween(Motion.StandardDurationMs, easing = Motion.EmphasizedDecelerate)
            else tween(DialogExitDurationMs, easing = Motion.StandardEasing)
        },
        label = "dialogScrimAlpha"
    ) { shown -> if (shown) DialogScrimMaxAlpha else 0f }

    val contentAlpha by transition.animateFloat(
        transitionSpec = {
            if (reducedMotion) snap()
            else if (targetState) tween(Motion.StandardDurationMs, easing = Motion.EmphasizedDecelerate)
            else tween(DialogExitDurationMs, easing = Motion.StandardEasing)
        },
        label = "dialogContentAlpha"
    ) { shown -> if (shown) 1f else 0f }

    val contentScale by transition.animateFloat(
        transitionSpec = {
            if (reducedMotion) snap()
            else if (targetState) tween(Motion.StandardDurationMs, easing = Motion.EmphasizedDecelerate)
            else tween(DialogExitDurationMs, easing = Motion.StandardEasing)
        },
        label = "dialogContentScale"
    ) { shown -> if (shown) 1f else 0.92f }

    val contentOffsetY by transition.animateDp(
        transitionSpec = {
            if (reducedMotion) snap()
            else if (targetState) tween(Motion.StandardDurationMs, easing = Motion.EmphasizedDecelerate)
            else tween(DialogExitDurationMs, easing = Motion.StandardEasing)
        },
        label = "dialogContentOffsetY"
    ) { shown -> if (shown) 0.dp else 14.dp }

    val density = LocalDensity.current

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = scrimAlpha))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = isVisible,
                    onClick = { entry.onDismissRequest() }
                )
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(min = 280.dp, max = 420.dp)
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = contentAlpha
                        scaleX = contentScale
                        scaleY = contentScale
                        translationY = with(density) { contentOffsetY.toPx() }
                    }
                    .let { base ->
                        if (!isVisible) {
                            // Consume pointer input during exit animation so buttons cannot be double-tapped
                            base.pointerInput(Unit) {
                                awaitPointerEventScope {
                                    while (true) {
                                        awaitPointerEvent().changes.forEach { it.consume() }
                                    }
                                }
                            }
                        } else {
                            base
                        }
                    },
                shape = RoundedCornerShape(Dimens.RadiusDialog),
                color = entry.containerColorState.value,
                shadowElevation = 12.dp,
                border = BorderStroke(
                    Dimens.DividerThickness,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                )
            ) {
                entry.contentState.value()
            }
        }
    }
}

@Composable
fun MultiplatformDialog(
    onDismissRequest: () -> Unit,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    content: @Composable () -> Unit,
) {
    val host = LocalDialogOverlayHost.current
    if (host != null) {
        val entry = remember(host) {
            AnimatedDialogEntry(
                id = host.allocateId(),
                onDismissRequest = onDismissRequest,
                containerColor = containerColor,
                content = content
            )
        }

        SideEffect {
            entry.onDismissRequest = onDismissRequest
            entry.containerColorState.value = containerColor
            entry.contentState.value = content
        }

        DisposableEffect(host, entry.id) {
            host.show(entry)
            onDispose {
                host.dismiss(entry.id)
            }
        }
        return
    }

    // Fallback for isolated previews/tests rendered without DialogOverlayHost
    val reducedMotion = LocalReducedMotion.current
    val visibleState = remember { MutableTransitionState(false) }
    LaunchedEffect(Unit) { visibleState.targetState = true }
    val transition = rememberTransition(visibleState, label = "FallbackDialogTransition")
    val alpha by transition.animateFloat(
        transitionSpec = { Motion.tweenSpec(Motion.StandardDurationMs, Motion.EmphasizedDecelerate, reducedMotion) },
        label = "fallbackDialogAlpha"
    ) { if (it) 1f else 0f }
    val scale by transition.animateFloat(
        transitionSpec = { Motion.tweenSpec(Motion.StandardDurationMs, Motion.EmphasizedDecelerate, reducedMotion) },
        label = "fallbackDialogScale"
    ) { if (it) 1f else 0.92f }

    Dialog(
        onDismissRequest = onDismissRequest,
        content = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(min = 280.dp, max = 420.dp)
                    .graphicsLayer {
                        this.alpha = alpha
                        scaleX = scale
                        scaleY = scale
                    },
                shape = RoundedCornerShape(Dimens.RadiusDialog),
                color = containerColor,
                border = BorderStroke(
                    Dimens.DividerThickness,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                )
            ) {
                content()
            }
        }
    )

}


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultiplatformDialog(
    onDismissRequest: () -> Unit,
    title: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
    buttons: @Composable RowScope.() -> Unit,
    contentVerticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(0.dp),
    paddedContent: Boolean = true
) = ExperimentalMultiplatformDialog(
    onDismissRequest,
    title,
    content,
    buttons,
    contentVerticalArrangement,
    paddedContent
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExperimentalMultiplatformDialog(
    onDismissRequest: () -> Unit,
    title: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
    buttons: @Composable FlowRowScope.() -> Unit,
    contentVerticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(0.dp),
    paddedContent: Boolean = true
) {

    MultiplatformDialog(
        onDismissRequest = onDismissRequest
    ) {

        Column(
            modifier = Modifier
                .height(IntrinsicSize.Max)
                .padding(top = 20.dp, bottom = 10.dp)
        ) {

            Box(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 12.dp)
            ) {
                CompositionLocalProvider(
                    LocalTextStyle provides MaterialTheme.typography.titleLarge
                ) {
                    title()
                }
            }

            val contentScrollState = rememberScrollState()

            val visibleDividerColor = MaterialTheme.colorScheme.outlineVariant
            val hiddenDividerColor = Color.Transparent

            val topDividerColor = animateColorAsState(
                targetValue = when {
                    contentScrollState.canScrollBackward -> visibleDividerColor
                    else -> hiddenDividerColor
                },
                animationSpec = Motion.tweenSpec(Motion.FastDurationMs)
            )

            HorizontalDivider(color = topDividerColor.value)

            Column(
                modifier = Modifier
                    .padding(horizontal = if (paddedContent) 20.dp else 0.dp)
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(contentScrollState),
                verticalArrangement = contentVerticalArrangement
            ) {
                content()
            }

            val bottomDividerColor = animateColorAsState(
                targetValue = when {
                    contentScrollState.canScrollForward -> visibleDividerColor
                    else -> hiddenDividerColor
                },
                animationSpec = Motion.tweenSpec(Motion.FastDurationMs)
            )

            HorizontalDivider(color = bottomDividerColor.value)

            FlowRow(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                modifier = Modifier
                    .height(IntrinsicSize.Max)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 8.dp)
            ) {
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                    buttons()
                }
            }

        }

    }

}
