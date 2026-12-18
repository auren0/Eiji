package ua.syt0r.kanji.presentation.preview.screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import ua.syt0r.kanji.presentation.common.theme.AppTheme
import ua.syt0r.kanji.presentation.screen.main.screen.feedback.FeedbackScreenUI
import ua.syt0r.kanji.presentation.screen.main.screen.feedback.FeedbackTopic

@Preview
@Composable
private fun FeedbackPreview() {
    AppTheme {
        FeedbackScreenUI(
            feedbackTopic = FeedbackTopic.General,
            navigateBack = {},
            openGithubIssues = {}
        )
    }
}
