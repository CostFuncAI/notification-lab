package com.notificationlab.ui.composer.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.notificationlab.R
import com.notificationlab.data.model.ActionIcon
import com.notificationlab.data.model.ActionType
import com.notificationlab.data.model.NotificationAction
import com.notificationlab.ui.components.LabeledDropdown

/**
 * Editor component for a single notification action.
 *
 * Allows configuring:
 * - Action icon
 * - Action label
 * - Action type (Open App, Dismiss, Custom)
 *
 * @param action The action being edited.
 * @param index The 1-based index of this action in the list.
 * @param onActionChange Callback when the action configuration changes.
 * @param onDelete Callback to delete this action.
 * @param modifier Modifier for the component container.
 */
@Composable
fun ActionItemEditor(
    action: NotificationAction,
    index: Int,
    onActionChange: (NotificationAction) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        ),
        shape = MaterialTheme.shapes.small,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header with index and delete button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.action_item_title, index),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                IconButton(
                    onClick = onDelete,
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.action_item_delete),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }

            // Icon and Label row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LabeledDropdown(
                    label = stringResource(R.string.action_item_icon),
                    selectedValue = action.icon,
                    options = ActionIcon.entries,
                    onValueChange = { icon ->
                        onActionChange(action.copy(icon = icon))
                    },
                    valueLabel = { it.displayName },
                    modifier = Modifier.weight(1f),
                )

                OutlinedTextField(
                    value = action.label,
                    onValueChange = { label ->
                        onActionChange(action.copy(label = label))
                    },
                    label = { Text(stringResource(R.string.action_item_label)) },
                    placeholder = { Text(stringResource(R.string.action_item_label_placeholder)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier.weight(1f),
                )
            }

            // Action type dropdown
            LabeledDropdown(
                label = stringResource(R.string.action_item_type),
                selectedValue = action.actionType,
                options = ActionType.entries,
                onValueChange = { type ->
                    onActionChange(action.copy(actionType = type))
                },
                valueLabel = { it.displayName },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
