package com.notificationlab.ui.composer.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.notificationlab.R
import com.notificationlab.data.model.NotificationCategory
import com.notificationlab.data.model.NotificationConfig
import com.notificationlab.data.model.NotificationPriority
import com.notificationlab.data.model.NotificationVisibility
import com.notificationlab.ui.components.LabeledDropdown
import com.notificationlab.ui.components.LabeledSwitch
import com.notificationlab.ui.components.NumberInput
import com.notificationlab.ui.composer.ValidationErrors

/**
 * Section containing basic notification properties.
 *
 * Includes title, text, priority, category, channel ID, visibility,
 * auto-cancel, ongoing, and badge count.
 *
 * @param config Current notification configuration.
 * @param validationErrors Current validation errors.
 * @param onTitleChange Callback when title changes.
 * @param onTextChange Callback when text changes.
 * @param onPriorityChange Callback when priority changes.
 * @param onCategoryChange Callback when category changes.
 * @param onChannelIdChange Callback when channel ID changes.
 * @param onVisibilityChange Callback when visibility changes.
 * @param onAutoCancelChange Callback when auto-cancel changes.
 * @param onOngoingChange Callback when ongoing changes.
 * @param onBadgeCountChange Callback when badge count changes.
 * @param modifier Modifier for the section container.
 */
@Composable
fun BasicPropertiesSection(
    config: NotificationConfig,
    validationErrors: ValidationErrors,
    onTitleChange: (String) -> Unit,
    onTextChange: (String) -> Unit,
    onPriorityChange: (NotificationPriority) -> Unit,
    onCategoryChange: (NotificationCategory) -> Unit,
    onChannelIdChange: (String) -> Unit,
    onVisibilityChange: (NotificationVisibility) -> Unit,
    onAutoCancelChange: (Boolean) -> Unit,
    onOngoingChange: (Boolean) -> Unit,
    onBadgeCountChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Title field (required)
        OutlinedTextField(
            value = config.title,
            onValueChange = onTitleChange,
            label = { Text(stringResource(R.string.composer_field_title)) },
            placeholder = { Text(stringResource(R.string.composer_field_title_hint)) },
            isError = validationErrors.titleError != null,
            supportingText = validationErrors.titleError?.let {
                { Text(text = it, color = MaterialTheme.colorScheme.error) }
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                errorBorderColor = MaterialTheme.colorScheme.error,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        // Text/Content field (required)
        OutlinedTextField(
            value = config.text,
            onValueChange = onTextChange,
            label = { Text(stringResource(R.string.composer_field_text)) },
            placeholder = { Text(stringResource(R.string.composer_field_text_hint)) },
            isError = validationErrors.textError != null,
            supportingText = validationErrors.textError?.let {
                { Text(text = it, color = MaterialTheme.colorScheme.error) }
            },
            minLines = 2,
            maxLines = 4,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                errorBorderColor = MaterialTheme.colorScheme.error,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(vertical = 8.dp),
        )

        // Priority and Category dropdowns
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LabeledDropdown(
                label = stringResource(R.string.composer_field_priority),
                selectedValue = config.priority,
                options = NotificationPriority.entries,
                onValueChange = onPriorityChange,
                valueLabel = { it.displayName },
                modifier = Modifier.weight(1f),
            )

            LabeledDropdown(
                label = stringResource(R.string.composer_field_category),
                selectedValue = config.category,
                options = NotificationCategory.entries,
                onValueChange = onCategoryChange,
                valueLabel = { it.displayName },
                modifier = Modifier.weight(1f),
            )
        }

        // Visibility and Channel ID
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LabeledDropdown(
                label = stringResource(R.string.composer_field_visibility),
                selectedValue = config.visibility,
                options = NotificationVisibility.entries,
                onValueChange = onVisibilityChange,
                valueLabel = { it.displayName },
                modifier = Modifier.weight(1f),
            )

            OutlinedTextField(
                value = config.channelId,
                onValueChange = onChannelIdChange,
                label = { Text(stringResource(R.string.composer_field_channel_id)) },
                placeholder = { Text(stringResource(R.string.composer_field_channel_id_hint)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier.weight(1f),
            )
        }

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(vertical = 8.dp),
        )

        // Auto Cancel and Ongoing switches
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            LabeledSwitch(
                label = stringResource(R.string.composer_field_auto_cancel),
                checked = config.autoCancel,
                onCheckedChange = onAutoCancelChange,
                modifier = Modifier.weight(1f),
            )

            LabeledSwitch(
                label = stringResource(R.string.composer_field_ongoing),
                checked = config.ongoing,
                onCheckedChange = onOngoingChange,
                modifier = Modifier.weight(1f),
            )
        }

        // Badge count
        NumberInput(
            label = stringResource(R.string.composer_field_badge_count),
            value = config.badgeCount,
            onValueChange = onBadgeCountChange,
            minValue = 0,
            maxValue = 999,
            modifier = Modifier.fillMaxWidth(0.5f),
        )
    }
}
