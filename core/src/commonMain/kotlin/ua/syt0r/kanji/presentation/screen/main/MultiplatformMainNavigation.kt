package ua.syt0r.kanji.presentation.screen.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import ua.syt0r.kanji.presentation.common.MultiplatformBackHandler
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion

enum class NavigationDirection {
    Forward,
    Backward
}

interface MultiplatformMainNavigationState : MainNavigationState {
    override val currentDestination: State<MainDestination>
    val lastDirection: State<NavigationDirection>
    val stateHolder: SaveableStateHolder
}

@Composable
fun MultiplatformMainNavigation(
    state: MainNavigationState
) {
    state as MultiplatformMainNavigationState

    MultiplatformBackHandler { state.navigateBack() }

    val reducedMotion = LocalReducedMotion.current

    AnimatedContent(
        targetState = state.currentDestination.value,
        contentKey = { it.toString() },
        transitionSpec = {
            if (reducedMotion) {
                fadeIn(snap()) togetherWith fadeOut(snap())
            } else {
                val forward = state.lastDirection.value == NavigationDirection.Forward
                val enterDuration = Motion.ScreenTransitionMs
                val exitDuration = 180
                val enterSlide = slideInHorizontally(
                    animationSpec = tween(enterDuration, easing = Motion.EmphasizedDecelerate)
                ) { fullWidth -> if (forward) fullWidth / 10 else -fullWidth / 10 }
                val exitSlide = slideOutHorizontally(
                    animationSpec = tween(enterDuration, easing = Motion.StandardEasing)
                ) { fullWidth -> if (forward) -fullWidth / 16 else fullWidth / 16 }

                (fadeIn(tween(enterDuration, easing = Motion.EmphasizedDecelerate)) + enterSlide) togetherWith
                    (fadeOut(tween(exitDuration, easing = Motion.StandardEasing)) + exitSlide)
            }
        },
        label = "MainScreenTransition"
    ) { destination ->
        state.stateHolder.SaveableStateProvider(destination.toString()) {
            key(destination) { destination.Content(state) }
        }
    }

}

@Composable
fun rememberMultiplatformMainNavigationState(): MainNavigationState {
    val stack = remember { mutableStateOf<List<MainDestination>>(listOf(MainDestination.Home)) }
    val direction = remember { mutableStateOf(NavigationDirection.Forward) }
    val currentDestinationState = remember { derivedStateOf { stack.value.last() } }

    val stateHolder = rememberSaveableStateHolder()

    return remember {
        object : MultiplatformMainNavigationState {

            override val currentDestination = currentDestinationState
            override val lastDirection = direction
            override val stateHolder: SaveableStateHolder = stateHolder

            override fun navigateBack() {
                val currentStack = stack.value
                if (currentStack.size <= 1) return

                val lastItem = currentStack.last()
                direction.value = NavigationDirection.Backward
                stack.value = currentStack.dropLast(1)
                stateHolder.removeState(lastItem.toString())
            }

            override fun popUpToHome() {
                val itemsToRemove = stack.value.drop(1)
                if (itemsToRemove.isEmpty()) return
                direction.value = NavigationDirection.Backward
                stack.value = stack.value.take(1)
                itemsToRemove.forEach { stateHolder.removeState(it.toString()) }
            }

            override fun navigate(destination: MainDestination) {
                direction.value = NavigationDirection.Forward
                stack.value = stack.value.plus(destination)
            }

            override fun navigateToTop(destination: MainDestination) {
                val currentStack = stack.value
                val destinationIndex = currentStack.indexOfFirst { it::class == destination::class }
                    .takeIf { it != -1 }
                    ?: (currentStack.size - 1)
                direction.value = if (destinationIndex < currentStack.size - 1) {
                    NavigationDirection.Backward
                } else {
                    NavigationDirection.Forward
                }
                stack.value = currentStack.take(destinationIndex).plus(destination)
            }

        }
    }
}
