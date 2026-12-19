package ua.syt0r.kanji.presentation.screen.main.screen.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowLeft
import io.github.composefluent.icons.regular.BookInformation
import io.github.composefluent.icons.regular.History
import io.github.composefluent.icons.regular.Open
import androidx.compose.material3.ExperimentalMaterial3Api
import ua.syt0r.kanji.presentation.common.ui.Icon
import ua.syt0r.kanji.presentation.common.ui.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import ua.syt0r.kanji.BuildConfig
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.ui.EijiCard
import ua.syt0r.kanji.presentation.common.ui.SettingsRow
import ua.syt0r.kanji.presentation.common.ui.SettingsRowDivider
import ua.syt0r.kanji.presentation.dialog.VersionChangeDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreenUI(
    onUpButtonClick: () -> Unit,
    openLink: (String) -> Unit,
    navigateToCredits: () -> Unit
) {

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = resolveString { about.title })
                },
                navigationIcon = {
                    IconButton(onClick = onUpButtonClick) {
                        Icon(Icons.Regular.ArrowLeft, null)
                    }
                }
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
                .padding(horizontal = Dimens.ContentPadding, vertical = Dimens.SpacingBig),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingLarge)
        ) {

            val aboutStrings = resolveString { about }

            EijiCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(Dimens.ContentPadding),
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
                ) {
                    Text(
                        text = resolveString { appName },
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = aboutStrings.version(BuildConfig.versionName),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = aboutStrings.forkNotice,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = aboutStrings.licenseSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            EijiCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(Dimens.ContentPadding),
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
                ) {
                    Text(
                        text = aboutStrings.forkChangesTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    aboutStrings.forkChangesItems.forEach { item ->
                        Text(
                            text = "• $item",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            var shouldShowVersionChangeDialog by remember { mutableStateOf(false) }
            if (shouldShowVersionChangeDialog) {
                VersionChangeDialog { shouldShowVersionChangeDialog = false }
            }

            EijiCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SettingsRow(
                        title = aboutStrings.githubTitle,
                        description = aboutStrings.githubDescription,
                        icon = Icons.Regular.Open,
                        onClick = { openLink(EijiGithubLink) }
                    )
                    SettingsRowDivider()
                    SettingsRow(
                        title = aboutStrings.originalGithubTitle,
                        description = aboutStrings.originalGithubDescription,
                        icon = Icons.Regular.Open,
                        onClick = { openLink(KanjiDojoGithubLink) }
                    )
                    SettingsRowDivider()
                    SettingsRow(
                        title = aboutStrings.licenseRowTitle,
                        description = aboutStrings.licenseRowDescription,
                        icon = Icons.Regular.BookInformation,
                        onClick = { openLink(GplV3LicenseLink) }
                    )
                    SettingsRowDivider()
                    SettingsRow(
                        title = aboutStrings.versionChangesTitle,
                        description = aboutStrings.versionChangesDescription,
                        icon = Icons.Regular.History,
                        onClick = { shouldShowVersionChangeDialog = true }
                    )
                    SettingsRowDivider()
                    SettingsRow(
                        title = aboutStrings.creditsTitle,
                        description = aboutStrings.creditsDescription,
                        icon = Icons.Regular.BookInformation,
                        onClick = navigateToCredits
                    )
                }
            }

        }

    }

}
