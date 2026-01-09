package com.notificationlab.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.notificationlab.data.model.NotificationStyle

/**
 * A small chip displaying the notification style.
 * Color-coded by style type for quick visual identification.
 *
 * @param style The notification style to display.
 * @param modifier Modifier for the chip.
 */
@Composable
fun StyleChip(
    style: NotificationStyle,
    modifier: Modifier = Modifier,
) {
    val (containerColor, labelColor) = getStyleColors(style)

    AssistChip(
        onClick = { /* Non-interactive */ },
        label = {
            Text(
                text = style.displayName,
                style = MaterialTheme.typography.labelSmall,
            )
        },
        modifier = modifier,
        colors = AssistChipDefaults.assistChipColors(
            containerColor = containerColor,
            labelColor = labelColor,
        ),
        border = null,
    )
}

/**
 * Returns the container and label colors for a given notification style.
 */
@Composable
private fun getStyleColors(style: NotificationStyle): Pair<Color, Color> {
    val colorScheme = MaterialTheme.colorScheme
    return when (style) {
        NotificationStyle.DEFAULT -> Pair(
            colorScheme.surfaceVariant,
            colorScheme.onSurfaceVariant,
        )
        NotificationStyle.BIG_TEXT -> Pair(
            colorScheme.primaryContainer,
            colorScheme.onPrimaryContainer,
        )
        NotificationStyle.BIG_PICTURE -> Pair(
            colorScheme.secondaryContainer,
            colorScheme.onSecondaryContainer,
        )
        NotificationStyle.INBOX -> Pair(
            colorScheme.tertiaryContainer,
            colorScheme.onTertiaryContainer,
        )
        NotificationStyle.MEDIA -> Pair(
            colorScheme.errorContainer,
            colorScheme.onErrorContainer,
        )
        NotificationStyle.MESSAGING -> Pair(
            colorScheme.inversePrimary,
            colorScheme.inverseSurface,
        )
    }
}
