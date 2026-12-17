package ua.syt0r.kanji.presentation.common.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.BottomSheetScaffold
import androidx.compose.material.BottomSheetScaffoldState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.Motion

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun Material3BottomSheetScaffold(
    scaffoldState: BottomSheetScaffoldState,
    modifier: Modifier = Modifier,
    sheetContent: @Composable () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    val isExpanded = scaffoldState.bottomSheetState.isExpanded
    val scrimAlpha by animateFloatAsState(
        targetValue = if (isExpanded) 0.44f else 0f,
        animationSpec = Motion.tweenSpec(Motion.StandardDurationMs, Motion.EmphasizedDecelerate),
        label = "bottomSheetScaffoldScrim"
    )

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = 0.dp,
        sheetShape = RoundedCornerShape(
            topStart = Dimens.RadiusDialog,
            topEnd = Dimens.RadiusDialog
        ),
        sheetBackgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        sheetElevation = 8.dp,
        sheetContent = {
            Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                sheetContent()
            }
        },
        modifier = modifier.clipToBounds()
    ) {

        Surface {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(it)
            ) {
                content()
                if (scrimAlpha > 0.001f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = scrimAlpha))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                enabled = isExpanded,
                                onClick = {
                                    coroutineScope.launch {
                                        scaffoldState.bottomSheetState.collapse()
                                    }
                                }
                            )
                    )
                }
            }
        }

    }

}
