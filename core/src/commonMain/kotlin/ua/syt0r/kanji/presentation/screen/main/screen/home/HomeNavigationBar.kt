package ua.syt0r.kanji.presentation.screen.main.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import ua.syt0r.kanji.core.user_data.preferences.PreferencesNavigationBarLabelMode
import ua.syt0r.kanji.core.user_data.preferences.PreferencesNavigationBarStyle
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.AppHapticType
import ua.syt0r.kanji.presentation.common.theme.LocalAppHapticFeedback
import ua.syt0r.kanji.presentation.common.theme.LocalHapticIndicationSuppressed
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.pressScale

@Immutable
data class NavigationBarConfig(
    val style: PreferencesNavigationBarStyle = PreferencesNavigationBarStyle.FloatingIsland,
    val labelMode: PreferencesNavigationBarLabelMode = PreferencesNavigationBarLabelMode.Never,
    val hapticEnabled: Boolean = false
)

fun PreferencesNavigationBarStyle.recommendedLabelMode(): PreferencesNavigationBarLabelMode =
    when (this) {
        PreferencesNavigationBarStyle.FloatingIsland -> PreferencesNavigationBarLabelMode.Never
        PreferencesNavigationBarStyle.ClassicDocked -> PreferencesNavigationBarLabelMode.Always
        PreferencesNavigationBarStyle.DockedActivePill -> PreferencesNavigationBarLabelMode.ActiveOnly
        PreferencesNavigationBarStyle.CompactFloatingPill -> PreferencesNavigationBarLabelMode.Never
        PreferencesNavigationBarStyle.DockedTopIndicator -> PreferencesNavigationBarLabelMode.Always
        PreferencesNavigationBarStyle.FloatingGlass -> PreferencesNavigationBarLabelMode.ActiveOnly
    }

@Composable
fun HomeNavigationBar(
    availableTabs: List<HomeScreenTab>,
    selectedTab: HomeScreenTab,
    config: NavigationBarConfig,
    onTabSelected: (HomeScreenTab) -> Unit,
    applyWindowInsets: Boolean = true
) {
    if (availableTabs.isEmpty()) return

    val hapticFeedback = LocalAppHapticFeedback.current
    val handleTabClick: (HomeScreenTab) -> Unit = { tab ->
        if (config.hapticEnabled && tab != selectedTab) {
            hapticFeedback.perform(AppHapticType.Tick)
        }
        onTabSelected(tab)
    }

    var fallbackToDefault by remember(config.style, config.labelMode) { mutableStateOf(false) }
    val effectiveStyle = if (fallbackToDefault) {
        PreferencesNavigationBarStyle.FloatingIsland
    } else {
        config.style
    }
    val onStyleError: () -> Unit = {
        if (effectiveStyle != PreferencesNavigationBarStyle.FloatingIsland) {
            fallbackToDefault = true
        }
    }

    CompositionLocalProvider(LocalHapticIndicationSuppressed provides true) {
        when (effectiveStyle) {
            PreferencesNavigationBarStyle.FloatingIsland -> {
                FloatingIslandNavigationBar(
                    availableTabs = availableTabs,
                    selectedTab = selectedTab,
                    labelMode = config.labelMode,
                    onTabSelected = handleTabClick,
                    applyWindowInsets = applyWindowInsets,
                    onLayoutError = onStyleError
                )
            }

            PreferencesNavigationBarStyle.ClassicDocked -> {
                ClassicDockedNavigationBar(
                    availableTabs = availableTabs,
                    selectedTab = selectedTab,
                    labelMode = config.labelMode,
                    onTabSelected = handleTabClick,
                    applyWindowInsets = applyWindowInsets,
                    onLayoutError = onStyleError
                )
            }

            PreferencesNavigationBarStyle.DockedActivePill -> {
                DockedActivePillNavigationBar(
                    availableTabs = availableTabs,
                    selectedTab = selectedTab,
                    labelMode = config.labelMode,
                    onTabSelected = handleTabClick,
                    applyWindowInsets = applyWindowInsets,
                    onLayoutError = onStyleError
                )
            }

            PreferencesNavigationBarStyle.CompactFloatingPill -> {
                CompactFloatingPillNavigationBar(
                    availableTabs = availableTabs,
                    selectedTab = selectedTab,
                    labelMode = config.labelMode,
                    onTabSelected = handleTabClick,
                    applyWindowInsets = applyWindowInsets,
                    onLayoutError = onStyleError
                )
            }

            PreferencesNavigationBarStyle.DockedTopIndicator -> {
                DockedTopIndicatorNavigationBar(
                    availableTabs = availableTabs,
                    selectedTab = selectedTab,
                    labelMode = config.labelMode,
                    onTabSelected = handleTabClick,
                    applyWindowInsets = applyWindowInsets,
                    onLayoutError = onStyleError
                )
            }

            PreferencesNavigationBarStyle.FloatingGlass -> {
                FloatingGlassNavigationBar(
                    availableTabs = availableTabs,
                    selectedTab = selectedTab,
                    labelMode = config.labelMode,
                    onTabSelected = handleTabClick,
                    applyWindowInsets = applyWindowInsets,
                    onLayoutError = onStyleError
                )
            }
        }
    }
}

