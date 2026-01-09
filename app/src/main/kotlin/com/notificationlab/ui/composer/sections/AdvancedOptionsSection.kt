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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.notificationlab.R
import com.notificationlab.data.model.NotificationConfig
import com.notificationlab.ui.components.ColorPicker
import com.notificationlab.ui.components.ExpandableSection
import com.notificationlab.ui.components.LabeledSwitch
import com.notificationlab.ui.components.NumberInput
import com.notificationlab.ui.components.VibrationPatternInput
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Sound selection options for notifications.
 */
enum class SoundOption(val displayName: String) {
    SILENT("Silent"),
    DEFAULT("Default"),
    CUSTOM("Custom URI"),
}

/**
 * Advanced options section for the notification composer.
 *
 * Allows configuration of:
 * - Group key and group summary
 * - Sort key
 * - Timestamp
 * - Timeout duration
 * - Only alert once
 * - Local only
 * - Sound selection
 * - Vibration pattern
 * - LED color
 *
 * @param config Current notification configuration.
 * @param expanded Whether the section is expanded.
 * @param onExpandedChange Callback when expansion state changes.
 * @param onGroupKeyChange Callback when group key changes.
 * @param onIsGroupSummaryChange Callback when group summary toggle changes.
 * @param onSortKeyChange Callback when sort key changes.
 * @param onTimestampChange Callback when timestamp changes.
 * @param onTimeoutChange Callback when timeout changes.
 * @param onOnlyAlertOnceChange Callback when only alert once toggle changes.
 * @param onLocalOnlyChange Callback when local only toggle changes.
 * @param onSoundUriChange Callback when sound URI changes.
 * @param onVibrationPatternChange Callback when vibration pattern changes.
 * @param onLedColorChange Callback when LED color changes.
 * @param modifier Modifier for the section container.
 */
@Composable
fun AdvancedOptionsSection(
    config: NotificationConfig,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onGroupKeyChange: (String) -> Unit,
    onIsGroupSummaryChange: (Boolean) -> Unit,
    onSortKeyChange: (String) -> Unit,
    onTimestampChange: (Long) -> Unit,
    onTimeoutChange: (Long) -> Unit,
    onOnlyAlertOnceChange: (Boolean) -> Unit,
    onLocalOnlyChange: (Boolean) -> Unit,
    onSoundUriChange: (String?) -> Unit,
    onVibrationPatternChange: (List<Long>?) -> Unit,
    onLedColorChange: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    ExpandableSection(
        title = stringResource(R.string.composer_section_advanced),
        subtitle = stringResource(R.string.composer_section_advanced_subtitle),
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = modifier,
    ) {
        AdvancedOptionsSectionContent(
            config = config,
            onGroupKeyChange = onGroupKeyChange,
            onIsGroupSummaryChange = onIsGroupSummaryChange,
            onSortKeyChange = onSortKeyChange,
            onTimestampChange = onTimestampChange,
            onTimeoutChange = onTimeoutChange,
            onOnlyAlertOnceChange = onOnlyAlertOnceChange,
            onLocalOnlyChange = onLocalOnlyChange,
            onSoundUriChange = onSoundUriChange,
            onVibrationPatternChange = onVibrationPatternChange,
            onLedColorChange = onLedColorChange,
        )
    }
}

