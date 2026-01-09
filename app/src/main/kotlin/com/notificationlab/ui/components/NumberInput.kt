package com.notificationlab.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType

/**
 * A number input field with validation for min/max range.
 *
 * @param label The label text for the input field.
 * @param value The current integer value.
 * @param onValueChange Callback when the value changes (validated).
 * @param modifier Modifier for the text field.
 * @param minValue Minimum allowed value (default 0).
 * @param maxValue Maximum allowed value (default Int.MAX_VALUE).
 * @param enabled Whether the input is enabled.
 */
@Composable
fun NumberInput(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minValue: Int = 0,
    maxValue: Int = Int.MAX_VALUE,
    enabled: Boolean = true,
) {
    // Keep track of the text to allow empty state while editing
    var textValue by remember(value) { mutableStateOf(value.toString()) }

    OutlinedTextField(
        value = textValue,
        onValueChange = { newText ->
            // Allow empty or valid numbers only
            when {
                newText.isEmpty() -> {
                    textValue = newText
                    onValueChange(minValue)
                }

                newText.all { it.isDigit() } -> {
                    textValue = newText
                    val parsed = newText.toIntOrNull() ?: minValue
                    val clamped = parsed.coerceIn(minValue, maxValue)
                    onValueChange(clamped)
                }
                // Ignore invalid input
            }
        },
        label = { Text(text = label) },
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        supportingText = {
            if (maxValue < Int.MAX_VALUE) {
                Text(
                    text = "$minValue - $maxValue",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        modifier = modifier.fillMaxWidth(),
    )
}
