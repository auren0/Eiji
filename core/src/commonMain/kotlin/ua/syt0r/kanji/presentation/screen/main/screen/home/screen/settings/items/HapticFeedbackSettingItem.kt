package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.items

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.PhoneVibrate
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import ua.syt0r.kanji.core.user_data.preferences.PreferencesContract
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.ui.SettingsRow
import ua.syt0r.kanji.presentation.common.ui.Switch
import ua.syt0r.kanji.presentation.screen.main.MainNavigationState
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.SettingsScreenContract
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.SettingsScreenContract.SettingsSection

class HapticFeedbackSettingItem(
    private val appPreferences: PreferencesContract.AppPreferences
) : SettingsScreenContract.ListItem {

    override val section: SettingsSection = SettingsSection.Appearance

    @Composable
    override fun content(mainNavigationState: MainNavigationState) {
        val coroutineScope = rememberCoroutineScope()
        var enabled by remember { mutableStateOf(true) }

        LaunchedEffect(appPreferences) {
            enabled = appPreferences.hapticFeedbackEnabled.get()
            appPreferences.hapticFeedbackEnabled.onModified
                .onEach { enabled = it }
                .launchIn(this)
        }

        val toggle: (Boolean) -> Unit = { newValue ->
            enabled = newValue
            coroutineScope.launch {
                appPreferences.hapticFeedbackEnabled.set(newValue)
            }
        }

        SettingsRow(
            title = resolveString { settings.hapticFeedbackTitle },
            description = resolveString { settings.hapticFeedbackDescription },
            icon = Icons.Regular.PhoneVibrate,
            onClick = { toggle(!enabled) },
            showChevron = false,
            trailingContent = {
                Switch(
                    checked = enabled,
                    onCheckedChange = toggle,
                    colors = SwitchDefaults.colors(
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                )
            }
        )
    }
}
