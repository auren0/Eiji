package ua.syt0r.kanji.desktopApp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ua.syt0r.kanji.core.DesktopDataMigration
import ua.syt0r.kanji.core.DesktopMigrationItem
import ua.syt0r.kanji.core.DesktopMigrationPlan
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.AppTheme
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.ui.Button
import ua.syt0r.kanji.presentation.common.ui.EijiCard
import ua.syt0r.kanji.presentation.common.ui.OutlinedButton

@Composable
fun DesktopMigrationPromptScreen(
    plan: DesktopMigrationPlan,
    onComplete: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var isCopying by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AppTheme {
        val strings = resolveString { desktopMigration }

        Surface(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                EijiCard(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
                    ) {
                        Text(
                            text = strings.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = strings.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)) {
                            Text(
                                text = strings.sourceFolderLabel,
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = plan.legacyDir.absolutePath,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)) {
                            Text(
                                text = strings.targetFolderLabel,
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = plan.targetDir.absolutePath,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = strings.foundItemsTitle,
                                style = MaterialTheme.typography.labelLarge
                            )
                            plan.items.forEach { item ->
                                val label = when (item) {
                                    DesktopMigrationItem.Database -> strings.itemDatabase
                                    DesktopMigrationItem.Preferences -> strings.itemPreferences
                                    DesktopMigrationItem.Backups -> strings.itemBackups
                                    DesktopMigrationItem.SyncSafetyBackups -> strings.itemSyncSafetyBackups
                                }
                                Text(
                                    text = "• $label",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = strings.copyOnlyNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (errorMessage != null) {
                            Text(
                                text = "${strings.errorPrefix} $errorMessage",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Spacer(Modifier.height(Dimens.SpacingSmall))

                        if (isCopying) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = strings.copyingMessage,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMid, Alignment.End)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        isCopying = true
                                        errorMessage = null
                                        coroutineScope.launch {
                                            val result = runCatching {
                                                withContext(Dispatchers.IO) {
                                                    DesktopDataMigration.skipMigration(plan.targetDir)
                                                }
                                            }
                                            if (result.isSuccess) {
                                                onComplete()
                                            } else {
                                                isCopying = false
                                                errorMessage = result.exceptionOrNull()?.message
                                            }
                                        }
                                    }
                                ) {
                                    Text(strings.startFreshButton)
                                }

                                Button(
                                    onClick = {
                                        isCopying = true
                                        errorMessage = null
                                        coroutineScope.launch {
                                            val result = runCatching {
                                                withContext(Dispatchers.IO) {
                                                    DesktopDataMigration.copyLegacyData(plan)
                                                }
                                            }
                                            if (result.isSuccess) {
                                                onComplete()
                                            } else {
                                                isCopying = false
                                                errorMessage = result.exceptionOrNull()?.message
                                            }
                                        }
                                    }
                                ) {
                                    Text(strings.copyButton)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
