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
import com.notificationlab.data.model.ConversationMessage
import com.notificationlab.ui.components.LabeledSwitch

/**
 * Editor component for a single conversation message.
 *
 * Allows configuring:
 * - Sender name
 * - Message text
 * - Whether the message is from the user (vs. another participant)
 * - Avatar URL
 *
 * @param message The message being edited.
 * @param index The 1-based index of this message in the conversation.
 * @param onMessageChange Callback when the message configuration changes.
 * @param onDelete Callback to delete this message.
 * @param modifier Modifier for the component container.
 */
@Composable
fun MessageItemEditor(
    message: ConversationMessage,
    index: Int,
    onMessageChange: (ConversationMessage) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (message.isUser) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            },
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
                    text = stringResource(R.string.message_item_title, index),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                IconButton(
                    onClick = onDelete,
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.message_item_delete),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }

            // From Me switch
            LabeledSwitch(
                label = stringResource(R.string.message_item_from_me),
                checked = message.isUser,
                onCheckedChange = { isUser ->
                    onMessageChange(message.copy(isUser = isUser))
                },
            )

            // Sender name and avatar row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = message.sender,
                    onValueChange = { sender ->
                        onMessageChange(message.copy(sender = sender))
                    },
                    label = { Text(stringResource(R.string.message_item_sender)) },
                    placeholder = { Text(stringResource(R.string.message_item_sender_placeholder)) },
                    singleLine = true,
                    enabled = !message.isUser,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        disabledBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        disabledTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    ),
                    modifier = Modifier.weight(1f),
                )

                OutlinedTextField(
                    value = message.avatarUrl ?: "",
                    onValueChange = { url ->
                        onMessageChange(message.copy(avatarUrl = url.ifBlank { null }))
                    },
                    label = { Text(stringResource(R.string.message_item_avatar_url)) },
                    placeholder = { Text(stringResource(R.string.message_item_avatar_placeholder)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier.weight(1f),
                )
            }

            // Message text
            OutlinedTextField(
                value = message.text,
                onValueChange = { text ->
                    onMessageChange(message.copy(text = text))
                },
                label = { Text(stringResource(R.string.message_item_text)) },
                placeholder = { Text(stringResource(R.string.message_item_text_placeholder)) },
                minLines = 2,
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
