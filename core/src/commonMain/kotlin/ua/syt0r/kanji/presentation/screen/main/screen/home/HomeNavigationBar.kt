package ua.syt0r.kanji.presentation.screen.main.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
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
import ua.syt0r.kanji.core.user_data.preferences.PreferencesNavigationBarLabelMode
import ua.syt0r.kanji.core.user_data.preferences.PreferencesNavigationBarStyle
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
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
    val hapticFeedback = LocalHapticFeedback.current
    val handleTabClick: (HomeScreenTab) -> Unit = { tab ->
        if (config.hapticEnabled && tab != selectedTab) {
            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        onTabSelected(tab)
    }

    when (config.style) {
        PreferencesNavigationBarStyle.FloatingIsland -> {
            FloatingIslandNavigationBar(
                availableTabs = availableTabs,
                selectedTab = selectedTab,
                labelMode = config.labelMode,
                onTabSelected = handleTabClick,
                applyWindowInsets = applyWindowInsets
            )
        }

        PreferencesNavigationBarStyle.ClassicDocked -> {
            ClassicDockedNavigationBar(
                availableTabs = availableTabs,
                selectedTab = selectedTab,
                labelMode = config.labelMode,
                onTabSelected = handleTabClick,
                applyWindowInsets = applyWindowInsets
            )
        }

        PreferencesNavigationBarStyle.DockedActivePill -> {
            DockedActivePillNavigationBar(
                availableTabs = availableTabs,
                selectedTab = selectedTab,
                labelMode = config.labelMode,
                onTabSelected = handleTabClick,
                applyWindowInsets = applyWindowInsets
            )
        }

        PreferencesNavigationBarStyle.CompactFloatingPill -> {
            CompactFloatingPillNavigationBar(
                availableTabs = availableTabs,
                selectedTab = selectedTab,
                labelMode = config.labelMode,
                onTabSelected = handleTabClick,
                applyWindowInsets = applyWindowInsets
            )
        }

        PreferencesNavigationBarStyle.DockedTopIndicator -> {
            DockedTopIndicatorNavigationBar(
                availableTabs = availableTabs,
                selectedTab = selectedTab,
                labelMode = config.labelMode,
                onTabSelected = handleTabClick,
                applyWindowInsets = applyWindowInsets
            )
        }

        PreferencesNavigationBarStyle.FloatingGlass -> {
            FloatingGlassNavigationBar(
                availableTabs = availableTabs,
                selectedTab = selectedTab,
                labelMode = config.labelMode,
                onTabSelected = handleTabClick,
                applyWindowInsets = applyWindowInsets
            )
        }
    }
}

