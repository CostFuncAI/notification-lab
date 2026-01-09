package com.notificationlab.ui.history.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.notificationlab.R
import com.notificationlab.data.model.HistoryEntry
import com.notificationlab.data.model.NotificationStyle
import com.notificationlab.util.RelativeTimeFormatter

/**
 * Bottom sheet showing detailed information about a history entry.
 *
 * @param entry The history entry to display details for.
 * @param onResend Callback when user wants to resend the notification.
 * @param onEditAndResend Callback when user wants to edit and resend.
 * @param onDismiss Callback when the sheet is dismissed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryDetailSheet(
    entry: HistoryEntry,
    onResend: () -> Unit,
    onEditAndResend: () -> Unit,
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        HistoryDetailContent(
            entry = entry,
            onResend = onResend,
            onEditAndResend = onEditAndResend,
        )
    }
}

@Composable
private fun HistoryDetailContent(
    entry: HistoryEntry,
    onResend: () -> Unit,
    onEditAndResend: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
    ) {
        // Header with icon and status
        HeaderSection(entry = entry)

        Spacer(modifier = Modifier.height(24.dp))

        // Notification details
        DetailsSection(entry = entry)

        Spacer(modifier = Modifier.height(24.dp))

        // Action buttons
        ActionButtons(
            onResend = onResend,
            onEditAndResend = onEditAndResend,
        )
    }
}

@Composable
private fun HeaderSection(
    entry: HistoryEntry,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // App icon
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.config.sourceAppName.ifEmpty { "Notification Lab" },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = RelativeTimeFormatter.formatAbsolute(entry.sentAt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Status indicator
        StatusBadge(wasSuccessful = entry.wasSuccessful)
    }
}

@Composable
private fun StatusBadge(
    wasSuccessful: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(
                if (wasSuccessful) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.errorContainer
                },
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = if (wasSuccessful) Icons.Default.CheckCircle else Icons.Default.Error,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = if (wasSuccessful) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onErrorContainer
            },
        )
        Text(
            text = if (wasSuccessful) {
                stringResource(R.string.history_status_success)
            } else {
                stringResource(R.string.history_status_error)
            },
            style = MaterialTheme.typography.labelSmall,
            color = if (wasSuccessful) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onErrorContainer
            },
        )
    }
}

@Composable
private fun DetailsSection(
    entry: HistoryEntry,
    modifier: Modifier = Modifier,
) {
    val config = entry.config

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Title
        if (config.title.isNotBlank()) {
            DetailRow(
                label = stringResource(R.string.history_detail_title),
                value = config.title,
            )
        }

        // Text
        if (config.text.isNotBlank()) {
            DetailRow(
                label = stringResource(R.string.history_detail_text),
                value = config.text,
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Style
        DetailRow(
            label = stringResource(R.string.history_detail_style),
            value = if (config.messagingStyleEnabled) {
                NotificationStyle.MESSAGING.displayName
            } else {
                config.style.displayName
            },
        )

        // Priority
        DetailRow(
            label = stringResource(R.string.history_detail_priority),
            value = config.priority.displayName,
        )

        // Category
        DetailRow(
            label = stringResource(R.string.history_detail_category),
            value = config.category.displayName,
        )

        // Visibility
        DetailRow(
            label = stringResource(R.string.history_detail_visibility),
            value = config.visibility.displayName,
        )

        // Actions count
        if (config.actions.isNotEmpty() || config.replyEnabled) {
            val actionsText = buildString {
                if (config.actions.isNotEmpty()) {
                    append("${config.actions.size} button(s)")
                }
                if (config.replyEnabled) {
                    if (isNotEmpty()) append(", ")
                    append("Reply enabled")
                }
            }
            DetailRow(
                label = stringResource(R.string.history_detail_actions),
                value = actionsText,
            )
        }

        // Messaging style details
        if (config.messagingStyleEnabled && config.messages.isNotEmpty()) {
            DetailRow(
                label = stringResource(R.string.history_detail_messages),
                value = "${config.messages.size} message(s)",
            )
        }

        // Error message if failed
        if (!entry.wasSuccessful && !entry.errorMessage.isNullOrBlank()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            DetailRow(
                label = stringResource(R.string.history_detail_error),
                value = entry.errorMessage,
                valueColor = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = valueColor,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun ActionButtons(
    onResend: () -> Unit,
    onEditAndResend: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedButton(
            onClick = onEditAndResend,
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.history_edit_and_resend))
        }

        Button(
            onClick = onResend,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
            ),
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.history_resend))
        }
    }
}