private fun indicatorFloatSpringSpec(reducedMotion: Boolean) = if (reducedMotion) {
    snap<Float>()
} else {
    spring(dampingRatio = 0.82f, stiffness = 460f)
}

private fun shouldShowLabel(
    labelMode: PreferencesNavigationBarLabelMode,
    isSelected: Boolean
): Boolean = when (labelMode) {
    PreferencesNavigationBarLabelMode.Always -> true
    PreferencesNavigationBarLabelMode.ActiveOnly -> isSelected
    PreferencesNavigationBarLabelMode.Never -> false
}

/**
 * Intrinsic-safe layout for equal-width navigation bar styles.
 * Replaces BoxWithConstraints (SubcomposeLayout) so intrinsic height/width queries
 * inside dialogs or scrollable columns never throw.
 */
@Composable
private fun EqualSlotBarLayout(
    tabCount: Int,
    animatedIndex: Float,
    onLayoutError: () -> Unit,
    modifier: Modifier = Modifier,
    indicatorWidth: (slotWidthPx: Int) -> Int = { it },
    indicatorHeight: (barHeightPx: Int) -> Int = { it },
    indicatorTopY: (barHeightPx: Int, indHeightPx: Int) -> Int = { _, _ -> 0 },
    indicator: @Composable () -> Unit,
    tabsContent: @Composable () -> Unit
) {
    Layout(
        content = {
            indicator()
            tabsContent()
        },
        modifier = modifier
    ) { measurables, constraints ->
        try {
            val safeTabCount = tabCount.coerceAtLeast(1)
            val totalWidth = if (constraints.hasBoundedWidth) {
                constraints.maxWidth
            } else {
                constraints.minWidth.coerceAtLeast(safeTabCount * 48.dp.roundToPx())
            }
            val tabsPlaceable = measurables[1].measure(
                constraints.copy(minWidth = totalWidth, maxWidth = totalWidth)
            )
            val barHeight = tabsPlaceable.height.coerceAtLeast(constraints.minHeight)
            val slotWidth = totalWidth.toFloat() / safeTabCount
            val indWidth = indicatorWidth(slotWidth.roundToInt()).coerceIn(0, totalWidth)
            val indHeight = indicatorHeight(barHeight).coerceIn(0, barHeight)
            val indPlaceable = measurables[0].measure(
                Constraints.fixed(indWidth, indHeight)
            )
            val indX = (slotWidth * animatedIndex + (slotWidth - indWidth) / 2f)
                .roundToInt()
                .coerceIn(0, (totalWidth - indWidth).coerceAtLeast(0))
            val indY = indicatorTopY(barHeight, indHeight)
                .coerceIn(0, (barHeight - indHeight).coerceAtLeast(0))

            layout(totalWidth, barHeight) {
                indPlaceable.placeRelative(indX, indY)
                tabsPlaceable.placeRelative(0, 0)
            }
        } catch (_: Throwable) {
            onLayoutError()
            layout(constraints.minWidth.coerceAtLeast(0), constraints.minHeight.coerceAtLeast(0)) {}
        }
    }
}

private fun normalizeWidths(
    rawWidths: FloatArray,
    totalWidth: Int,
    selectedIndex: Int
): IntArray {
    val count = rawWidths.size
    if (count == 0) return IntArray(0)
    val sum = rawWidths.sum().coerceAtLeast(1f)
    val result = IntArray(count)
    var assigned = 0
    for (i in 0 until count) {
        val w = (rawWidths[i] / sum * totalWidth).roundToInt().coerceAtLeast(0)
        result[i] = w
        assigned += w
    }
    val delta = totalWidth - assigned
    if (delta != 0) {
        val target = selectedIndex.coerceIn(0, count - 1)
        result[target] = (result[target] + delta).coerceAtLeast(0)
    }
    return result
}

