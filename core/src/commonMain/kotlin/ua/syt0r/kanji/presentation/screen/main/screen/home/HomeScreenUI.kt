package ua.syt0r.kanji.presentation.screen.main.screen.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowSync
import io.github.composefluent.icons.regular.Checkmark
import io.github.composefluent.icons.regular.Handshake
import io.github.composefluent.icons.regular.PanelLeftContract
import io.github.composefluent.icons.regular.PanelLeftExpand
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import ua.syt0r.kanji.PlatformFeature
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.extraColorScheme
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.ui.Icon
import ua.syt0r.kanji.presentation.common.ui.LocalOrientation
import ua.syt0r.kanji.presentation.common.ui.Orientation
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.dashboard_common.IndicatorCircle

private val SponsorIcon: ImageVector = Icons.Regular.Handshake

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenUI(
    availableTabs: List<HomeScreenTab>,
    selectedTabState: State<HomeScreenTab>,
    syncIconState: State<SyncIconState>,
    onTabSelected: (HomeScreenTab) -> Unit,
    onSyncButtonClick: () -> Unit,
    onSponsorButtonClick: () -> Unit,
    screenTabContent: @Composable () -> Unit
) {

    if (LocalOrientation.current == Orientation.Landscape) {
        Row(
            modifier = Modifier.fillMaxSize()
        ) {
            DesktopNavigationRail(
                availableTabs = availableTabs,
                selectedTab = selectedTabState.value,
                syncIconState = syncIconState,
                onTabSelected = onTabSelected,
                onSyncButtonClick = onSyncButtonClick,
                onSponsorButtonClick = onSponsorButtonClick
            )

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            )

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                screenTabContent.invoke()
            }
        }
    } else {
        val reducedMotion = LocalReducedMotion.current
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        AnimatedContent(
                            targetState = selectedTabState.value,
                            transitionSpec = {
                                Motion.fadeTransition(
                                    ms = Motion.FastDurationMs,
                                    reducedMotion = reducedMotion
                                )
                            },
                            label = "TopBarTabTitle"
                        ) { tab ->
                            Text(
                                text = resolveString(tab.titleResolver),
                                modifier = Modifier.fillMaxWidth().wrapContentWidth()
                            )
                        }
                    },
                    actions = {
                        SyncButton(
                            state = syncIconState,
                            onClick = onSyncButtonClick
                        )
                        if (!PlatformFeature.supported) return@CenterAlignedTopAppBar
                        IconButton(onClick = onSponsorButtonClick) {
                            Icon(SponsorIcon, null)
                        }
                    }
                )
            },
            bottomBar = {
                FloatingIslandNavigationBar(
                    availableTabs = availableTabs,
                    selectedTab = selectedTabState.value,
                    onTabSelected = onTabSelected
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .consumeWindowInsets(paddingValues)
                    .clipToBounds()
            ) {
                screenTabContent.invoke()
            }
        }
    }

}

