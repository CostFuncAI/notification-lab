package com.notificationlab.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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

/**
 * Preset vibration patterns.
 */
enum class VibrationPreset(val displayName: String, val pattern: List<Long>) {
    SHORT("Short", listOf(0, 100)),
    LONG("Long", listOf(0, 500)),
    DOUBLE("Double", listOf(0, 100, 100, 100)),
    TRIPLE("Triple", listOf(0, 100, 100, 100, 100, 100)),
    SOS("SOS", listOf(0, 100, 100, 100, 100, 100, 300, 300, 300, 300, 300, 300, 100, 100, 100, 100, 100)),
    HEARTBEAT("Heartbeat", listOf(0, 100, 200, 100)),
    RAMP_UP("Ramp Up", listOf(0, 50, 50, 100, 50, 200, 50, 400)),
    ;

    companion object {
        fun fromPattern(pattern: List<Long>?): VibrationPreset? {
            return entries.find { it.pattern == pattern }
        }
    }
}

/**
 * A component for inputting vibration patterns.
 *
 * Supports both preset patterns and custom comma-separated millisecond values.
 *
 * @param label The label text for the input.
 * @param pattern The current vibration pattern, or null for no vibration.
 * @param onPatternChange Callback when the pattern changes.
 * @param modifier Modifier for the component container.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VibrationPatternInput(
    label: String,
    pattern: List<Long>?,
    onPatternChange: (List<Long>?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var textValue by remember(pattern) {
        mutableStateOf(pattern?.joinToString(", ") ?: "")
    }
    var presetsExpanded by remember { mutableStateOf(false) }
    val currentPreset = VibrationPreset.fromPattern(pattern)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Label
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        // Preset selector
        ExposedDropdownMenuBox(
            expanded = presetsExpanded,
            onExpandedChange = { presetsExpanded = it },
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedTextField(
                value = currentPreset?.displayName
                    ?: if (pattern != null) {
                        stringResource(R.string.vibration_custom)
                    } else {
                        stringResource(R.string.vibration_none)
                    },
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.vibration_preset_label)) },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = presetsExpanded)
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
                expanded = presetsExpanded,
                onDismissRequest = { presetsExpanded = false },
            ) {
                // None option
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.vibration_none)) },
                    onClick = {
                        textValue = ""
                        onPatternChange(null)
                        presetsExpanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )

                // Presets
                VibrationPreset.entries.forEach { preset ->
                    DropdownMenuItem(
                        text = { Text(preset.displayName) },
                        onClick = {
                            textValue = preset.pattern.joinToString(", ")
                            onPatternChange(preset.pattern)
                            presetsExpanded = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                    )
                }
            }
        }

        // Custom pattern input
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = textValue,
                onValueChange = { input ->
                    // Allow digits, commas, and spaces
                    val cleaned = input.filter { it.isDigit() || it == ',' || it == ' ' }
                    textValue = cleaned

                    // Parse pattern
                    val parsed = parsePattern(cleaned)
                    if (parsed != null && parsed.isNotEmpty()) {
                        onPatternChange(parsed)
                    } else if (cleaned.isBlank()) {
                        onPatternChange(null)
                    }
                },
                label = { Text(stringResource(R.string.vibration_pattern_label)) },
                placeholder = { Text(stringResource(R.string.vibration_pattern_placeholder)) },
                supportingText = {
                    Text(
                        text = stringResource(R.string.vibration_pattern_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                trailingIcon = {
                    if (textValue.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                textValue = ""
                                onPatternChange(null)
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = stringResource(R.string.vibration_clear),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/**
 * Parses a comma-separated string of millisecond values into a Long list.
 * Returns null if parsing fails or the result would be empty.
 */
private fun parsePattern(input: String): List<Long>? {
    if (input.isBlank()) return null

    return try {
        input.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { it.toLong() }
            .takeIf { it.isNotEmpty() }
    } catch (_: NumberFormatException) {
        null
    }
}
