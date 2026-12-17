package ua.syt0r.kanji.presentation.common.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import ua.syt0r.kanji.presentation.common.theme.Dimens

/**
 * Fluent icons from `io.github.compose-fluent` ship with a 24x24 viewport but 16.dp defaultWidth/Height.
 * Material3's Icon uses intrinsic size when no explicit size modifier is provided, rendering Fluent icons
 * at 16dp. Applying `.size(Dimens.Icon)` after `modifier` guarantees 24dp by default while still honoring
 * any explicit outer `.size(...)` constraint passed by callers.
 */
@Composable
fun Icon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    androidx.compose.material3.Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier = modifier.size(Dimens.Icon),
        tint = tint
    )
}

@Composable
fun Icon(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    androidx.compose.material3.Icon(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier.size(Dimens.Icon),
        tint = tint
    )
}

@Composable
fun Icon(
    bitmap: ImageBitmap,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    androidx.compose.material3.Icon(
        bitmap = bitmap,
        contentDescription = contentDescription,
        modifier = modifier.size(Dimens.Icon),
        tint = tint
    )
}
