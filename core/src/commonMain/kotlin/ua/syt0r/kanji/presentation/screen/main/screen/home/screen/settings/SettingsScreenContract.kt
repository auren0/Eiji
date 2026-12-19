package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings

import androidx.compose.runtime.Composable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import ua.syt0r.kanji.core.sync.google.GoogleSyncUnavailableReason
import ua.syt0r.kanji.presentation.screen.main.MainNavigationState


interface SettingsScreenContract {

    enum class SettingsSection {
        Appearance,
        Learning,
        DataAndSync,
        App
    }

    interface ViewModel {
        val state: StateFlow<ScreenState>
    }

    sealed interface ScreenState {
        object Loading : ScreenState
        data class Loaded(
            val items: List<ListItem>,
            val syncUnavailableReason: GoogleSyncUnavailableReason? = null
        ) : ScreenState
    }

    interface ListItem {

        val section: SettingsSection

        @Composable
        fun content(mainNavigationState: MainNavigationState)

    }

    interface ConfigurableListItem : ListItem {
        suspend fun prepare(coroutineScope: CoroutineScope)
    }

}
