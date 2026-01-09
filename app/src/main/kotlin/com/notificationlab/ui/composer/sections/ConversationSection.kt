package com.notificationlab.ui.composer.sections

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import com.notificationlab.data.model.NotificationConfig
import com.notificationlab.ui.components.ExpandableSection
import com.notificationlab.ui.components.LabeledSwitch
import com.notificationlab.ui.composer.components.MessageItemEditor

/**
 * Conversation section for the notification composer.
 *
 * Allows configuration of:
 * - MessagingStyle enable/disable
 * - Conversation title
 * - Group conversation toggle
 * - Up to 10 messages
 * - Typing indicator toggle
 *
 * @param config Current notification configuration.
 * @param expanded Whether the section is expanded.
 * @param onExpandedChange Callback when expansion state changes.
 * @param onMessagingStyleChange Callback when MessagingStyle is toggled.
 * @param onConversationTitleChange Callback when conversation title changes.
 * @param onGroupConversationChange Callback when group conversation toggle changes.
 * @param onMessagesChange Callback when messages list changes.
 * @param onTypingIndicatorChange Callback when typing indicator toggle changes.
 * @param modifier Modifier for the section container.
 */
@Composable
fun ConversationSection(
    config: NotificationConfig,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onMessagingStyleChange: (Boolean) -> Unit,
    onConversationTitleChange: (String) -> Unit,
    onGroupConversationChange: (Boolean) -> Unit,
    onMessagesChange: (List<ConversationMessage>) -> Unit,
    onTypingIndicatorChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    ExpandableSection(
        title = stringResource(R.string.composer_section_conversation),
        subtitle = stringResource(R.string.composer_section_conversation_subtitle),
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = modifier,
    ) {
        ConversationSectionContent(
            config = config,
            onMessagingStyleChange = onMessagingStyleChange,
            onConversationTitleChange = onConversationTitleChange,
            onGroupConversationChange = onGroupConversationChange,
            onMessagesChange = onMessagesChange,
            onTypingIndicatorChange = onTypingIndicatorChange,
        )
    }
}

@Composable
private fun ConversationSectionContent(
    config: NotificationConfig,
    onMessagingStyleChange: (Boolean) -> Unit,
    onConversationTitleChange: (String) -> Unit,
    onGroupConversationChange: (Boolean) -> Unit,
    onMessagesChange: (List<ConversationMessage>) -> Unit,
    onTypingIndicatorChange: (Boolean) -> Unit,
) {
    val maxMessages = 10
    val canAddMore = config.messages.size < maxMessages

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Enable MessagingStyle toggle
        LabeledSwitch(
            label = stringResource(R.string.conversation_enable_messaging_style),
            checked = config.messagingStyleEnabled,
            onCheckedChange = onMessagingStyleChange,
        )

        AnimatedVisibility(
            visible = config.messagingStyleEnabled,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Conversation settings
                OutlinedTextField(
                    value = config.conversationTitle,
                    onValueChange = onConversationTitleChange,
                    label = { Text(stringResource(R.string.conversation_title_label)) },
                    placeholder = { Text(stringResource(R.string.conversation_title_placeholder)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    LabeledSwitch(
                        label = stringResource(R.string.conversation_is_group),
                        checked = config.isGroupConversation,
                        onCheckedChange = onGroupConversationChange,
                        modifier = Modifier.weight(1f),
                    )

                    LabeledSwitch(
                        label = stringResource(R.string.conversation_typing_indicator),
                        checked = config.showTypingIndicator,
                        onCheckedChange = onTypingIndicatorChange,
                        modifier = Modifier.weight(1f),
                    )
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )

                // Messages section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.conversation_messages_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Text(
                        text = stringResource(R.string.conversation_messages_count, config.messages.size, maxMessages),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // Message items
                config.messages.forEachIndexed { index, message ->
                    MessageItemEditor(
                        message = message,
                        index = index + 1,
                        onMessageChange = { updatedMessage ->
                            val updated = config.messages.toMutableList()
                            updated[index] = updatedMessage
                            onMessagesChange(updated)
                        },
                        onDelete = {
                            val updated = config.messages.toMutableList()
                            updated.removeAt(index)
                            onMessagesChange(updated)
                        },
                    )
                }

                // Add message button
                if (canAddMore) {
                    Button(
                        onClick = {
                            val updated = config.messages.toMutableList()
                            updated.add(
                                ConversationMessage(
                                    sender = "",
                                    text = "",
                                    timestamp = System.currentTimeMillis(),
                                    isUser = false,
                                ),
                            )
                            onMessagesChange(updated)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 8.dp),
                        )
                        Text(stringResource(R.string.conversation_add_message))
                    }
                }
            }
        }
    }
}
