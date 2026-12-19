package ua.syt0r.kanji.presentation.screen.main.screen.sync

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import ua.syt0r.kanji.presentation.getMultiplatformViewModel
import ua.syt0r.kanji.presentation.screen.main.MainNavigationState

@Composable
fun SyncScreen(
    mainNavigationState: MainNavigationState,
    viewModel: SyncScreenContract.ViewModel = getMultiplatformViewModel()
) {

    SyncScreenUI(
        state = viewModel.state.collectAsState(),
        safetyBackupsState = viewModel.safetyBackupsState.collectAsState(),
        onUpClick = mainNavigationState::navigateBack,
        signIn = viewModel::signIn,
        cancelSignIn = viewModel::cancelSignIn,
        signOut = viewModel::signOut,
        sync = viewModel::sync,
        restoreSafetyBackup = viewModel::restoreSafetyBackup,
        deleteSafetyBackup = viewModel::deleteSafetyBackup,
        deleteOlderSafetyBackups = { viewModel.deleteSafetyBackupsOlderThanNewest() },
        deleteAllSafetyBackups = viewModel::deleteAllSafetyBackups,
        setSafetyBackupsLimit = viewModel::setSafetyBackupsLimit
    )

}
