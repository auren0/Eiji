package ua.syt0r.kanji.presentation.screen.main.screen.account

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowLeft
import io.github.composefluent.icons.regular.PersonArrowRight
import io.github.composefluent.icons.regular.SignOut
import io.github.composefluent.icons.filled.ErrorCircle
import io.github.composefluent.icons.regular.ArrowClockwise
import io.github.composefluent.icons.regular.Payment
import io.github.composefluent.icons.regular.Delete
import io.github.composefluent.icons.regular.Mail
import io.github.composefluent.icons.regular.MoreVertical
import io.github.composefluent.icons.regular.Open
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import ua.syt0r.kanji.presentation.common.ui.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.unit.dp
import kotlinx.datetime.format
import org.jetbrains.compose.resources.stringResource
import ua.syt0r.kanji.Res
import ua.syt0r.kanji.account_delete
import ua.syt0r.kanji.account_visit_website
import ua.syt0r.kanji.core.ApiRequestIssue
import ua.syt0r.kanji.core.SubscriptionInfo
import ua.syt0r.kanji.core.format
import ua.syt0r.kanji.presentation.common.AppDropdownMenu
import ua.syt0r.kanji.presentation.common.AppDropdownMenuItem
import ua.syt0r.kanji.presentation.common.AppListItem
import ua.syt0r.kanji.presentation.common.CommonDateTimeFormat
import ua.syt0r.kanji.presentation.common.InvertedButton
import ua.syt0r.kanji.presentation.common.ScrollableScreenContainer
import ua.syt0r.kanji.presentation.common.clickable
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.errorColors
import ua.syt0r.kanji.presentation.common.theme.snapToBiggerContainerCrossfadeTransitionSpec
import ua.syt0r.kanji.presentation.screen.main.screen.account.AccountScreenContract.Companion.ACCOUNT_DELETE_URL
import ua.syt0r.kanji.presentation.screen.main.screen.account.AccountScreenContract.Companion.ACCOUNT_WEB_PAGE_URL

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> AccountScreenContainer(
    state: State<T>,
    onUpClick: () -> Unit,
    content: @Composable (T) -> Unit
) {

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(resolveString { account.title }) },
                navigationIcon = {
                    IconButton(onUpClick) {
                        Icon(Icons.Regular.ArrowLeft, null)
                    }
                }
            )
        }
    ) { paddingValues ->

        AnimatedContent(
            targetState = state.value,
            transitionSpec = snapToBiggerContainerCrossfadeTransitionSpec(),
            modifier = Modifier.padding(paddingValues)
        ) { screenState ->
            content(screenState)
        }

    }

}

@Composable
fun AccountScreenSignedOut(
    startSignIn: () -> Unit
) {

    ScrollableScreenContainer(
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        Text(
            text = resolveString { account.loggedOutMessage },
            modifier = Modifier.weight(1f).fillMaxWidth().wrapContentSize()
        )

        InvertedButton(
            onClick = startSignIn,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        ) {
            Text(text = resolveString { account.signInButton })
        }

    }

}

@Composable
fun AccountScreenLoading() {
    CircularProgressIndicator(Modifier.fillMaxSize().wrapContentSize())
}

