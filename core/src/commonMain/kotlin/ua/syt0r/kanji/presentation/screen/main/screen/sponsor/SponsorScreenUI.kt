package ua.syt0r.kanji.presentation.screen.main.screen.sponsor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import ua.syt0r.kanji.presentation.common.ui.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowLeft
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.ui.EijiCard
import ua.syt0r.kanji.presentation.common.ui.Icon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SponsorScreenUI(
    onUpClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onUpClick) {
                        Icon(Icons.Regular.ArrowLeft, null)
                    }
                },
                title = { }
            )
        }
    ) {

        Column(
            modifier = Modifier.padding(it)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .wrapContentWidth()
                .widthIn(max = Dimens.CompactContentWidth)
                .fillMaxWidth()
                .padding(Dimens.ContentPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingLarge)
        ) {

            SponsorScreenDefaultContent()

            EijiCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            ) {
                Text(
                    text = resolveString { sponsor.forkNotice },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.padding(Dimens.ContentPadding)
                )
            }

            content()

        }

    }

}

@Composable
fun ColumnScope.SponsorScreenDefaultContent() {

    Text(
        text = resolveString { appName },
        style = MaterialTheme.typography.headlineLarge
    )

    EijiCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = resolveString { sponsor.message },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Start,
            modifier = Modifier.padding(Dimens.ContentPadding)
        )
    }

}