// Style 1: Floating island (default)
@Composable
private fun FloatingIslandNavigationBar(
    availableTabs: List<HomeScreenTab>,
    selectedTab: HomeScreenTab,
    labelMode: PreferencesNavigationBarLabelMode,
    onTabSelected: (HomeScreenTab) -> Unit,
    applyWindowInsets: Boolean,
    onLayoutError: () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val selectedIndex = availableTabs.indexOf(selectedTab).coerceAtLeast(0)
    val hasLabels = labelMode != PreferencesNavigationBarLabelMode.Never
    val barHeight = if (hasLabels) 60.dp else 52.dp
    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = indicatorFloatSpringSpec(reducedMotion),
        label = "islandIndicatorIndex"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (applyWindowInsets) Modifier.windowInsetsPadding(NavigationBarDefaults.windowInsets) else Modifier)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = 8.dp,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            )
        ) {
            EqualSlotBarLayout(
                tabCount = availableTabs.size,
                animatedIndex = animatedIndex,
                onLayoutError = onLayoutError,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp)
                    .height(barHeight),
                indicator = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 2.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    )
                },
                tabsContent = {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        availableTabs.forEach { tab ->
                            val isSelected = tab == selectedTab
                            val interactionSource = remember { MutableInteractionSource() }
                            val contentColor by animateColorAsState(
                                targetValue = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                animationSpec = Motion.tweenSpec(Motion.FastDurationMs),
                                label = "islandTabColor"
                            )
                            val showLabel = shouldShowLabel(labelMode, isSelected)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(horizontal = 2.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .pressScale(interactionSource, pressedScale = 0.92f)
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = LocalIndication.current,
                                        onClick = { onTabSelected(tab) }
                                    )
                                    .testTag(tab.buttonTestTag),
                                contentAlignment = Alignment.Center
                            ) {
                                CompositionLocalProvider(LocalContentColor provides contentColor) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 2.dp)
                                    ) {
                                        tab.iconContent(isSelected)
                                        AnimatedNavBarLabel(
                                            visible = showLabel,
                                            text = resolveString(tab.titleResolver),
                                            color = contentColor,
                                            isSelected = isSelected,
                                            reducedMotion = reducedMotion,
                                            topPadding = 2.dp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}

// Style 2: Classic docked Material 3 bar with labels
@Composable
private fun ClassicDockedNavigationBar(
    availableTabs: List<HomeScreenTab>,
    selectedTab: HomeScreenTab,
    labelMode: PreferencesNavigationBarLabelMode,
    onTabSelected: (HomeScreenTab) -> Unit,
    applyWindowInsets: Boolean,
    onLayoutError: () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val selectedIndex = availableTabs.indexOf(selectedTab).coerceAtLeast(0)
    val hasLabels = labelMode != PreferencesNavigationBarLabelMode.Never
    val contentHeight = if (hasLabels) 68.dp else 58.dp
    val pillHeight = 32.dp
    val density = LocalDensity.current
    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = indicatorFloatSpringSpec(reducedMotion),
        label = "classicDockedPillIndex"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            )

            EqualSlotBarLayout(
                tabCount = availableTabs.size,
                animatedIndex = animatedIndex,
                onLayoutError = onLayoutError,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (applyWindowInsets) Modifier.windowInsetsPadding(NavigationBarDefaults.windowInsets) else Modifier)
                    .padding(horizontal = 4.dp)
                    .height(contentHeight),
                indicatorWidth = { slotWidthPx ->
                    with(density) {
                        (slotWidthPx - 8.dp.roundToPx()).coerceIn(36.dp.roundToPx(), 56.dp.roundToPx())
                    }
                },
                indicatorHeight = { with(density) { pillHeight.roundToPx() } },
                indicatorTopY = { barHeightPx, indHeightPx ->
                    if (hasLabels) {
                        with(density) { 8.dp.roundToPx() }
                    } else {
                        (barHeightPx - indHeightPx) / 2
                    }
                },
                indicator = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    )
                },
                tabsContent = {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        availableTabs.forEach { tab ->
                            val isSelected = tab == selectedTab
                            val interactionSource = remember { MutableInteractionSource() }
                            val iconColor by animateColorAsState(
                                targetValue = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                animationSpec = Motion.tweenSpec(Motion.FastDurationMs),
                                label = "classicDockedIconColor"
                            )
                            val labelColor by animateColorAsState(
                                targetValue = if (isSelected) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                animationSpec = Motion.tweenSpec(Motion.FastDurationMs),
                                label = "classicDockedLabelColor"
                            )
                            val showLabel = shouldShowLabel(labelMode, isSelected)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .pressScale(interactionSource, pressedScale = 0.94f)
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = null,
                                        onClick = { onTabSelected(tab) }
                                    )
                                    .testTag(tab.buttonTestTag),
                                contentAlignment = if (hasLabels) Alignment.TopCenter else Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = if (hasLabels) Arrangement.Top else Arrangement.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = if (hasLabels) 8.dp else 0.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.height(pillHeight),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CompositionLocalProvider(LocalContentColor provides iconColor) {
                                            tab.iconContent(isSelected)
                                        }
                                    }
                                    AnimatedNavBarLabel(
                                        visible = showLabel,
                                        text = resolveString(tab.titleResolver),
                                        color = labelColor,
                                        isSelected = isSelected,
                                        reducedMotion = reducedMotion,
                                        topPadding = 4.dp,
                                        horizontalPadding = 2.dp
                                    )
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}

