package ua.syt0r.kanji.presentation.screen.main.screen.feedback

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import ua.syt0r.kanji.presentation.common.ui.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import ua.syt0r.kanji.presentation.common.ui.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowLeft
import io.github.composefluent.icons.regular.Open
import io.ktor.http.encodeURLParameter
import ua.syt0r.kanji.presentation.common.resources.string.FeedbackStrings
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.ui.EijiCard
import ua.syt0r.kanji.presentation.common.ui.EijiTextField
import ua.syt0r.kanji.presentation.common.ui.Icon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackScreenUI(
    feedbackTopic: FeedbackTopic,
    navigateBack: () -> Unit,
    openGithubIssues: (String) -> Unit
) {

    val strings = resolveString { feedback }
    val topicString = strings.resolveTopicString(feedbackTopic)

    val issueUrl = remember(feedbackTopic, topicString) {
        when (feedbackTopic) {
            FeedbackTopic.General -> EijiGithubIssuesUrl
            is FeedbackTopic.Expression -> {
                val title = "Word report: $topicString".encodeURLParameter()
                "$EijiGithubIssuesUrl/new?title=$title"
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(strings.title) },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(Icons.Regular.ArrowLeft, null)
                    }
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .wrapContentWidth()
                .widthIn(max = Dimens.CompactContentWidth)
                .fillMaxWidth()
                .padding(Dimens.ContentPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingLarge)
        ) {

            EijiCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(Dimens.CardPadding),
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
                ) {
                    EijiTextField(
                        value = topicString,
                        onValueChange = { },
                        enabled = false,
                        singleLine = true,
                        label = strings.topicTitle,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = strings.githubIssuesDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = EijiGithubIssuesUrl,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            val buttonInteraction = remember { MutableInteractionSource() }

            Button(
                onClick = { openGithubIssues(issueUrl) },
                interactionSource = buttonInteraction,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .pressScale(buttonInteraction, pressedScale = 0.98f),
                shape = RoundedCornerShape(Dimens.RadiusMedium)
            ) {
                Text(
                    text = strings.githubIssuesButton,
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Regular.Open, null)
            }

        }

    }

}

@Composable
private fun FeedbackStrings.resolveTopicString(topic: FeedbackTopic) = when (topic) {
    FeedbackTopic.General -> topicGeneral
    is FeedbackTopic.Expression -> topicExpression(topic.id, topic.screen)
}