@Composable
private fun AdvancedOptionsSectionContent(
    config: NotificationConfig,
    onGroupKeyChange: (String) -> Unit,
    onIsGroupSummaryChange: (Boolean) -> Unit,
    onSortKeyChange: (String) -> Unit,
    onTimestampChange: (Long) -> Unit,
    onTimeoutChange: (Long) -> Unit,
    onOnlyAlertOnceChange: (Boolean) -> Unit,
    onLocalOnlyChange: (Boolean) -> Unit,
    onSoundUriChange: (String?) -> Unit,
    onVibrationPatternChange: (List<Long>?) -> Unit,
    onLedColorChange: (Int?) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Grouping Section
        Text(
            text = stringResource(R.string.advanced_grouping_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = config.groupKey,
                onValueChange = onGroupKeyChange,
                label = { Text(stringResource(R.string.advanced_group_key)) },
                placeholder = { Text(stringResource(R.string.advanced_group_key_placeholder)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier.weight(1f),
            )

            OutlinedTextField(
                value = config.sortKey,
                onValueChange = onSortKeyChange,
                label = { Text(stringResource(R.string.advanced_sort_key)) },
                placeholder = { Text(stringResource(R.string.advanced_sort_key_placeholder)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier.weight(1f),
            )
        }

        LabeledSwitch(
            label = stringResource(R.string.advanced_is_group_summary),
            checked = config.isGroupSummary,
            onCheckedChange = onIsGroupSummaryChange,
        )

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(vertical = 8.dp),
        )

        // Timestamp Section
        TimestampPicker(
            label = stringResource(R.string.advanced_timestamp),
            timestamp = config.timestamp,
            onTimestampChange = onTimestampChange,
        )

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(vertical = 8.dp),
        )

        // Timeout Section
        TimeoutInput(
            timeoutMs = config.timeoutMs,
            onTimeoutChange = onTimeoutChange,
        )

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(vertical = 8.dp),
        )

        // Behavior Toggles
        Text(
            text = stringResource(R.string.advanced_behavior_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            LabeledSwitch(
                label = stringResource(R.string.advanced_only_alert_once),
                checked = config.onlyAlertOnce,
                onCheckedChange = onOnlyAlertOnceChange,
                modifier = Modifier.weight(1f),
            )

            LabeledSwitch(
                label = stringResource(R.string.advanced_local_only),
                checked = config.localOnly,
                onCheckedChange = onLocalOnlyChange,
                modifier = Modifier.weight(1f),
            )
        }

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(vertical = 8.dp),
        )

        // Sound Section
        SoundSelector(
            soundUri = config.soundUri,
            onSoundUriChange = onSoundUriChange,
        )

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(vertical = 8.dp),
        )

        // Vibration Pattern
        VibrationPatternInput(
            label = stringResource(R.string.advanced_vibration_title),
            pattern = config.vibrationPattern,
            onPatternChange = onVibrationPatternChange,
        )

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(vertical = 8.dp),
        )

        // LED Color
        ColorPicker(
            label = stringResource(R.string.advanced_led_color),
            selectedColor = config.ledColor,
            onColorSelected = onLedColorChange,
        )
    }
}

/**
 * Timestamp picker with "Now" button and formatted display.
 */
@Composable
private fun TimestampPicker(
    label: String,
    timestamp: Long,
    onTimestampChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }
    val formattedDate = remember(timestamp) { dateFormat.format(Date(timestamp)) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = formattedDate,
                onValueChange = { },
                readOnly = true,
                label = { Text(stringResource(R.string.advanced_timestamp_current)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier.weight(1f),
            )

            Button(
                onClick = { onTimestampChange(System.currentTimeMillis()) },
            ) {
                Text(stringResource(R.string.advanced_timestamp_now))
            }
        }
    }
}

/**
 * Timeout input with seconds conversion.
 */
@Composable
private fun TimeoutInput(
    timeoutMs: Long,
    onTimeoutChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val timeoutSeconds = (timeoutMs / 1000).toInt()
    var textValue by remember(timeoutSeconds) { mutableStateOf(if (timeoutSeconds > 0) timeoutSeconds.toString() else "") }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.advanced_timeout_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        OutlinedTextField(
            value = textValue,
            onValueChange = { input ->
                val cleaned = input.filter { it.isDigit() }
                textValue = cleaned
                val seconds = cleaned.toIntOrNull() ?: 0
                onTimeoutChange(seconds * 1000L)
            },
            label = { Text(stringResource(R.string.advanced_timeout_label)) },
            placeholder = { Text(stringResource(R.string.advanced_timeout_placeholder)) },
            supportingText = {
                Text(
                    text = stringResource(R.string.advanced_timeout_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * Sound selection component with Silent/Default/Custom options.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SoundSelector(
    soundUri: String?,
    onSoundUriChange: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    var customUri by remember(soundUri) {
        mutableStateOf(
            when (soundUri) {
                null, "", "silent", "default" -> ""
                else -> soundUri
            },
        )
    }

    val currentOption = when (soundUri) {
        null, "", "silent" -> SoundOption.SILENT
        "default" -> SoundOption.DEFAULT
        else -> SoundOption.CUSTOM
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.advanced_sound_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedTextField(
                value = currentOption.displayName,
                onValueChange = { },
                readOnly = true,
                label = { Text(stringResource(R.string.advanced_sound_type)) },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth(),
                singleLine = true,
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                SoundOption.entries.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.displayName) },
                        onClick = {
                            when (option) {
                                SoundOption.SILENT -> onSoundUriChange(null)
                                SoundOption.DEFAULT -> onSoundUriChange("default")
                                SoundOption.CUSTOM -> {
                                    if (customUri.isNotBlank()) {
                                        onSoundUriChange(customUri)
                                    }
                                }
                            }
                            expanded = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                    )
                }
            }
        }

        // Custom URI input
        AnimatedVisibility(
            visible = currentOption == SoundOption.CUSTOM,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            OutlinedTextField(
                value = customUri,
                onValueChange = { uri ->
                    customUri = uri
                    if (uri.isNotBlank()) {
                        onSoundUriChange(uri)
                    }
                },
                label = { Text(stringResource(R.string.advanced_sound_uri)) },
                placeholder = { Text(stringResource(R.string.advanced_sound_uri_placeholder)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