// Style 3: Docked, icon only, active tab shows its label next to the icon in a pill
@Composable
private fun DockedActivePillNavigationBar(
    availableTabs: List<HomeScreenTab>,
    selectedTab: HomeScreenTab,
    labelMode: PreferencesNavigationBarLabelMode,
    onTabSelected: (HomeScreenTab) -> Unit,
    applyWindowInsets: Boolean,
    onLayoutError: () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val selectedIndex = availableTabs.indexOf(selectedTab).coerceAtLeast(0)
    val expandActive = labelMode != PreferencesNavigationBarLabelMode.Never
    val contentHeight = if (labelMode == PreferencesNavigationBarLabelMode.Always) 64.dp else 60.dp
    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = indicatorFloatSpringSpec(reducedMotion),
        label = "activePillIndex"
    )
    val tabProgresses = availableTabs.indices.map { index ->
        animateFloatAsState(
            targetValue = if (index == selectedIndex) 1f else 0f,
            animationSpec = indicatorFloatSpringSpec(reducedMotion),
            label = "activePillSlotProgress_$index"
        ).value
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            )

            Layout(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (applyWindowInsets) Modifier.windowInsetsPadding(NavigationBarDefaults.windowInsets) else Modifier)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .height(contentHeight - 12.dp),
                content = {
                    // Child 0: Sliding active pill
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 2.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    )

                    // Children 1..N: Tabs
                    availableTabs.forEachIndexed { index, tab ->
                        val isSelected = index == selectedIndex
                        val interactionSource = remember { MutableInteractionSource() }
                        val contentColor by animateColorAsState(
                            targetValue = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            animationSpec = Motion.tweenSpec(Motion.FastDurationMs),
                            label = "activePillColor_$index"
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 2.dp)
                                .clip(CircleShape)
                                .pressScale(interactionSource, pressedScale = 0.94f)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = LocalIndication.current,
                                    onClick = { onTabSelected(tab) }
                                )
                                .testTag(tab.buttonTestTag),
                            contentAlignment = Alignment.Center
                        ) {
                            CompositionLocalProvider(LocalContentColor provides contentColor) {
                                if (isSelected && expandActive) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        tab.iconContent(true)
                                        Spacer(Modifier.width(6.dp))
                                        NavBarLabel(
                                            text = resolveString(tab.titleResolver),
                                            color = contentColor,
                                            fontWeight = FontWeight.SemiBold,
                                            maxFontSize = 12.sp,
                                            minFontSize = 8.sp,
                                            textAlign = TextAlign.Start,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                    }
                                } else if (!isSelected && labelMode == PreferencesNavigationBarLabelMode.Always) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 2.dp)
                                    ) {
                                        tab.iconContent(false)
                                        NavBarLabel(
                                            text = resolveString(tab.titleResolver),
                                            color = contentColor,
                                            fontWeight = FontWeight.Medium,
                                            maxFontSize = 10.sp,
                                            minFontSize = 7.5.sp,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 1.dp)
                                        )
                                    }
                                } else {
                                    tab.iconContent(isSelected)
                                }
                            }
                        }
                    }
                }
            ) { measurables, constraints ->
                try {
                    val tabCount = (measurables.size - 1).coerceAtLeast(1)
                    val totalWidth = if (constraints.hasBoundedWidth) {
                        constraints.maxWidth
                    } else {
                        constraints.minWidth.coerceAtLeast(tabCount * 56.dp.roundToPx())
                    }
                    val barHeight = if (constraints.hasBoundedHeight) {
                        constraints.maxHeight
                    } else {
                        (contentHeight - 12.dp).roundToPx()
                    }.coerceAtLeast(1)

                    val inactiveTargetPx: Float
                    val activeTargetPx: Float
                    if (expandActive && tabCount > 1) {
                        val minSlotPx = 48.dp.toPx()
                        val maxRemaining = totalWidth - minSlotPx * (tabCount - 1)
                        if (maxRemaining >= 88.dp.toPx()) {
                            inactiveTargetPx = ((totalWidth - maxRemaining.coerceAtMost(132.dp.toPx())) / (tabCount - 1))
                                .coerceAtLeast(minSlotPx)
                            activeTargetPx = (totalWidth - inactiveTargetPx * (tabCount - 1))
                                .coerceAtLeast(minSlotPx)
                        } else {
                            inactiveTargetPx = totalWidth / (tabCount + 0.7f)
                            activeTargetPx = (totalWidth - inactiveTargetPx * (tabCount - 1)).coerceAtLeast(1f)
                        }
                    } else {
                        inactiveTargetPx = totalWidth.toFloat() / tabCount
                        activeTargetPx = inactiveTargetPx
                    }

                    val rawWidths = FloatArray(tabCount) { i ->
                        val p = tabProgresses.getOrElse(i) { 0f }
                        inactiveTargetPx + (activeTargetPx - inactiveTargetPx) * p
                    }
                    val tabWidths = normalizeWidths(rawWidths, totalWidth, selectedIndex)

                    val indWidth = activeTargetPx.roundToInt().coerceIn(0, totalWidth)
                    val indPlaceable = measurables[0].measure(Constraints.fixed(indWidth, barHeight))
                    val tabPlaceables = List(tabCount) { i ->
                        measurables[i + 1].measure(Constraints.fixed(tabWidths[i], barHeight))
                    }
                    val indX = (inactiveTargetPx * animatedIndex)
                        .roundToInt()
                        .coerceIn(0, (totalWidth - indWidth).coerceAtLeast(0))

                    layout(totalWidth, barHeight) {
                        indPlaceable.placeRelative(indX, 0)
                        var x = 0
                        tabPlaceables.forEach { placeable ->
                            placeable.placeRelative(x, 0)
                            x += placeable.width
                        }
                    }
                } catch (_: Throwable) {
                    onLayoutError()
                    layout(constraints.minWidth.coerceAtLeast(0), constraints.minHeight.coerceAtLeast(0)) {}
                }
            }
        }
    }
}

