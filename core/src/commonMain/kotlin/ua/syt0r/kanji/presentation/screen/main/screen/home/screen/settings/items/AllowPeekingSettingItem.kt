package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.items

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshotFlow
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.Eye
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import ua.syt0r.kanji.core.user_data.preferences.PreferencesContract
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.screen.main.MainNavigationState
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.SettingsScreenContract
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.SettingsScreenContract.SettingsSection
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.SettingsSwitchRow

class AllowPeekingSettingItem(
    private val practicePreferences: PreferencesContract.PracticePreferences
) : SettingsScreenContract.ConfigurableListItem {

    override val section: SettingsSection = SettingsSection.Learning

    private lateinit var allowPeeking: MutableState<Boolean>

    override suspend fun prepare(coroutineScope: CoroutineScope) {
        allowPeeking = mutableStateOf(practicePreferences.allowPeekingAtKanji.get())
        practicePreferences.allowPeekingAtKanji.onModified
            .onEach { if (allowPeeking.value != it) allowPeeking.value = it }
            .launchIn(coroutineScope)
        snapshotFlow { allowPeeking.value }
            .drop(1)
            .onEach { practicePreferences.allowPeekingAtKanji.set(it) }
            .launchIn(coroutineScope)
    }

    @Composable
    override fun content(mainNavigationState: MainNavigationState) {
        SettingsSwitchRow(
            title = resolveString { letterPractice.allowPeekingTitle },
            message = resolveString { letterPractice.allowPeekingMessage },
            isEnabled = allowPeeking.value,
            onToggled = { allowPeeking.value = !allowPeeking.value },
            icon = Icons.Regular.Eye
        )
    }

}
