package com.notificationlab.ui.composer.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.notificationlab.R

/**
 * Send controls section with Send Now, Delayed, Multiple, Save, and Reset buttons.
 *
 * @param isLoading Whether a send operation is in progress.
 * @param onSendNow Callback when Send Now is clicked.
 * @param onSendDelayed Callback when delayed send is requested with delay in seconds.
 * @param onSendMultiple Callback when multiple send is requested with count and interval.
 * @param onSaveTemplate Callback when Save as Template is clicked.
 * @param onReset Callback when Reset is clicked.
 * @param modifier Modifier for the section container.
 */
@Composable
fun SendControlsSection(
    isLoading: Boolean,
    onSendNow: () -> Unit,
    onSendDelayed: (delaySeconds: Int) -> Unit,
    onSendMultiple: (count: Int, intervalSeconds: Int) -> Unit,
    onSaveTemplate: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDelayDialog by remember { mutableStateOf(false) }
    var showMultipleDialog by remember { mutableStateOf(false) }

    val sendDescription = stringResource(R.string.cd_send_notification)
    val delayedDescription = stringResource(R.string.cd_send_delayed)
    val multipleDescription = stringResource(R.string.cd_send_multiple)
    val saveDescription = stringResource(R.string.cd_save_template)
    val resetDescription = stringResource(R.string.cd_reset_form)
    val loadingDescription = stringResource(R.string.cd_loading)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Primary Send Now button
        Button(
            onClick = onSendNow,
            enabled = !isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .semantics {
                    contentDescription = if (isLoading) loadingDescription else sendDescription
                },
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.composer_sending),
                    style = MaterialTheme.typography.labelLarge,
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.composer_send_now),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }

        // Secondary action buttons row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Delayed send button
            OutlinedButton(
                onClick = { showDelayDialog = true },
                enabled = !isLoading,
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = delayedDescription },
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.send_delayed),
                    style = MaterialTheme.typography.labelMedium,
                )
            }

            // Multiple send button
            OutlinedButton(
                onClick = { showMultipleDialog = true },
                enabled = !isLoading,
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = multipleDescription },
            ) {
                Icon(
                    imageVector = Icons.Default.Repeat,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.send_multiple),
                    style = MaterialTheme.typography.labelMedium,
                )
            }

            // Save as Template button
            OutlinedButton(
                onClick = onSaveTemplate,
                enabled = !isLoading,
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = saveDescription },
            ) {
                Icon(
                    imageVector = Icons.Default.Bookmark,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.send_save),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }

        // Reset button
        TextButton(
            onClick = onReset,
            enabled = !isLoading,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .semantics { contentDescription = resetDescription },
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.composer_reset),
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }

    // Dialogs
    if (showDelayDialog) {
        DelayPickerDialog(
            onDismiss = { showDelayDialog = false },
            onDelaySelected = { seconds ->
                showDelayDialog = false
                onSendDelayed(seconds)
            },
        )
    }

    if (showMultipleDialog) {
        MultipleSendDialog(
            onDismiss = { showMultipleDialog = false },
            onConfirm = { count, interval ->
                showMultipleDialog = false
                onSendMultiple(count, interval)
            },
        )
    }
}