@Composable
private fun FloatingIslandNavigationBar(
    availableTabs: List<HomeScreenTab>,
    selectedTab: HomeScreenTab,
    onTabSelected: (HomeScreenTab) -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val selectedIndex = availableTabs.indexOf(selectedTab).coerceAtLeast(0)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(NavigationBarDefaults.windowInsets)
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
                    .height(52.dp)
            ) {
                val tabCount = availableTabs.size.coerceAtLeast(1)
                val slotWidth = maxWidth / tabCount
                val indicatorOffset by animateDpAsState(
                    targetValue = slotWidth * selectedIndex,
                    animationSpec = if (reducedMotion) {
                        snap()
                    } else {
                        spring(dampingRatio = 0.82f, stiffness = 460f)
                    },
                    label = "islandIndicatorOffset"
                )

                // Sliding pill indicator behind tabs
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
                                tab.iconContent(isSelected)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopNavigationRail(
    availableTabs: List<HomeScreenTab>,
    selectedTab: HomeScreenTab,
    syncIconState: State<SyncIconState>,
    onTabSelected: (HomeScreenTab) -> Unit,
    onSyncButtonClick: () -> Unit,
    onSponsorButtonClick: () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    var expanded by rememberSaveable { mutableStateOf(false) }

    val railWidth by animateDpAsState(
        targetValue = if (expanded) 212.dp else 72.dp,
        animationSpec = Motion.tweenSpec(
            ms = Motion.StandardDurationMs,
            easing = Motion.EmphasizedDecelerate
        ),
        label = "railWidth"
    )

    val itemHeight = 48.dp
    val itemSpacing = 6.dp
    val itemStep = itemHeight + itemSpacing
    val selectedIndex = availableTabs.indexOf(selectedTab).coerceAtLeast(0)
    val indicatorOffsetY by animateDpAsState(
        targetValue = itemStep * selectedIndex,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            spring(dampingRatio = 0.82f, stiffness = 460f)
        },
        label = "railIndicatorOffset"
    )

    Surface(
        modifier = Modifier
            .fillMaxHeight()
            .width(railWidth),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 14.dp)
        ) {
            // Top toggle + app name when expanded
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(
                            imageVector = if (expanded) {
                                Icons.Regular.PanelLeftContract
                            } else {
                                Icons.Regular.PanelLeftExpand
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                AnimatedVisibility(
                    visible = expanded,
                    enter = fadeIn(Motion.tweenSpec(Motion.FastDurationMs)),
                    exit = fadeOut(Motion.tweenSpec(100))
                ) {
                    Text(
                        text = resolveString { appName },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 4.dp, end = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tab items with sliding indicator
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                Box(
                    modifier = Modifier
                        .offset(y = indicatorOffsetY)
                        .fillMaxWidth()
                        .height(itemHeight)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 3.dp)
                            .width(3.dp)
                            .height(22.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(itemSpacing)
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
                            label = "railTabColor"
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(itemHeight)
                                .clip(RoundedCornerShape(14.dp))
                                .pressScale(interactionSource, pressedScale = 0.96f)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = LocalIndication.current,
                                    onClick = { onTabSelected(tab) }
                                )
                                .testTag(tab.buttonTestTag),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CompositionLocalProvider(LocalContentColor provides contentColor) {
                                Box(
                                    modifier = Modifier.size(48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    tab.iconContent(isSelected)
                                }

                                AnimatedVisibility(
                                    visible = expanded,
                                    enter = fadeIn(Motion.tweenSpec(Motion.FastDurationMs)),
                                    exit = fadeOut(Motion.tweenSpec(100))
                                ) {
                                    Text(
                                        text = resolveString(tab.titleResolver),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = contentColor,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(start = 2.dp, end = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Footer actions (Sync + optional Sponsor)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    SyncButton(
                        state = syncIconState,
                        onClick = onSyncButtonClick
                    )
                }

                if (PlatformFeature.supported) {
                    Box(
                        modifier = Modifier.size(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(onClick = onSponsorButtonClick) {
                            Icon(
                                imageVector = SponsorIcon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncButton(
    state: State<SyncIconState>,
    onClick: () -> Unit
) {

    Box(
        modifier = Modifier
    ) {

        IconButton(
            onClick = onClick
        ) {

            val loadingState = remember { derivedStateOf { state.value.loading } }
            val rotation = rememberSyncIconRotation(loadingState)

            Icon(
                imageVector = Icons.Regular.ArrowSync,
                contentDescription = null,
                modifier = Modifier.graphicsLayer { rotationZ = rotation.value }
            )

        }

        AnimatedContent(
            targetState = state.value.indicator,
            transitionSpec = { scaleIn() togetherWith scaleOut() },
            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
        ) {
            when (it) {
                SyncIconIndicator.Disabled,
                SyncIconIndicator.Conflict -> {
                    Box(Modifier.size(10.dp))
                }

                SyncIconIndicator.PendingUpload -> {
                    IndicatorCircle(MaterialTheme.extraColorScheme.due)
                }

                SyncIconIndicator.UpToDate -> {
                    Icon(
                        imageVector = Icons.Regular.Checkmark,
                        contentDescription = null,
                        modifier = Modifier
                            .size(10.dp)
                            .background(
                                color = MaterialTheme.extraColorScheme.success,
                                shape = MaterialTheme.shapes.extraSmall
                            ),
                        tint = MaterialTheme.colorScheme.surface
                    )
                }

                SyncIconIndicator.Canceled -> {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                shape = RoundedCornerShape(2.dp)
                            )
                    )
                }

                SyncIconIndicator.Error -> {
                    IndicatorCircle(MaterialTheme.colorScheme.primary)
                }
            }

        }

    }

}

@Composable
private fun rememberSyncIconRotation(animate: State<Boolean>): Animatable<Float, AnimationVector1D> {
    val rotation = remember { Animatable(360f) }

    LaunchedEffect(Unit) {
        var shouldLoop = false

        val animateLoop = suspend {
            while (shouldLoop) {
                rotation.snapTo(360f)
                rotation.animateTo(0f, tween(2000, 200))
            }
        }

        var animateLoopJob: Job? = null

        snapshotFlow { animate.value }.collect { shouldAnimate ->
            shouldLoop = shouldAnimate
            if (shouldAnimate) {
                val currentJob = animateLoopJob
                if (currentJob == null || currentJob.isCompleted)
                    animateLoopJob = launch { animateLoop() }
            }
        }
    }

    return rotation
}
