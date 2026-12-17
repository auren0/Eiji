package ua.syt0r.kanji.presentation.common.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.Motion

val EijiTextFieldMinHeight = 56.dp

@Composable
fun EijiTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    textAlign: TextAlign = TextAlign.Unspecified,
    shape: Shape = RoundedCornerShape(Dimens.RadiusMedium),
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    showBorder: Boolean = true,
    expandHeight: Boolean = false,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    var isFocused by remember { mutableStateOf(false) }
    val resolvedTextColor = when {
        !enabled || readOnly -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.onSurface
    }
    val resolvedTextStyle = textStyle.copy(
        color = resolvedTextColor,
        textAlign = textAlign
    )
    val cursorColor = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary

    EijiTextFieldContainer(
        modifier = modifier,
        isEmpty = value.isEmpty(),
        isFocused = isFocused,
        enabled = enabled,
        singleLine = singleLine,
        maxLines = maxLines,
        label = label,
        placeholder = placeholder,
        supportingText = supportingText,
        isError = isError,
        leadingContent = leadingContent,
        trailingContent = trailingContent,
        textStyle = resolvedTextStyle,
        shape = shape,
        containerColor = containerColor,
        showBorder = showBorder,
        expandHeight = expandHeight
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            readOnly = readOnly,
            singleLine = singleLine,
            maxLines = maxLines,
            textStyle = resolvedTextStyle,
            cursorBrush = SolidColor(cursorColor),
            interactionSource = interactionSource,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused }
        )
    }
}

@Composable
fun EijiTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    textAlign: TextAlign = TextAlign.Unspecified,
    shape: Shape = RoundedCornerShape(Dimens.RadiusMedium),
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    showBorder: Boolean = true,
    expandHeight: Boolean = false,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    var isFocused by remember { mutableStateOf(false) }
    val resolvedTextColor = when {
        !enabled || readOnly -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.onSurface
    }
    val resolvedTextStyle = textStyle.copy(
        color = resolvedTextColor,
        textAlign = textAlign
    )
    val cursorColor = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary

    EijiTextFieldContainer(
        modifier = modifier,
        isEmpty = value.text.isEmpty(),
        isFocused = isFocused,
        enabled = enabled,
        singleLine = singleLine,
        maxLines = maxLines,
        label = label,
        placeholder = placeholder,
        supportingText = supportingText,
        isError = isError,
        leadingContent = leadingContent,
        trailingContent = trailingContent,
        textStyle = resolvedTextStyle,
        shape = shape,
        containerColor = containerColor,
        showBorder = showBorder,
        expandHeight = expandHeight
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            readOnly = readOnly,
            singleLine = singleLine,
            maxLines = maxLines,
            textStyle = resolvedTextStyle,
            cursorBrush = SolidColor(cursorColor),
            interactionSource = interactionSource,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused }
        )
    }
}

@Composable
private fun EijiTextFieldContainer(
    modifier: Modifier,
    isEmpty: Boolean,
    isFocused: Boolean,
    enabled: Boolean,
    singleLine: Boolean,
    maxLines: Int,
    label: String?,
    placeholder: String?,
    supportingText: String?,
    isError: Boolean,
    leadingContent: (@Composable () -> Unit)?,
    trailingContent: (@Composable () -> Unit)?,
    textStyle: TextStyle,
    shape: Shape,
    containerColor: Color,
    showBorder: Boolean,
    expandHeight: Boolean,
    innerField: @Composable () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> MaterialTheme.colorScheme.error
            isFocused -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        },
        animationSpec = Motion.tweenSpec(ms = Motion.FastDurationMs),
        label = "eijiTextFieldBorder"
    )
    val borderWidth = if (isError || isFocused) 1.5.dp else Dimens.DividerThickness

    val resolvedContainerColor = if (enabled) {
        containerColor
    } else {
        containerColor.copy(alpha = 0.6f)
    }

    val labelColor = when {
        isError -> MaterialTheme.colorScheme.error
        isFocused -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val placeholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
    val selectionColors = TextSelectionColors(
        handleColor = MaterialTheme.colorScheme.primary,
        backgroundColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .let { if (expandHeight) it.weight(1f) else it }
                .heightIn(min = EijiTextFieldMinHeight),
            shape = shape,
            color = resolvedContainerColor,
            border = if (showBorder) BorderStroke(borderWidth, borderColor) else null
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = EijiTextFieldMinHeight)
                    .padding(
                        start = if (leadingContent != null) 8.dp else 16.dp,
                        end = if (trailingContent != null) 8.dp else 16.dp
                    ),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                leadingContent?.invoke()

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = if (label != null) 8.dp else 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (label != null) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = labelColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
                    ) {
                        if (isEmpty && placeholder != null) {
                            Text(
                                text = placeholder,
                                style = textStyle.copy(color = placeholderColor),
                                maxLines = if (singleLine) 1 else maxLines,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        CompositionLocalProvider(LocalTextSelectionColors provides selectionColors) {
                            innerField()
                        }
                    }
                }

                trailingContent?.invoke()
            }
        }

        if (supportingText != null) {
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
    }
}
