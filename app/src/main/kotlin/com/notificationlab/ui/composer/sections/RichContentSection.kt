package com.notificationlab.ui.composer.sections

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.notificationlab.R
import com.notificationlab.data.model.NotificationConfig
import com.notificationlab.data.model.NotificationStyle
import com.notificationlab.ui.components.ColorPicker
import com.notificationlab.ui.components.ExpandableSection
import com.notificationlab.ui.components.LabeledSwitch
import com.notificationlab.ui.components.NumberInput

/**
 * Rich content section for the notification composer.
 *
 * Allows configuration of:
 * - Notification style (Default, Big Text, Big Picture, Inbox, Media, Messaging)
 * - Style-specific content (big text, picture URL, inbox lines)
 * - Large icon URL
 * - Accent color
 * - Progress bar configuration
 *
 * @param config Current notification configuration.
 * @param expanded Whether the section is expanded.
 * @param onExpandedChange Callback when expansion state changes.
 * @param onStyleChange Callback when notification style changes.
 * @param onBigTextChange Callback when big text content changes.
 * @param onBigPictureUrlChange Callback when big picture URL changes.
 * @param onInboxLinesChange Callback when inbox lines change.
 * @param onLargeIconUrlChange Callback when large icon URL changes.
 * @param onAccentColorChange Callback when accent color changes.
 * @param onProgressChange Callback when progress configuration changes.
 * @param modifier Modifier for the section container.
 */
@Composable
fun RichContentSection(
    config: NotificationConfig,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onStyleChange: (NotificationStyle) -> Unit,
    onBigTextChange: (String) -> Unit,
    onBigPictureUrlChange: (String) -> Unit,
    onInboxLinesChange: (List<String>) -> Unit,
    onLargeIconUrlChange: (String) -> Unit,
    onAccentColorChange: (Int?) -> Unit,
    onProgressChange: (max: Int, current: Int, indeterminate: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    ExpandableSection(
        title = stringResource(R.string.composer_section_rich_content),
        subtitle = stringResource(R.string.composer_section_rich_content_subtitle),
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = modifier,
    ) {
        RichContentSectionContent(
            config = config,
            onStyleChange = onStyleChange,
            onBigTextChange = onBigTextChange,
            onBigPictureUrlChange = onBigPictureUrlChange,
            onInboxLinesChange = onInboxLinesChange,
            onLargeIconUrlChange = onLargeIconUrlChange,
            onAccentColorChange = onAccentColorChange,
            onProgressChange = onProgressChange,
        )
    }
}

@Composable
private fun RichContentSectionContent(
    config: NotificationConfig,
    onStyleChange: (NotificationStyle) -> Unit,
    onBigTextChange: (String) -> Unit,
    onBigPictureUrlChange: (String) -> Unit,
    onInboxLinesChange: (List<String>) -> Unit,
    onLargeIconUrlChange: (String) -> Unit,
    onAccentColorChange: (Int?) -> Unit,
    onProgressChange: (max: Int, current: Int, indeterminate: Boolean) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Style Selection
        StyleSelector(
            selectedStyle = config.style,
            onStyleChange = onStyleChange,
        )

        // Style-specific fields
        AnimatedVisibility(
            visible = config.style == NotificationStyle.BIG_TEXT,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            BigTextFields(
                bigText = config.bigText ?: "",
                onBigTextChange = onBigTextChange,
            )
        }

        AnimatedVisibility(
            visible = config.style == NotificationStyle.BIG_PICTURE,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            BigPictureFields(
                bigPictureUrl = config.bigPictureUrl ?: "",
                onBigPictureUrlChange = onBigPictureUrlChange,
            )
        }

        AnimatedVisibility(
            visible = config.style == NotificationStyle.INBOX,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            InboxStyleFields(
                inboxLines = config.inboxLines,
                onInboxLinesChange = onInboxLinesChange,
            )
        }

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(vertical = 8.dp),
        )

        // Large Icon URL (always visible)
        OutlinedTextField(
            value = config.largeIconUrl ?: "",
            onValueChange = { url ->
                onLargeIconUrlChange(url.ifBlank { "" })
            },
            label = { Text(stringResource(R.string.rich_content_large_icon_url)) },
            placeholder = { Text(stringResource(R.string.rich_content_url_placeholder)) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(vertical = 8.dp),
        )

        // Accent Color
        ColorPicker(
            label = stringResource(R.string.rich_content_accent_color),
            selectedColor = config.accentColor,
            onColorSelected = onAccentColorChange,
        )

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(vertical = 8.dp),
        )

        // Progress Bar Configuration
        ProgressBarConfig(
            progressMax = config.progressMax,
            progressCurrent = config.progressCurrent,
            progressIndeterminate = config.progressIndeterminate,
            onProgressChange = onProgressChange,
        )
    }
}

