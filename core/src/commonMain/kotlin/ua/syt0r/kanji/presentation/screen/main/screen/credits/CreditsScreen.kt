package ua.syt0r.kanji.presentation.screen.main.screen.credits

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import ua.syt0r.kanji.presentation.common.ui.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import ua.syt0r.kanji.presentation.common.ui.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowLeft
import io.github.composefluent.icons.regular.ChevronRight
import org.koin.compose.koinInject
import ua.syt0r.kanji.presentation.common.MultiplatformDialog
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.ui.EijiCard
import ua.syt0r.kanji.presentation.common.ui.Icon
import ua.syt0r.kanji.presentation.screen.main.MainNavigationState

@Immutable
private data class CreditEntry(
    val name: String,
    val licenseSummary: String,
    val licenseContent: String?
)

private val SilOfl11Body = """
This Font Software is licensed under the SIL Open Font License, Version 1.1.
This license is copied below, and is also available with a FAQ at:
https://scripts.sil.org/OFL

-----------------------------------------------------------
SIL OPEN FONT LICENSE Version 1.1 - 26 February 2007
-----------------------------------------------------------

PREAMBLE
The goals of the Open Font License (OFL) are to stimulate worldwide development of collaborative font projects, to support the font creation efforts of academic and linguistic communities, and to provide a free and open framework in which fonts may be shared and improved in partnership with others.

The OFL allows the licensed fonts to be used, studied, modified and redistributed freely as long as they are not sold by themselves. The fonts, including any derivative works, can be bundled, embedded, redistributed and/or sold with any software provided that any reserved names are not used by derivative works. The fonts and derivatives, however, cannot be released under any other type of license. The requirement for fonts to remain under this license does not apply to any document created using the fonts or their derivatives.

DEFINITIONS
"Font Software" refers to the set of files released by the Copyright Holder(s) under this license and clearly marked as such. This may include source files, build scripts and documentation.
"Reserved Font Name" refers to any names specified as such after the copyright statement(s).
"Original Version" refers to the collection of Font Software components as distributed by the Copyright Holder(s).
"Modified Version" refers to any derivative made by adding to, deleting, or substituting -- in part or in whole -- any of the components of the Original Version, by changing formats or by porting the Font Software to a new environment.
"Author" refers to any designer, engineer, programmer, technical writer or other person who contributed to the Font Software.

PERMISSION & CONDITIONS
Permission is hereby granted, free of charge, to any person obtaining a copy of the Font Software, to use, study, copy, merge, embed, modify, redistribute, and sell modified and unmodified copies of the Font Software, subject to the following conditions:

1) Neither the Font Software nor any of its individual components, in Original or Modified Versions, may be sold by itself.

2) Original or Modified Versions of the Font Software may be bundled, redistributed and/or sold with any software, provided that each copy contains the above copyright notice and this license. These can be included either as stand-alone text files, human-readable headers or in the appropriate machine-readable metadata fields within text or binary files as long as those fields can be easily viewed by the user.

3) No Modified Version of the Font Software may use the Reserved Font Name(s) unless explicit written permission is granted by the corresponding Copyright Holder. This restriction only applies to the primary font name as presented to the users.

4) The name(s) of the Copyright Holder(s) or the Author(s) of the Font Software shall not be used to promote, endorse or advertise any Modified Version, except to acknowledge the contribution(s) of the Copyright Holder(s) or the Author(s) or with their explicit written permission.

5) The Font Software, modified or unmodified, in part or in whole, must be distributed entirely under this license, and must not be distributed under any other license. The requirement for fonts to remain under this license does not apply to any document created using the Font Software.

TERMINATION
This license becomes null and void if any of the above conditions are not met.

DISCLAIMER
THE FONT SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO ANY WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT OF COPYRIGHT, PATENT, TRADEMARK, OR OTHER RIGHT. IN NO EVENT SHALL THE COPYRIGHT HOLDER BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, INCLUDING ANY GENERAL, SPECIAL, INDIRECT, INCIDENTAL, SPECIAL, INCIDENTAL, OR CONSEQUENTIAL DAMAGES, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE USE OR INABILITY TO USE THE FONT SOFTWARE OR FROM OTHER DEALINGS IN THE FONT SOFTWARE.
""".trimIndent()

private val BundledFontCredits = listOf(
    CreditEntry(
        name = "Inter",
        licenseSummary = "SIL Open Font License 1.1",
        licenseContent = "Copyright 2020 The Inter Project Authors (https://github.com/rsms/inter)\n\n$SilOfl11Body"
    ),
    CreditEntry(
        name = "Noto Sans JP",
        licenseSummary = "SIL Open Font License 1.1",
        licenseContent = "Copyright 2014-2021 Adobe (http://www.adobe.com/), with Reserved Font Name 'Source'\n\n$SilOfl11Body"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreditsScreen(
    state: MainNavigationState
) {
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = { state.navigateBack() }) {
                        Icon(Icons.Regular.ArrowLeft, null)
                    }
                },
                title = { Text(resolveString { about.creditsTitle }) }
            )
        }
    ) { paddingValues ->

        val getCreditsUseCase = koinInject<GetCreditLibrariesUseCase>()
        val entriesState = remember { mutableStateOf<List<CreditEntry>?>(null) }

        LaunchedEffect(Unit) {
            val libs = getCreditsUseCase().libraries.map { lib ->
                CreditEntry(
                    name = lib.name,
                    licenseSummary = lib.licenses.joinToString { it.name },
                    licenseContent = lib.licenses.firstOrNull()?.licenseContent
                )
            }
            entriesState.value = (BundledFontCredits + libs).sortedBy { it.name.lowercase() }
        }

        var selectedEntry by remember { mutableStateOf<CreditEntry?>(null) }
        selectedEntry?.let { entry ->
            MultiplatformDialog(
                onDismissRequest = { selectedEntry = null },
                title = {
                    Text(resolveString { about.licenseTitle })
                },
                content = {
                    Text(
                        text = entry.licenseContent
                            ?: resolveString { about.licenseNotFound }
                    )
                },
                buttons = {
                    TextButton(
                        onClick = { selectedEntry = null }
                    ) {
                        Text(resolveString { about.licenseCloseButton })
                    }
                }
            )
        }

        Crossfade(
            targetState = entriesState.value,
            animationSpec = Motion.tweenSpec(),
            label = "CreditsListState",
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        ) { entries ->
            when (entries) {
                null -> CircularProgressIndicator(Modifier.fillMaxSize().wrapContentSize())
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            horizontal = Dimens.ContentPadding,
                            vertical = Dimens.SpacingBig
                        ),
                        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMid),
                        modifier = Modifier
                            .fillMaxSize()
                            .wrapContentWidth()
                            .widthIn(max = Dimens.CompactContentWidth)
                            .fillMaxWidth()
                    ) {
                        items(entries, key = { it.name }) { entry ->
                            val interactionSource = remember { MutableInteractionSource() }
                            EijiCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .pressScale(interactionSource, pressedScale = 0.985f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(
                                            interactionSource = interactionSource,
                                            indication = LocalIndication.current,
                                            onClick = { selectedEntry = entry }
                                        )
                                        .padding(Dimens.CardPadding),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = entry.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (entry.licenseSummary.isNotBlank()) {
                                            Text(
                                                text = entry.licenseSummary,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Regular.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

    }

}
