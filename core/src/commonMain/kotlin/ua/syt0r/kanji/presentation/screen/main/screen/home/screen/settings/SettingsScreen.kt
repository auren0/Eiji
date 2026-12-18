package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalUriHandler
import ua.syt0r.kanji.presentation.getMultiplatformViewModel
import ua.syt0r.kanji.presentation.screen.main.MainDestination
import ua.syt0r.kanji.presentation.screen.main.MainNavigationState
import ua.syt0r.kanji.presentation.screen.main.screen.feedback.EijiGithubIssuesUrl

@Composable
fun SettingsScreen(
    mainNavigationState: MainNavigationState,
    viewModel: SettingsScreenContract.ViewModel = getMultiplatformViewModel()
) {
    val uriHandler = LocalUriHandler.current

    SettingsScreenUI(
        state = viewModel.state.collectAsState(),
        onBackupButtonClick = {
            mainNavigationState.navigate(MainDestination.Backup)
        },
        onSyncButtonClick = {
            mainNavigationState.navigate(MainDestination.Sync)
        },
        onFeedbackButtonClick = {
            uriHandler.openUri(EijiGithubIssuesUrl)
        },
        onAboutButtonClick = {
            mainNavigationState.navigate(MainDestination.About)
        },
        itemContent = { item ->
            item.content(mainNavigationState)
        }
    )

}
