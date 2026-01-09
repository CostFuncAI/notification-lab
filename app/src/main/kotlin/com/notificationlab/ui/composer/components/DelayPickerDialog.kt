package com.notificationlab.ui.composer.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.notificationlab.R

/**
 * Delay option for the delay picker.
 *
 * @property seconds The delay in seconds.
 * @property label The display label for the option.
 */
data class DelayOption(
    val seconds: Int,
    val label: String,
)

/**
 * Dialog for selecting a delay before sending the notification.
 *
 * @param onDismiss Callback when dialog is dismissed.
 * @param onDelaySelected Callback when a delay is selected, in seconds.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DelayPickerDialog(
    onDismiss: () -> Unit,
    onDelaySelected: (seconds: Int) -> Unit,
) {
    val delayOptions = remember {
        listOf(
            DelayOption(5, "5s"),
            DelayOption(10, "10s"),
            DelayOption(30, "30s"),
            DelayOption(60, "1m"),
            DelayOption(300, "5m"),
        )
    }

    var selectedDelay by remember { mutableIntStateOf(5) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.delay_dialog_title),
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.delay_dialog_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(16.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    delayOptions.forEach { option ->
                        FilterChip(
                            selected = selectedDelay == option.seconds,
                            onClick = { selectedDelay = option.seconds },
                            label = {
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onDelaySelected(selectedDelay) },
            ) {
                Text(stringResource(R.string.delay_dialog_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )
}
