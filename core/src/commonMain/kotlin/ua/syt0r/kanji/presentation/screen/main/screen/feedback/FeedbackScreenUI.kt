package ua.syt0r.kanji.presentation.screen.main.screen.feedback

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowLeft
import io.github.composefluent.icons.regular.Send
import io.github.composefluent.icons.regular.Checkmark
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import ua.syt0r.kanji.presentation.common.ui.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import ua.syt0r.kanji.presentation.common.resources.string.FeedbackStrings
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.extraColorScheme
import ua.syt0r.kanji.presentation.common.theme.neutralColors
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.ui.EijiCard

private const val MaxFeedbackMessageLength = 400

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackScreenUI(
    feedbackTopic: FeedbackTopic,
    feedbackState: State<FeedbackState>,
    errorFlow: Flow<String?>,
    navigateBack: () -> Unit,
    submitFeedback: (FeedbackScreenSubmitData) -> Unit
) {

    val strings = resolveString { feedback }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        errorFlow.collect {
            snackbarHostState.showSnackbar(
                message = strings.errorMessage(it),
                withDismissAction = true,
                duration = SnackbarDuration.Indefinite
            )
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
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                snackbar = {
                    Snackbar(
                        snackbarData = it,
                        contentColor = MaterialTheme.colorScheme.error
                    )
                }
            )
        }
    ) { paddingValues ->

        val reducedMotion = LocalReducedMotion.current
        AnimatedContent(
            targetState = feedbackState.value,
            transitionSpec = { Motion.fadeTransition(reducedMotion = reducedMotion) },
            contentKey = { it == FeedbackState.Completed },
            label = "FeedbackScreenState"
        ) { feedbackState ->

            if (feedbackState == FeedbackState.Completed) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues).padding(Dimens.ContentPadding),
                    contentAlignment = Alignment.Center
                ) {
                    EijiCard(
                        modifier = Modifier.widthIn(max = Dimens.ScreenWidth),
                        borderColor = MaterialTheme.extraColorScheme.success.copy(alpha = 0.45f)
                    ) {
                        Row(
                            modifier = Modifier.padding(Dimens.ContentPadding),
                            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMid),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Regular.Checkmark,
                                contentDescription = null,
                                tint = MaterialTheme.extraColorScheme.success
                            )
                            Text(
                                text = strings.successMessage,
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                    }
                }
                LaunchedEffect(Unit) {
                    delay(2000)
                    navigateBack()
                }
                return@AnimatedContent
            }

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

                val topicString = strings.resolveTopicString(feedbackTopic)
                val message = rememberSaveable { mutableStateOf("") }
                val isMessageError = remember {
                    derivedStateOf { message.value.length > MaxFeedbackMessageLength }
                }

                EijiCard(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(Dimens.CardPadding),
                        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
                    ) {
                        TextField(
                            value = topicString,
                            onValueChange = { },
                            enabled = false,
                            maxLines = 1,
                            label = { Text(strings.topicTitle) },
                            shape = RoundedCornerShape(Dimens.RadiusMedium),
                            colors = TextFieldDefaults.neutralColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        TextField(
                            value = message.value,
                            onValueChange = { message.value = it },
                            isError = isMessageError.value,
                            label = { Text(text = strings.messageLabel) },
                            supportingText = {
                                Text(
                                    text = strings.messageSupportingText(
                                        message.value.length,
                                        MaxFeedbackMessageLength
                                    )
                                )
                            },
                            shape = RoundedCornerShape(Dimens.RadiusMedium),
                            colors = TextFieldDefaults.neutralColors(),
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        )
                    }
                }

                val sendButtonEnabled = message.value.isNotEmpty() &&
                        feedbackState != FeedbackState.Sending
                        && !isMessageError.value
                val sendInteraction = remember { MutableInteractionSource() }

                Button(
                    onClick = {
                        submitFeedback(
                            FeedbackScreenSubmitData(
                                topic = topicString, message =
                                message.value
                            )
                        )
                    },
                    enabled = sendButtonEnabled,
                    interactionSource = sendInteraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .pressScale(sendInteraction, pressedScale = 0.98f),
                    shape = RoundedCornerShape(Dimens.RadiusMedium)
                ) {
                    Text(
                        text = strings.button,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    Icon(Icons.Regular.Send, null)
                }

            }

        }

    }

}

@Composable
private fun FeedbackStrings.resolveTopicString(topic: FeedbackTopic) = when (topic) {
    FeedbackTopic.General -> topicGeneral
    is FeedbackTopic.Expression -> topicExpression(topic.id, topic.screen)
}
