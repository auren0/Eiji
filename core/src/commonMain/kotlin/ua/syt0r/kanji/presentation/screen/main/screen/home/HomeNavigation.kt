package ua.syt0r.kanji.presentation.screen.main.screen.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.snapSizeTransform
import ua.syt0r.kanji.presentation.screen.main.MainNavigationState

@Stable
interface HomeNavigationState {
    val selectedTab: State<HomeScreenTab>
    fun navigate(tab: HomeScreenTab)
}

@Composable
expect fun rememberHomeNavigationState(defaultTab: HomeScreenTab): HomeNavigationState

@Composable
expect fun HomeNavigationContent(
    homeNavigationState: HomeNavigationState,
    mainNavigationState: MainNavigationState
)


@Composable
fun rememberMultiplatformHomeNavigationState(defaultTab: HomeScreenTab): HomeNavigationState {
    val tabState = rememberSaveable { mutableStateOf<HomeScreenTab>(defaultTab) }
    return rememberSaveable { MultiplatformHomeNavigationState(tabState) }
}

class MultiplatformHomeNavigationState(
    override val selectedTab: MutableState<HomeScreenTab>
) : HomeNavigationState {
    override fun navigate(tab: HomeScreenTab) {
        selectedTab.value = tab
    }
}

@Composable
fun MultiplatformHomeNavigationContent(
    homeNavigationState: HomeNavigationState,
    mainNavigationState: MainNavigationState
) {
    homeNavigationState as MultiplatformHomeNavigationState

    val stateHolder = rememberSaveableStateHolder()
    val reducedMotion = LocalReducedMotion.current

    AnimatedContent(
        targetState = homeNavigationState.selectedTab.value,
        transitionSpec = {
            if (reducedMotion) {
                (fadeIn(snap()) togetherWith fadeOut(snap())) using snapSizeTransform()
            } else {
                val forward = targetState.ordinal >= initialState.ordinal
                val enterDuration = Motion.StandardDurationMs
                val exitDuration = Motion.FastDurationMs
                val enterSlide = slideInHorizontally(
                    animationSpec = tween(enterDuration, easing = Motion.EmphasizedDecelerate)
                ) { fullWidth -> if (forward) fullWidth / 14 else -fullWidth / 14 }
                val exitSlide = slideOutHorizontally(
                    animationSpec = tween(exitDuration, easing = Motion.StandardEasing)
                ) { fullWidth -> if (forward) -fullWidth / 18 else fullWidth / 18 }

                ((fadeIn(tween(enterDuration, easing = Motion.EmphasizedDecelerate)) + enterSlide) togetherWith
                    (fadeOut(tween(exitDuration, easing = Motion.StandardEasing)) + exitSlide)) using
                    snapSizeTransform()
            }
        },
        modifier = Modifier.fillMaxSize(),
        label = "HomeTabTransition"
    ) { tab ->
        stateHolder.SaveableStateProvider(tab.name) {
            tab.content(mainNavigationState)
        }
    }

}
