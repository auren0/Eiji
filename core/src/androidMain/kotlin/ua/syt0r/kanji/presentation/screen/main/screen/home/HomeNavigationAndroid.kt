package ua.syt0r.kanji.presentation.screen.main.screen.home

import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.screen.main.MainNavigationState

@Composable
actual fun rememberHomeNavigationState(defaultTab: HomeScreenTab): HomeNavigationState {
    val navController = rememberNavController()

    val tabState = rememberSaveable { mutableStateOf(defaultTab) }

    // Caching current tab value because back stack becomes null for a moment after config change
    // and wrong selected tab is displayed
    LaunchedEffect(Unit) {
        navController.currentBackStackEntryFlow
            .map { it.destination.route?.let { route -> HomeScreenTab.valueOf(route) } }
            .filterNotNull()
            .onEach { tabState.value = it }
            .collect()
    }

    return remember { AndroidHomeNavigationState(defaultTab, navController, tabState) }
}

private val HomeScreenTab.route: String
    get() = this.name

@Stable
private class AndroidHomeNavigationState(
    val defaultTab: HomeScreenTab,
    val navHostController: NavHostController,
    tabState: State<HomeScreenTab>
) : HomeNavigationState {

    override val selectedTab: State<HomeScreenTab> = tabState

    override fun navigate(tab: HomeScreenTab) {
        navHostController.navigate(tab.route) {
            popUpTo(navHostController.currentDestination!!.route!!) {
                inclusive = true
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

}

private fun String?.toTabOrdinalOrZero(): Int {
    if (this == null) return 0
    return runCatching { HomeScreenTab.valueOf(this).ordinal }.getOrDefault(0)
}

@Composable
actual fun HomeNavigationContent(
    homeNavigationState: HomeNavigationState,
    mainNavigationState: MainNavigationState
) {

    homeNavigationState as AndroidHomeNavigationState
    val reducedMotion = LocalReducedMotion.current

    NavHost(
        navController = homeNavigationState.navHostController,
        startDestination = homeNavigationState.defaultTab.route,
        enterTransition = {
            if (reducedMotion) {
                fadeIn(snap())
            } else {
                val forward = targetState.destination.route.toTabOrdinalOrZero() >=
                    initialState.destination.route.toTabOrdinalOrZero()
                fadeIn(tween(Motion.StandardDurationMs, easing = Motion.EmphasizedDecelerate)) +
                    slideInHorizontally(
                        tween(Motion.StandardDurationMs, easing = Motion.EmphasizedDecelerate)
                    ) { fullWidth -> if (forward) fullWidth / 14 else -fullWidth / 14 }
            }
        },
        exitTransition = {
            if (reducedMotion) {
                fadeOut(snap())
            } else {
                val forward = targetState.destination.route.toTabOrdinalOrZero() >=
                    initialState.destination.route.toTabOrdinalOrZero()
                fadeOut(tween(Motion.FastDurationMs, easing = Motion.StandardEasing)) +
                    slideOutHorizontally(
                        tween(Motion.FastDurationMs, easing = Motion.StandardEasing)
                    ) { fullWidth -> if (forward) -fullWidth / 18 else fullWidth / 18 }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) {

        HomeScreenTab.entries.forEach { tab ->
            composable(
                route = tab.route,
                content = {
                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        tab.content(mainNavigationState)
                    }
                }
            )
        }

    }

}
