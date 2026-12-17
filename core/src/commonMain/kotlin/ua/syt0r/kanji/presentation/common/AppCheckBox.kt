package ua.syt0r.kanji.presentation.common

import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.filled.CheckmarkCircle
import io.github.composefluent.icons.regular.Circle
import ua.syt0r.kanji.presentation.common.ui.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

@Composable
fun AppCheckBox(checked: Boolean) {
    val icon: ImageVector
    val color: Color

    when {
        checked -> {
            icon = Icons.Filled.CheckmarkCircle
            color = MaterialTheme.colorScheme.primary
        }

        else -> {
            icon = Icons.Regular.Circle
            color = MaterialTheme.colorScheme.surfaceVariant
        }
    }

    Icon(imageVector = icon, contentDescription = null, tint = color)
}