@Composable
fun AccountScreenSignedIn(
    email: String,
    subscriptionInfo: SubscriptionInfo,
    issue: ApiRequestIssue?,
    refresh: () -> Unit,
    signOut: () -> Unit,
    signIn: () -> Unit,
    showSubscriptionInfo: Boolean = true,
    openAccountWeb: (uriHandler: UriHandler) -> Unit = { it.openUri(ACCOUNT_WEB_PAGE_URL) },
    deleteAccount: (uriHandler: UriHandler) -> Unit = { it.openUri(ACCOUNT_DELETE_URL) },
    extraContent: @Composable (ColumnScope.() -> Unit)? = null
) {

    ScrollableScreenContainer(
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {

        if (issue != null) {
            IssueListItem(
                issue = issue,
                signIn = signIn,
                refresh = refresh
            )
        }

        val uriHandler = LocalUriHandler.current

        AppListItem(
            leadingContent = { Icon(Icons.Regular.Mail, null) },
            headlineContent = { Text(resolveString { account.emailTitle }) },
            trailingContent = {
                var showDropDown by remember { mutableStateOf(false) }
                AppDropdownMenu(showDropDown, { showDropDown = false }) {
                    AppDropdownMenuItem(
                        onClick = { openAccountWeb(uriHandler) },
                        {
                            Icon(Icons.Regular.Open, null)
                            Text(stringResource(Res.string.account_visit_website))
                        }
                    )
                    AppDropdownMenuItem(
                        onClick = { deleteAccount(uriHandler) },
                        {
                            CompositionLocalProvider(
                                LocalContentColor provides MaterialTheme.colorScheme.error
                            ) {
                                Icon(Icons.Regular.Delete, null)
                                Text(stringResource(Res.string.account_delete))
                            }
                        }
                    )
                    AppDropdownMenuItem(
                        onClick = signOut,
                        {
                            Icon(Icons.Regular.SignOut, null)
                            Text(resolveString { account.signOutButton })
                        }
                    )
                }

                IconButton(
                    onClick = { showDropDown = true }
                ) {
                    Icon(Icons.Regular.MoreVertical, null)
                }
            },
            supportingContent = { Text(email) }
        )

        if (showSubscriptionInfo) {
            SubscriptionInfoListItem(subscriptionInfo)
        }

        extraContent?.invoke(this)

        Spacer(Modifier.weight(1f))

        InvertedButton(
            onClick = refresh,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
        ) {
            Icon(Icons.Regular.ArrowClockwise, null)
            Text(text = resolveString { account.refreshButton })
        }

    }

}

@Composable
fun SubscriptionInfoListItem(
    subscriptionInfo: SubscriptionInfo
) {
    val headlineText: String
    val supportText: String?

    when (subscriptionInfo) {
        is SubscriptionInfo.Active -> {
            headlineText = resolveString { account.subscriptionStatusActive }
            supportText = subscriptionInfo.due
                ?.format(CommonDateTimeFormat)
                ?.let { formattedTime ->
                    resolveString {
                        account.subscriptionValidUntilTemplate.format(formattedTime)
                    }
                }
        }

        is SubscriptionInfo.Expired -> {
            headlineText = resolveString { account.subscriptionStatusExpired }
            supportText = subscriptionInfo.due
                ?.format(CommonDateTimeFormat)
                ?.let { formattedTime ->
                    resolveString {
                        account.subscriptionValidUntilTemplate.format(formattedTime)
                    }
                }
        }

        SubscriptionInfo.Inactive -> {
            headlineText = resolveString { account.subscriptionStatusInactive }
            supportText = null
        }
    }

    AppListItem(
        leadingContent = { Icon(Icons.Regular.Payment, null) },
        headlineContent = { Text(resolveString { account.subscriptionTitle }) },
        supportingContent = {
            Column {
                Text(headlineText)
                supportText?.let { Text(it) }
            }
        }
    )
}

@Composable
fun AccountScreenError(
    issue: ApiRequestIssue,
    startSignIn: () -> Unit
) {

    ScrollableScreenContainer {

        IssueListItem(
            issue = issue,
            signIn = startSignIn,
            refresh = startSignIn
        )

        Spacer(modifier = Modifier.weight(1f))

        InvertedButton(
            onClick = startSignIn,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
        ) {
            Text(resolveString { account.signInButton })
        }

    }

}

@Composable
private fun IssueListItem(
    issue: ApiRequestIssue,
    signIn: () -> Unit,
    refresh: () -> Unit
) {

    val title: String
    val message: String
    val trailingIcon: ImageVector?
    val action: (() -> Unit)?

    when (issue) {
        ApiRequestIssue.NoConnection -> {
            title = resolveString { account.issueNoConnectionTitle }
            message = resolveString { account.issueNoConnectionMessage }
            trailingIcon = null
            action = null
        }

        ApiRequestIssue.NotAuthenticated -> {
            title = resolveString { account.issueSessionExpiredTitle }
            message = resolveString { account.issueSessionExpiredMessage }
            trailingIcon = Icons.Regular.PersonArrowRight
            action = signIn
        }

        ApiRequestIssue.NoSubscription -> {
            title = resolveString { account.issueSubscriptionOutdatedTitle }
            message = resolveString { account.issueSubscriptionOutdatedMessage }
            trailingIcon = Icons.Regular.ArrowClockwise
            action = refresh
        }

        is ApiRequestIssue.Other -> {
            title = resolveString { account.issueOtherTitle }
            message = issue.throwable.message ?: resolveString { account.issueOtherMessageFallback }
            trailingIcon = null
            action = null
        }
    }

    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(message) },
        leadingContent = { Icon(Icons.Filled.ErrorCircle, null) },
        trailingContent = trailingIcon?.let { { Icon(it, null) } },
        colors = ListItemDefaults.errorColors(),
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(action)
    )

}
