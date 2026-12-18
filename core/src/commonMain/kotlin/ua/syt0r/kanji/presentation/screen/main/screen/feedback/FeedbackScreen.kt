package ua.syt0r.kanji.presentation.screen.main.screen.feedback

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import ua.syt0r.kanji.presentation.screen.main.MainNavigationState

const val EijiGithubIssuesUrl = "https://github.com/auren0/Eiji/issues"

@Composable
fun FeedbackScreen(
    feedbackTopic: FeedbackTopic,
    mainNavigationState: MainNavigationState
) {
    val uriHandler = LocalUriHandler.current

    FeedbackScreenUI(
        feedbackTopic = feedbackTopic,
        navigateBack = { mainNavigationState.navigateBack() },
        openGithubIssues = { url -> uriHandler.openUri(url) }
    )
}