// Style 4: Compact floating pill with icons only, narrower, centered
@Composable
private fun CompactFloatingPillNavigationBar(
    availableTabs: List<HomeScreenTab>,
    selectedTab: HomeScreenTab,
    labelMode: PreferencesNavigationBarLabelMode,
    onTabSelected: (HomeScreenTab) -> Unit,
    applyWindowInsets: Boolean,
    onLayoutError: () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val selectedIndex = availableTabs.indexOf(selectedTab).coerceAtLeast(0)
    val outerPad = 4.dp
    val pillHeight = if (labelMode == PreferencesNavigationBarLabelMode.Always) 54.dp else 48.dp
    val outerShape = if (labelMode == PreferencesNavigationBarLabelMode.Always) {
        RoundedCornerShape(26.dp)
    } else {
        CircleShape
    }
    val itemShape = if (labelMode == PreferencesNavigationBarLabelMode.Always) {
        RoundedCornerShape(22.dp)
    } else {
        CircleShape
    }

    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = indicatorFloatSpringSpec(reducedMotion),
        label = "compactPillIndex"
    )
    val tabProgresses = availableTabs.indices.map { index ->
        animateFloatAsState(
            targetValue = if (index == selectedIndex) 1f else 0f,
            animationSpec = indicatorFloatSpringSpec(reducedMotion),
            label = "compactSlotProgress_$index"
        ).value
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (applyWindowInsets) Modifier.windowInsetsPadding(NavigationBarDefaults.windowInsets) else Modifier)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.wrapContentWidth(),
            shape = outerShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = 6.dp,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            )
        ) {
            Layout(
                modifier = Modifier
                    .padding(outerPad)
                    .height(pillHeight),
                content = {
                    // Child 0: Sliding indicator
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(2.dp)
                            .clip(itemShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    )

                    // Children 1..N: Tabs
                    availableTabs.forEachIndexed { index, tab ->
                        val isSelected = index == selectedIndex
                        val interactionSource = remember { MutableInteractionSource() }
                        val contentColor by animateColorAsState(
                            targetValue = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            animationSpec = Motion.tweenSpec(Motion.FastDurationMs),
                            label = "compactPillColor_$index"
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(itemShape)
                                .pressScale(
                                    interactionSource,
                                    pressedScale = if (labelMode == PreferencesNavigationBarLabelMode.Never) 0.90f else 0.92f
                                )
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = LocalIndication.current,
                                    onClick = { onTabSelected(tab) }
                                )
                                .testTag(tab.buttonTestTag),
                            contentAlignment = Alignment.Center
                        ) {
                            CompositionLocalProvider(LocalContentColor provides contentColor) {
                                when (labelMode) {
                                    PreferencesNavigationBarLabelMode.Never -> {
                                        tab.iconContent(isSelected)
                                    }

                                    PreferencesNavigationBarLabelMode.ActiveOnly -> {
                                        if (isSelected) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                tab.iconContent(true)
                                                Spacer(Modifier.width(5.dp))
                                                NavBarLabel(
                                                    text = resolveString(tab.titleResolver),
                                                    color = contentColor,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxFontSize = 11.5.sp,
                                                    minFontSize = 8.sp,
                                                    textAlign = TextAlign.Start,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                            }
                                        } else {
                                            tab.iconContent(false)
                                        }
                                    }

                                    PreferencesNavigationBarLabelMode.Always -> {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 2.dp)
                                        ) {
                                            tab.iconContent(isSelected)
                                            NavBarLabel(
                                                text = resolveString(tab.titleResolver),
                                                color = contentColor,
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                                maxFontSize = 10.sp,
                                                minFontSize = 7.5.sp,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            ) { measurables, constraints ->
                try {
                    val tabCount = (measurables.size - 1).coerceAtLeast(1)
                    val maxAvailable = if (constraints.hasBoundedWidth) {
                        constraints.maxWidth
                    } else {
                        360.dp.roundToPx()
                    }.coerceAtLeast(tabCount)
                    val barHeight = if (constraints.hasBoundedHeight) {
                        constraints.maxHeight
                    } else {
                        pillHeight.roundToPx()
                    }.coerceAtLeast(1)

                    when (labelMode) {
                        PreferencesNavigationBarLabelMode.Never -> {
                            val slotWidth = minOf(48.dp.roundToPx(), maxAvailable / tabCount).coerceAtLeast(1)
                            val totalWidth = (slotWidth * tabCount).coerceIn(constraints.minWidth, maxAvailable)
                            val indWidth = slotWidth.coerceAtMost(totalWidth)
                            val indPlaceable = measurables[0].measure(Constraints.fixed(indWidth, barHeight))
                            val tabPlaceables = List(tabCount) { i ->
                                measurables[i + 1].measure(Constraints.fixed(slotWidth, barHeight))
                            }
                            val indX = (slotWidth * animatedIndex)
                                .roundToInt()
                                .coerceIn(0, (totalWidth - indWidth).coerceAtLeast(0))

                            layout(totalWidth, barHeight) {
                                indPlaceable.placeRelative(indX, 0)
                                var x = 0
                                tabPlaceables.forEach { placeable ->
                                    placeable.placeRelative(x, 0)
                                    x += placeable.width
                                }
                            }
                        }

                        PreferencesNavigationBarLabelMode.ActiveOnly -> {
                            val inactivePx = minOf(
                                48.dp.toPx(),
                                maxAvailable / (tabCount + 1.1f)
                            ).coerceAtLeast(1f)
                            val activePx = minOf(
                                114.dp.toPx(),
                                (maxAvailable - inactivePx * (tabCount - 1)).coerceAtLeast(inactivePx)
                            )
                            val totalWidth = (inactivePx * (tabCount - 1) + activePx)
                                .roundToInt()
                                .coerceIn(constraints.minWidth, maxAvailable)
                            val rawWidths = FloatArray(tabCount) { i ->
                                val p = tabProgresses.getOrElse(i) { 0f }
                                inactivePx + (activePx - inactivePx) * p
                            }
                            val tabWidths = normalizeWidths(rawWidths, totalWidth, selectedIndex)
                            val indWidth = activePx.roundToInt().coerceIn(0, totalWidth)
                            val indPlaceable = measurables[0].measure(Constraints.fixed(indWidth, barHeight))
                            val tabPlaceables = List(tabCount) { i ->
                                measurables[i + 1].measure(Constraints.fixed(tabWidths[i], barHeight))
                            }
                            val indX = (inactivePx * animatedIndex)
                                .roundToInt()
                                .coerceIn(0, (totalWidth - indWidth).coerceAtLeast(0))

                            layout(totalWidth, barHeight) {
                                indPlaceable.placeRelative(indX, 0)
                                var x = 0
                                tabPlaceables.forEach { placeable ->
                                    placeable.placeRelative(x, 0)
                                    x += placeable.width
                                }
                            }
                        }

                        PreferencesNavigationBarLabelMode.Always -> {
                            val targetInnerWidth = minOf(maxAvailable, 376.dp.roundToPx())
                                .coerceAtLeast(tabCount)
                            val slotWidth = (targetInnerWidth / tabCount).coerceAtLeast(1)
                            val totalWidth = (slotWidth * tabCount).coerceIn(constraints.minWidth, maxAvailable)
                            val indWidth = slotWidth.coerceAtMost(totalWidth)
                            val indPlaceable = measurables[0].measure(Constraints.fixed(indWidth, barHeight))
                            val tabPlaceables = List(tabCount) { i ->
                                measurables[i + 1].measure(Constraints.fixed(slotWidth, barHeight))
                            }
                            val indX = (slotWidth * animatedIndex)
                                .roundToInt()
                                .coerceIn(0, (totalWidth - indWidth).coerceAtLeast(0))

                            layout(totalWidth, barHeight) {
                                indPlaceable.placeRelative(indX, 0)
                                var x = 0
                                tabPlaceables.forEach { placeable ->
                                    placeable.placeRelative(x, 0)
                                    x += placeable.width
                                }
                            }
                        }
                    }
                } catch (_: Throwable) {
                    onLayoutError()
                    layout(constraints.minWidth.coerceAtLeast(0), constraints.minHeight.coerceAtLeast(0)) {}
                }
            }
        }
    }
}

// Style 5: Docked bar with a thin top indicator line and filled icon for the active tab
@Composable
private fun DockedTopIndicatorNavigationBar(
    availableTabs: List<HomeScreenTab>,
    selectedTab: HomeScreenTab,
    labelMode: PreferencesNavigationBarLabelMode,
    onTabSelected: (HomeScreenTab) -> Unit,
    applyWindowInsets: Boolean,
    onLayoutError: () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val selectedIndex = availableTabs.indexOf(selectedTab).coerceAtLeast(0)
    val hasLabels = labelMode != PreferencesNavigationBarLabelMode.Never
    val contentHeight = if (hasLabels) 64.dp else 56.dp
    val density = LocalDensity.current
    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = indicatorFloatSpringSpec(reducedMotion),
        label = "topIndicatorIndex"
    )
    val interactionSources = remember(availableTabs) {
        availableTabs.map { MutableInteractionSource() }
    }
    val pressedStates = interactionSources.map { it.collectIsPressedAsState().value }
    val isAnyPressed = pressedStates.any { it }
    val indicatorPressProgress by animateFloatAsState(
        targetValue = if (!reducedMotion && isAnyPressed) 1f else 0f,
        animationSpec = when {
            reducedMotion -> snap()
            isAnyPressed -> tween(durationMillis = 80, easing = Motion.EmphasizedDecelerate)
            else -> tween(durationMillis = 180, easing = Motion.StandardEasing)
        },
        label = "topIndicatorPressProgress"
    )
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colorScheme.surfaceContainerLow,
        tonalElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (applyWindowInsets) Modifier.windowInsetsPadding(NavigationBarDefaults.windowInsets) else Modifier)
                .height(contentHeight)
        ) {
            // Subtle top divider
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colorScheme.outlineVariant.copy(alpha = 0.45f))
            )

            EqualSlotBarLayout(
                tabCount = availableTabs.size,
                animatedIndex = animatedIndex,
                onLayoutError = onLayoutError,
                modifier = Modifier.fillMaxSize(),
                indicatorWidth = { slotWidthPx ->
                    with(density) {
                        (slotWidthPx - 16.dp.roundToPx()).coerceIn(24.dp.roundToPx(), 40.dp.roundToPx())
                    }
                },
                indicatorHeight = { with(density) { 16.dp.roundToPx() } },
                indicatorTopY = { _, _ -> 0 },
                indicator = {
                    val primaryColor = colorScheme.primary
                    val glowAlpha = if (reducedMotion) 0f else indicatorPressProgress * (if (isDark) 0.42f else 0.30f)
                    val thicknessDp = (3f + 1.5f * indicatorPressProgress).dp
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawBehind {
                                if (glowAlpha > 0.001f) {
                                    drawRect(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                primaryColor.copy(alpha = glowAlpha),
                                                primaryColor.copy(alpha = glowAlpha * 0.35f),
                                                Color.Transparent
                                            ),
                                            center = Offset(size.width / 2f, 0f),
                                            radius = maxOf(size.width * 0.65f, size.height)
                                        )
                                    )
                                }
                            },
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(thicknessDp)
                                .clip(RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp))
                                .background(primaryColor)
                        )
                    }
                },
                tabsContent = {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        availableTabs.forEachIndexed { index, tab ->
                            val isSelected = tab == selectedTab
                            val interactionSource = interactionSources[index]
                            val isPressed = pressedStates[index]
                            val pressScale by animateFloatAsState(
                                targetValue = if (!reducedMotion && isPressed) 0.88f else 1f,
                                animationSpec = when {
                                    reducedMotion -> snap()
                                    isPressed -> spring(dampingRatio = 0.75f, stiffness = 400f)
                                    else -> spring(dampingRatio = 0.55f, stiffness = 480f)
                                },
                                label = "topIndicatorPressScale"
                            )
                            var wasSelected by remember { mutableStateOf(isSelected) }
                            val iconPopScale = remember { Animatable(1f) }
                            LaunchedEffect(isSelected, reducedMotion) {
                                if (isSelected && !wasSelected && !reducedMotion) {
                                    iconPopScale.snapTo(0.85f)
                                    iconPopScale.animateTo(
                                        targetValue = 1f,
                                        animationSpec = keyframes {
                                            durationMillis = 250
                                            0.85f at 0
                                            1.05f at 140 using FastOutSlowInEasing
                                            1.0f at 250 using FastOutSlowInEasing
                                        }
                                    )
                                } else if (!isSelected || reducedMotion) {
                                    iconPopScale.snapTo(1f)
                                }
                                wasSelected = isSelected
                            }
                            val contentColor by animateColorAsState(
                                targetValue = if (isSelected) {
                                    colorScheme.primary
                                } else {
                                    colorScheme.onSurfaceVariant
                                },
                                animationSpec = Motion.tweenSpec(Motion.FastDurationMs),
                                label = "topIndicatorTabColor"
                            )
                            val showLabel = shouldShowLabel(labelMode, isSelected)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .heightIn(min = 48.dp)
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = null,
                                        onClick = { onTabSelected(tab) }
                                    )
                                    .testTag(tab.buttonTestTag),
                                contentAlignment = Alignment.Center
                            ) {
                                CompositionLocalProvider(LocalContentColor provides contentColor) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 2.dp, vertical = 4.dp)
                                            .graphicsLayer {
                                                scaleX = pressScale
                                                scaleY = pressScale
                                            }
                                    ) {
                                        Box(
                                            modifier = Modifier.graphicsLayer {
                                                scaleX = iconPopScale.value
                                                scaleY = iconPopScale.value
                                            },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            tab.iconContent(isSelected)
                                        }
                                        AnimatedNavBarLabel(
                                            visible = showLabel,
                                            text = resolveString(tab.titleResolver),
                                            color = contentColor,
                                            isSelected = isSelected,
                                            reducedMotion = reducedMotion,
                                            topPadding = 3.dp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}

// Style 6: Full-width floating glass-like bar (translucent surface, no heavy shadow)
@Composable
private fun FloatingGlassNavigationBar(
    availableTabs: List<HomeScreenTab>,
    selectedTab: HomeScreenTab,
    labelMode: PreferencesNavigationBarLabelMode,
    onTabSelected: (HomeScreenTab) -> Unit,
    applyWindowInsets: Boolean,
    onLayoutError: () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val selectedIndex = availableTabs.indexOf(selectedTab).coerceAtLeast(0)
    val hasLabels = labelMode != PreferencesNavigationBarLabelMode.Never
    val barHeight = if (hasLabels) 60.dp else 52.dp
    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = indicatorFloatSpringSpec(reducedMotion),
        label = "glassIndicatorIndex"
    )

    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f
    val isOled = colorScheme.background.luminance() < 0.015f

    val glassBaseColor = colorScheme.surfaceContainerHigh.copy(
        alpha = when {
            isOled -> 0.84f
            isDark -> 0.74f
            else -> 0.80f
        }
    )
    val glassHighlight = Brush.verticalGradient(
        colors = listOf(
            colorScheme.onSurface.copy(alpha = if (isDark) 0.07f else 0.05f),
            Color.Transparent
        )
    )
    val glassBorderColor = colorScheme.outlineVariant.copy(
        alpha = if (isOled) 0.75f else 0.55f
    )
    val indicatorFill = colorScheme.primary.copy(alpha = if (isDark) 0.18f else 0.14f)
    val indicatorBorder = colorScheme.primary.copy(alpha = if (isDark) 0.34f else 0.24f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (applyWindowInsets) Modifier.windowInsetsPadding(NavigationBarDefaults.windowInsets) else Modifier)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        val barShape = RoundedCornerShape(24.dp)
        val indicatorShape = RoundedCornerShape(19.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(barShape)
                .background(glassBaseColor)
                .background(glassHighlight)
                .border(width = 1.dp, color = glassBorderColor, shape = barShape)
        ) {
            EqualSlotBarLayout(
                tabCount = availableTabs.size,
                animatedIndex = animatedIndex,
                onLayoutError = onLayoutError,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp)
                    .height(barHeight),
                indicator = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 2.dp)
                            .clip(indicatorShape)
                            .background(indicatorFill)
                            .border(width = 1.dp, color = indicatorBorder, shape = indicatorShape)
                    )
                },
                tabsContent = {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        availableTabs.forEach { tab ->
                            val isSelected = tab == selectedTab
                            val interactionSource = remember { MutableInteractionSource() }
                            val contentColor by animateColorAsState(
                                targetValue = if (isSelected) {
                                    colorScheme.primary
                                } else {
                                    colorScheme.onSurfaceVariant
                                },
                                animationSpec = Motion.tweenSpec(Motion.FastDurationMs),
                                label = "glassTabColor"
                            )
                            val showLabel = shouldShowLabel(labelMode, isSelected)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .heightIn(min = 48.dp)
                                    .padding(horizontal = 2.dp)
                                    .clip(indicatorShape)
                                    .pressScale(interactionSource, pressedScale = 0.93f)
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = LocalIndication.current,
                                        onClick = { onTabSelected(tab) }
                                    )
                                    .testTag(tab.buttonTestTag),
                                contentAlignment = Alignment.Center
                            ) {
                                CompositionLocalProvider(LocalContentColor provides contentColor) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 2.dp)
                                    ) {
                                        tab.iconContent(isSelected)
                                        AnimatedNavBarLabel(
                                            visible = showLabel,
                                            text = resolveString(tab.titleResolver),
                                            color = contentColor,
                                            isSelected = isSelected,
                                            reducedMotion = reducedMotion,
                                            topPadding = 2.dp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun AnimatedNavBarLabel(
    visible: Boolean,
    text: String,
    color: Color,
    isSelected: Boolean,
    reducedMotion: Boolean,
    topPadding: Dp = 2.dp,
    horizontalPadding: Dp = 0.dp
) {
    AnimatedVisibility(
        visible = visible,
        enter = if (reducedMotion) {
            fadeIn(snap())
        } else {
            fadeIn(Motion.tweenSpec(Motion.FastDurationMs)) + expandVertically(
                animationSpec = Motion.tweenSpec(Motion.FastDurationMs)
            )
        },
        exit = if (reducedMotion) {
            fadeOut(snap())
        } else {
            fadeOut(Motion.tweenSpec(100)) + shrinkVertically(
                animationSpec = Motion.tweenSpec(100)
            )
        }
    ) {
        NavBarLabel(
            text = text,
            color = color,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topPadding, start = horizontalPadding, end = horizontalPadding)
        )
    }
}

/**
 * Single-line auto-sizing label that scales down cleanly so long German/Russian labels
 * (e.g. "Einstellungen", "Статистика") are never clipped or truncated with ellipsis.
 * Uses onSizeChanged instead of BoxWithConstraints so intrinsic measurements are always safe.
 */
@Composable
private fun NavBarLabel(
    text: String,
    color: Color,
    fontWeight: FontWeight,
    modifier: Modifier = Modifier,
    maxFontSize: TextUnit = 11.sp,
    minFontSize: TextUnit = 7.5.sp,
    textAlign: TextAlign = TextAlign.Center
) {
    val currentDensity = LocalDensity.current
    val clampedDensity = remember(currentDensity) {
        Density(
            density = currentDensity.density,
            fontScale = currentDensity.fontScale.coerceAtMost(1.15f)
        )
    }
    val baseStyle = MaterialTheme.typography.labelSmall.copy(
        fontWeight = fontWeight,
        letterSpacing = 0.sp
    )
    val textMeasurer = rememberTextMeasurer()
    var maxWidthPx by remember { mutableStateOf(0) }

    CompositionLocalProvider(LocalDensity provides clampedDensity) {
        val fittedFontSize = remember(text, maxWidthPx, baseStyle, maxFontSize, minFontSize, clampedDensity) {
            if (maxWidthPx <= 0) {
                maxFontSize
            } else {
                try {
                    var sizeSp = maxFontSize.value
                    val minSp = minFontSize.value
                    while (sizeSp > minSp) {
                        val measured = textMeasurer.measure(
                            text = text,
                            style = baseStyle.copy(fontSize = sizeSp.sp, lineHeight = (sizeSp + 2f).sp),
                            maxLines = 1,
                            softWrap = false,
                            constraints = Constraints(maxWidth = Constraints.Infinity)
                        )
                        if (measured.size.width <= maxWidthPx + 1) break
                        sizeSp = (sizeSp - 0.5f).coerceAtLeast(minSp)
                    }
                    sizeSp.sp
                } catch (_: Throwable) {
                    minFontSize
                }
            }
        }

        Box(
            modifier = modifier.onSizeChanged { size ->
                if (size.width != maxWidthPx) {
                    maxWidthPx = size.width
                }
            },
            contentAlignment = if (textAlign == TextAlign.Start) Alignment.CenterStart else Alignment.Center
        ) {
            Text(
                text = text,
                color = color,
                style = baseStyle.copy(
                    fontSize = fittedFontSize,
                    lineHeight = (fittedFontSize.value + 2f).sp
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                textAlign = textAlign
            )
        }
    }
}