private fun indicatorSpringSpec(reducedMotion: Boolean) = if (reducedMotion) {
    snap<Dp>()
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

// Style 1: Floating island (current)
@Composable
private fun FloatingIslandNavigationBar(
    availableTabs: List<HomeScreenTab>,
    selectedTab: HomeScreenTab,
    labelMode: PreferencesNavigationBarLabelMode,
    onTabSelected: (HomeScreenTab) -> Unit,
    applyWindowInsets: Boolean
) {
    val reducedMotion = LocalReducedMotion.current
    val selectedIndex = availableTabs.indexOf(selectedTab).coerceAtLeast(0)
    val hasLabels = labelMode != PreferencesNavigationBarLabelMode.Never
    val barHeight = if (hasLabels) 60.dp else 52.dp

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
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp)
                    .height(barHeight)
            ) {
                val tabCount = availableTabs.size.coerceAtLeast(1)
                val slotWidth = maxWidth / tabCount
                val indicatorOffset by animateDpAsState(
                    targetValue = slotWidth * selectedIndex,
                    animationSpec = indicatorSpringSpec(reducedMotion),
                    label = "islandIndicatorOffset"
                )

                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(slotWidth)
                        .fillMaxHeight()
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                )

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
    applyWindowInsets: Boolean
) {
    val reducedMotion = LocalReducedMotion.current
    val selectedIndex = availableTabs.indexOf(selectedTab).coerceAtLeast(0)
    val hasLabels = labelMode != PreferencesNavigationBarLabelMode.Never
    val contentHeight = if (hasLabels) 68.dp else 58.dp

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

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (applyWindowInsets) Modifier.windowInsetsPadding(NavigationBarDefaults.windowInsets) else Modifier)
                    .padding(horizontal = 4.dp)
                    .height(contentHeight)
            ) {
                val tabCount = availableTabs.size.coerceAtLeast(1)
                val slotWidth = maxWidth / tabCount
                val pillWidth = (slotWidth - 8.dp).coerceIn(36.dp, 56.dp)
                val pillHeight = 32.dp
                val pillOffsetX by animateDpAsState(
                    targetValue = slotWidth * selectedIndex + (slotWidth - pillWidth) / 2f,
                    animationSpec = indicatorSpringSpec(reducedMotion),
                    label = "classicDockedPillOffset"
                )
                val pillTopPadding = if (hasLabels) 8.dp else (contentHeight - pillHeight) / 2f

                // Sliding M3 pill behind icon
                Box(
                    modifier = Modifier
                        .offset(x = pillOffsetX, y = pillTopPadding)
                        .width(pillWidth)
                        .height(pillHeight)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                )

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
                                    indication = LocalIndication.current,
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
    applyWindowInsets: Boolean
) {
    val reducedMotion = LocalReducedMotion.current
    val selectedIndex = availableTabs.indexOf(selectedTab).coerceAtLeast(0)
    val expandActive = labelMode != PreferencesNavigationBarLabelMode.Never
    val contentHeight = if (labelMode == PreferencesNavigationBarLabelMode.Always) 64.dp else 60.dp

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

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (applyWindowInsets) Modifier.windowInsetsPadding(NavigationBarDefaults.windowInsets) else Modifier)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .height(contentHeight - 12.dp)
            ) {
                val tabCount = availableTabs.size.coerceAtLeast(1)
                val inactiveTargetWidth: Dp
                val activeTargetWidth: Dp

                if (expandActive && tabCount > 1) {
                    val minSlot = 48.dp
                    val maxRemainingForActive = maxWidth - minSlot * (tabCount - 1)
                    if (maxRemainingForActive >= 88.dp) {
                        inactiveTargetWidth = ((maxWidth - maxRemainingForActive.coerceAtMost(132.dp)) / (tabCount - 1))
                            .coerceAtLeast(minSlot)
                        activeTargetWidth = (maxWidth - inactiveTargetWidth * (tabCount - 1))
                            .coerceAtLeast(minSlot)
                    } else {
                        inactiveTargetWidth = maxWidth / (tabCount + 0.7f)
                        activeTargetWidth = (maxWidth - inactiveTargetWidth * (tabCount - 1))
                    }
                } else {
                    inactiveTargetWidth = maxWidth / tabCount
                    activeTargetWidth = inactiveTargetWidth
                }

                val targetPillX = inactiveTargetWidth * selectedIndex
                val animatedPillX by animateDpAsState(
                    targetValue = targetPillX,
                    animationSpec = indicatorSpringSpec(reducedMotion),
                    label = "activePillX"
                )
                val animatedPillWidth by animateDpAsState(
                    targetValue = activeTargetWidth,
                    animationSpec = indicatorSpringSpec(reducedMotion),
                    label = "activePillWidth"
                )

                // Sliding active pill
                Box(
                    modifier = Modifier
                        .offset(x = animatedPillX)
                        .width(animatedPillWidth)
                        .fillMaxHeight()
                        .padding(horizontal = 2.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    availableTabs.forEachIndexed { index, tab ->
                        val isSelected = index == selectedIndex
                        val interactionSource = remember { MutableInteractionSource() }
                        val slotWidth by animateDpAsState(
                            targetValue = if (isSelected) activeTargetWidth else inactiveTargetWidth,
                            animationSpec = indicatorSpringSpec(reducedMotion),
                            label = "activePillSlotWidth_$index"
                        )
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
                                .width(slotWidth)
                                .fillMaxHeight()
                                .heightIn(min = 48.dp)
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
    applyWindowInsets: Boolean
) {
    val reducedMotion = LocalReducedMotion.current
    val selectedIndex = availableTabs.indexOf(selectedTab).coerceAtLeast(0)
    val tabCount = availableTabs.size.coerceAtLeast(1)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (applyWindowInsets) Modifier.windowInsetsPadding(NavigationBarDefaults.windowInsets) else Modifier)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        val availableWidth = maxWidth
        val outerPad = 4.dp
        val maxInnerWidth = (availableWidth - outerPad * 2).coerceAtLeast(240.dp)

        when (labelMode) {
            PreferencesNavigationBarLabelMode.Never -> {
                val slotWidth = minOf(48.dp, maxInnerWidth / tabCount)
                val pillHeight = 48.dp
                val indicatorOffset by animateDpAsState(
                    targetValue = slotWidth * selectedIndex,
                    animationSpec = indicatorSpringSpec(reducedMotion),
                    label = "compactPillOffset"
                )

                Surface(
                    modifier = Modifier.wrapContentWidth(),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shadowElevation = 6.dp,
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .padding(outerPad)
                            .width(slotWidth * tabCount)
                            .height(pillHeight)
                    ) {
                        Box(
                            modifier = Modifier
                                .offset(x = indicatorOffset)
                                .width(slotWidth)
                                .fillMaxHeight()
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        )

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
                                    label = "compactPillColor"
                                )

                                Box(
                                    modifier = Modifier
                                        .width(slotWidth)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .pressScale(interactionSource, pressedScale = 0.90f)
                                        .clickable(
                                            interactionSource = interactionSource,
                                            indication = LocalIndication.current,
                                            onClick = { onTabSelected(tab) }
                                        )
                                        .testTag(tab.buttonTestTag),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CompositionLocalProvider(LocalContentColor provides contentColor) {
                                        tab.iconContent(isSelected)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            PreferencesNavigationBarLabelMode.ActiveOnly -> {
                val inactiveWidth = minOf(48.dp, maxInnerWidth / (tabCount + 1.1f))
                val activeWidth = minOf(
                    114.dp,
                    (maxInnerWidth - inactiveWidth * (tabCount - 1)).coerceAtLeast(inactiveWidth)
                )
                val totalInnerWidth = inactiveWidth * (tabCount - 1) + activeWidth
                val indicatorOffset by animateDpAsState(
                    targetValue = inactiveWidth * selectedIndex,
                    animationSpec = indicatorSpringSpec(reducedMotion),
                    label = "compactPillActiveOffset"
                )

                Surface(
                    modifier = Modifier.wrapContentWidth(),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shadowElevation = 6.dp,
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .padding(outerPad)
                            .width(totalInnerWidth)
                            .height(48.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .offset(x = indicatorOffset)
                                .width(activeWidth)
                                .fillMaxHeight()
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        )

                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            availableTabs.forEachIndexed { index, tab ->
                                val isSelected = index == selectedIndex
                                val interactionSource = remember { MutableInteractionSource() }
                                val slotWidth by animateDpAsState(
                                    targetValue = if (isSelected) activeWidth else inactiveWidth,
                                    animationSpec = indicatorSpringSpec(reducedMotion),
                                    label = "compactActiveSlot_$index"
                                )
                                val contentColor by animateColorAsState(
                                    targetValue = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    animationSpec = Motion.tweenSpec(Motion.FastDurationMs),
                                    label = "compactActiveColor_$index"
                                )

                                Box(
                                    modifier = Modifier
                                        .width(slotWidth)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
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
                                }
                            }
                        }
                    }
                }
            }

            PreferencesNavigationBarLabelMode.Always -> {
                val targetInnerWidth = minOf(maxInnerWidth, 376.dp)
                val slotWidth = targetInnerWidth / tabCount
                val indicatorOffset by animateDpAsState(
                    targetValue = slotWidth * selectedIndex,
                    animationSpec = indicatorSpringSpec(reducedMotion),
                    label = "compactAlwaysOffset"
                )

                Surface(
                    modifier = Modifier.wrapContentWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shadowElevation = 6.dp,
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .padding(outerPad)
                            .width(targetInnerWidth)
                            .height(54.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .offset(x = indicatorOffset)
                                .width(slotWidth)
                                .fillMaxHeight()
                                .padding(2.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        )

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
                                    label = "compactAlwaysColor"
                                )

                                Box(
                                    modifier = Modifier
                                        .width(slotWidth)
                                        .fillMaxHeight()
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
    applyWindowInsets: Boolean
) {
    val reducedMotion = LocalReducedMotion.current
    val selectedIndex = availableTabs.indexOf(selectedTab).coerceAtLeast(0)
    val hasLabels = labelMode != PreferencesNavigationBarLabelMode.Never
    val contentHeight = if (hasLabels) 64.dp else 56.dp

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 0.dp
    ) {
        BoxWithConstraints(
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
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            )

            val tabCount = availableTabs.size.coerceAtLeast(1)
            val slotWidth = maxWidth / tabCount
            val lineWidth = (slotWidth - 16.dp).coerceIn(24.dp, 40.dp)
            val lineOffsetX by animateDpAsState(
                targetValue = slotWidth * selectedIndex + (slotWidth - lineWidth) / 2f,
                animationSpec = indicatorSpringSpec(reducedMotion),
                label = "topIndicatorOffset"
            )

            // Sliding thin top indicator line
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = lineOffsetX)
                    .width(lineWidth)
                    .height(3.dp)
                    .clip(RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp))
                    .background(MaterialTheme.colorScheme.primary)
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                availableTabs.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val interactionSource = remember { MutableInteractionSource() }
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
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
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 2.dp, vertical = 4.dp)
                            ) {
                                tab.iconContent(isSelected)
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
    }
}

// Style 6: Full-width floating glass-like bar (translucent surface, no heavy shadow)
@Composable
private fun FloatingGlassNavigationBar(
    availableTabs: List<HomeScreenTab>,
    selectedTab: HomeScreenTab,
    labelMode: PreferencesNavigationBarLabelMode,
    onTabSelected: (HomeScreenTab) -> Unit,
    applyWindowInsets: Boolean
) {
    val reducedMotion = LocalReducedMotion.current
    val selectedIndex = availableTabs.indexOf(selectedTab).coerceAtLeast(0)
    val hasLabels = labelMode != PreferencesNavigationBarLabelMode.Never
    val barHeight = if (hasLabels) 60.dp else 52.dp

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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(barShape)
                .background(glassBaseColor)
                .background(glassHighlight)
                .border(width = 1.dp, color = glassBorderColor, shape = barShape)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp)
                    .height(barHeight)
            ) {
                val tabCount = availableTabs.size.coerceAtLeast(1)
                val slotWidth = maxWidth / tabCount
                val indicatorOffset by animateDpAsState(
                    targetValue = slotWidth * selectedIndex,
                    animationSpec = indicatorSpringSpec(reducedMotion),
                    label = "glassIndicatorOffset"
                )
                val indicatorShape = RoundedCornerShape(19.dp)

                // Sliding translucent accent indicator
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(slotWidth)
                        .fillMaxHeight()
                        .padding(horizontal = 2.dp)
                        .clip(indicatorShape)
                        .background(indicatorFill)
                        .border(width = 1.dp, color = indicatorBorder, shape = indicatorShape)
                )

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

    CompositionLocalProvider(LocalDensity provides clampedDensity) {
        BoxWithConstraints(
            modifier = modifier,
            contentAlignment = if (textAlign == TextAlign.Start) Alignment.CenterStart else Alignment.Center
        ) {
            val maxWidthPx = constraints.maxWidth
            val fittedFontSize = remember(text, maxWidthPx, baseStyle, maxFontSize, minFontSize, clampedDensity) {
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
                    if (measured.size.width <= maxWidthPx) break
                    sizeSp = (sizeSp - 0.5f).coerceAtLeast(minSp)
                }
                sizeSp.sp
            }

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
