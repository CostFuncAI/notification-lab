package com.notificationlab.ui.templates.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.notificationlab.R

/**
 * Context menu for template actions (long-press menu).
 *
 * @param isUserTemplate Whether this is a user-created template.
 * @param templateName Name of the template for display.
 * @param expanded Whether the menu is currently shown.
 * @param onDismiss Callback when menu is dismissed.
 * @param onSendNow Callback when "Send Now" is selected.
 * @param onEdit Callback when "Edit" is selected (load into composer).
 * @param onDuplicate Callback when "Duplicate" is selected.
 * @param onDelete Callback when "Delete" is selected (user templates only).
 */
@Composable
fun TemplateContextMenu(
    isUserTemplate: Boolean,
    templateName: String,
    expanded: Boolean,
    onDismiss: () -> Unit,
    onSendNow: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier.width(200.dp),
    ) {
        // Template name header
        Text(
            text = templateName,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            maxLines = 1,
        )

        HorizontalDivider()

        // Send Now
        DropdownMenuItem(
            text = { Text(stringResource(R.string.template_menu_send_now)) },
            onClick = {
                onDismiss()
                onSendNow()
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                )
            },
        )

        // Edit (load into composer)
        DropdownMenuItem(
            text = { Text(stringResource(R.string.template_menu_edit)) },
            onClick = {
                onDismiss()
                onEdit()
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                )
            },
        )

        // Duplicate
        DropdownMenuItem(
            text = { Text(stringResource(R.string.template_menu_duplicate)) },
            onClick = {
                onDismiss()
                onDuplicate()
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = null,
                )
            },
        )

        // Delete (user templates only)
        if (isUserTemplate) {
            HorizontalDivider()
            DropdownMenuItem(
                text = {
                    Text(
                        text = stringResource(R.string.template_menu_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                },
                onClick = {
                    onDismiss()
                    onDelete()
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                    )
                },
            )
        }
    }
}
