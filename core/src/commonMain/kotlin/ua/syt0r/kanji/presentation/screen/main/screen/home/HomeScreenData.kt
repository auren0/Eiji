package ua.syt0r.kanji.presentation.screen.main.screen.home

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.filled.DataBarVertical
import io.github.composefluent.icons.filled.Home
import io.github.composefluent.icons.filled.Search
import io.github.composefluent.icons.filled.Settings
import io.github.composefluent.icons.regular.DataBarVertical
import io.github.composefluent.icons.regular.Home
import io.github.composefluent.icons.regular.Search
import io.github.composefluent.icons.regular.Settings
import ua.syt0r.kanji.presentation.common.resources.string.StringResolveScope
import ua.syt0r.kanji.presentation.common.textDp
import ua.syt0r.kanji.presentation.common.ui.Icon
import ua.syt0r.kanji.presentation.screen.main.MainNavigationState
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.general_dashboard.GeneralDashboardScreen
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.letters_dashboard.LettersDashboardScreen
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.search.SearchScreen
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.SettingsScreen
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.stats.StatsScreen
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.vocab_dashboard.VocabDashboardScreen

enum class HomeScreenTab(
    val analyticsName: String,
    val iconContent: @Composable (selected: Boolean) -> Unit,
    val titleResolver: StringResolveScope<String>,
    val content: @Composable (MainNavigationState) -> Unit
) {

    GeneralDashboard(
        analyticsName = "general_dashboard",
        iconContent = { selected ->
            Icon(
                imageVector = if (selected) Icons.Filled.Home else Icons.Regular.Home,
                contentDescription = null
            )
        },
        titleResolver = { home.generalDashboardTabLabel },
        content = { GeneralDashboardScreen(it) }
    ),
    LettersDashboard(
        analyticsName = "letters_dashboard",
        iconContent = { selected ->
            Text(
                text = "字",
                fontSize = 19.textDp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
            )
        },
        titleResolver = { home.lettersDashboardTabLabel },
        content = { LettersDashboardScreen(mainNavigationState = it) }
    ),
    VocabDashboard(
        analyticsName = "vocab_dashboard",
        iconContent = { selected ->
            Text(
                text = "語",
                fontSize = 19.textDp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
            )
        },
        titleResolver = { home.vocabDashboardTabLabel },
        content = { VocabDashboardScreen(mainNavigationState = it) }
    ),
    Stats(
        analyticsName = "stats",
        iconContent = { selected ->
            Icon(
                imageVector = if (selected) Icons.Filled.DataBarVertical else Icons.Regular.DataBarVertical,
                contentDescription = null
            )
        },
        titleResolver = { home.statsTabLabel },
        content = { StatsScreen() }
    ),
    Search(
        analyticsName = "search",
        iconContent = { selected ->
            Icon(
                imageVector = if (selected) Icons.Filled.Search else Icons.Regular.Search,
                contentDescription = null
            )
        },
        titleResolver = { home.searchTabLabel },
        content = { SearchScreen(mainNavigationState = it) }
    ),
    Settings(
        analyticsName = "settings",
        iconContent = { selected ->
            Icon(
                imageVector = if (selected) Icons.Filled.Settings else Icons.Regular.Settings,
                contentDescription = null
            )
        },
        titleResolver = { home.settingsTabLabel },
        content = { SettingsScreen(it) }
    );

    val buttonTestTag = name

    companion object {
        val VisibleTabs: List<HomeScreenTab> = entries
    }

}

data class SyncIconState(
    val loading: Boolean = false,
    val indicator: SyncIconIndicator = SyncIconIndicator.Disabled
)

enum class SyncIconIndicator {
    Disabled,
    PendingUpload,
    UpToDate,
    Canceled,
    Error,
    Conflict
}