/**
 * Radio button group for selecting notification style.
 */
@Composable
private fun StyleSelector(
    selectedStyle: NotificationStyle,
    onStyleChange: (NotificationStyle) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(R.string.rich_content_style_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
        ) {
            NotificationStyle.entries.forEach { style ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = selectedStyle == style,
                            role = Role.RadioButton,
                            onClick = { onStyleChange(style) },
                        )
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = selectedStyle == style,
                        onClick = null, // Handled by row
                    )
                    Text(
                        text = style.displayName,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
        }
    }
}

/**
 * Big text style input field.
 */
@Composable
private fun BigTextFields(
    bigText: String,
    onBigTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.rich_content_big_text_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        OutlinedTextField(
            value = bigText,
            onValueChange = onBigTextChange,
            placeholder = { Text(stringResource(R.string.rich_content_big_text_placeholder)) },
            minLines = 3,
            maxLines = 6,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * Big picture style URL input.
 */
@Composable
private fun BigPictureFields(
    bigPictureUrl: String,
    onBigPictureUrlChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.rich_content_big_picture_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        OutlinedTextField(
            value = bigPictureUrl,
            onValueChange = onBigPictureUrlChange,
            label = { Text(stringResource(R.string.rich_content_picture_url_label)) },
            placeholder = { Text(stringResource(R.string.rich_content_url_placeholder)) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * Inbox style lines input.
 * Allows adding up to 7 lines with add/remove functionality.
 */
@Composable
private fun InboxStyleFields(
    inboxLines: List<String>,
    onInboxLinesChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val maxLines = 7

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.rich_content_inbox_lines_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
                text = stringResource(R.string.rich_content_inbox_count, inboxLines.size, maxLines),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Existing lines
        inboxLines.forEachIndexed { index, line ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = line,
                    onValueChange = { newValue ->
                        val updated = inboxLines.toMutableList()
                        updated[index] = newValue
                        onInboxLinesChange(updated)
                    },
                    label = { Text(stringResource(R.string.rich_content_inbox_line_label, index + 1)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier.weight(1f),
                )

                IconButton(
                    onClick = {
                        val updated = inboxLines.toMutableList()
                        updated.removeAt(index)
                        onInboxLinesChange(updated)
                    },
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.rich_content_inbox_remove_line),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }

        // Add line button
        if (inboxLines.size < maxLines) {
            TextButton(
                onClick = {
                    val updated = inboxLines.toMutableList()
                    updated.add("")
                    onInboxLinesChange(updated)
                },
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 4.dp),
                )
                Text(stringResource(R.string.rich_content_inbox_add_line))
            }
        }
    }
}

/**
 * Progress bar configuration section.
 */
@Composable
private fun ProgressBarConfig(
    progressMax: Int,
    progressCurrent: Int,
    progressIndeterminate: Boolean,
    onProgressChange: (max: Int, current: Int, indeterminate: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isEnabled = progressMax > 0

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.rich_content_progress_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        LabeledSwitch(
            label = stringResource(R.string.rich_content_progress_enabled),
            checked = isEnabled,
            onCheckedChange = { enabled ->
                if (enabled) {
                    onProgressChange(100, 0, false)
                } else {
                    onProgressChange(0, 0, false)
                }
            },
        )

        AnimatedVisibility(
            visible = isEnabled,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LabeledSwitch(
                    label = stringResource(R.string.rich_content_progress_indeterminate),
                    checked = progressIndeterminate,
                    onCheckedChange = { indeterminate ->
                        onProgressChange(progressMax, progressCurrent, indeterminate)
                    },
                )

                AnimatedVisibility(
                    visible = !progressIndeterminate,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        NumberInput(
                            label = stringResource(R.string.rich_content_progress_max),
                            value = progressMax,
                            onValueChange = { max ->
                                onProgressChange(max, progressCurrent.coerceAtMost(max), progressIndeterminate)
                            },
                            minValue = 1,
                            maxValue = 10000,
                            modifier = Modifier.weight(1f),
                        )

                        NumberInput(
                            label = stringResource(R.string.rich_content_progress_current),
                            value = progressCurrent,
                            onValueChange = { current ->
                                onProgressChange(progressMax, current, progressIndeterminate)
                            },
                            minValue = 0,
                            maxValue = progressMax,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}
