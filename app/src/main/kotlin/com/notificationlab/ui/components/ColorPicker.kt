package com.notificationlab.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.notificationlab.R

/**
 * Preset colors available for selection.
 */
private val PRESET_COLORS = listOf(
    0xFFE53935.toInt(), // Red
    0xFFD81B60.toInt(), // Pink
    0xFF8E24AA.toInt(), // Purple
    0xFF5E35B1.toInt(), // Deep Purple
    0xFF3949AB.toInt(), // Indigo
    0xFF1E88E5.toInt(), // Blue
    0xFF039BE5.toInt(), // Light Blue
    0xFF00ACC1.toInt(), // Cyan
    0xFF00897B.toInt(), // Teal
    0xFF43A047.toInt(), // Green
    0xFF7CB342.toInt(), // Light Green
    0xFFFDD835.toInt(), // Yellow
    0xFFFFB300.toInt(), // Amber
    0xFFFB8C00.toInt(), // Orange
    0xFFF4511E.toInt(), // Deep Orange
    0xFF6D4C41.toInt(), // Brown
    0xFF757575.toInt(), // Grey
    0xFF546E7A.toInt(), // Blue Grey
    0xFF000000.toInt(), // Black
    0xFFFFFFFF.toInt(), // White
)

/**
 * A color picker component with preset swatches and hex input.
 *
 * @param label The label text for the color picker.
 * @param selectedColor The currently selected color (ARGB integer), or null for no selection.
 * @param onColorSelected Callback when a color is selected, null to clear.
 * @param modifier Modifier for the component container.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorPicker(
    label: String,
    selectedColor: Int?,
    onColorSelected: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var hexInput by remember(selectedColor) {
        mutableStateOf(selectedColor?.let { colorToHex(it) } ?: "")
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Label with preview and clear
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Current color preview
                if (selectedColor != null) {
                    ColorSwatch(
                        color = selectedColor,
                        isSelected = true,
                        onClick = { },
                        modifier = Modifier.size(32.dp),
                    )
                }

                // Clear button
                if (selectedColor != null) {
                    IconButton(
                        onClick = {
                            hexInput = ""
                            onColorSelected(null)
                        },
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = stringResource(R.string.color_picker_clear),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Hex input field
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = hexInput,
                onValueChange = { input ->
                    // Only allow valid hex characters
                    val cleaned = input.uppercase().filter { it in '0'..'9' || it in 'A'..'F' }
                    if (cleaned.length <= 6) {
                        hexInput = cleaned
                        if (cleaned.length == 6) {
                            parseHexColor(cleaned)?.let { onColorSelected(it) }
                        }
                    }
                },
                label = { Text(stringResource(R.string.color_picker_hex_label)) },
                placeholder = { Text(stringResource(R.string.color_picker_hex_placeholder)) },
                prefix = { Text("#") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Preset color swatches
        Text(
            text = stringResource(R.string.color_picker_presets),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PRESET_COLORS.forEach { color ->
                ColorSwatch(
                    color = color,
                    isSelected = selectedColor == color,
                    onClick = {
                        hexInput = colorToHex(color)
                        onColorSelected(color)
                    },
                )
            }
        }
    }
}

/**
 * A single color swatch circle.
 */
@Composable
private fun ColorSwatch(
    color: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val composeColor = Color(color)
    val isLight = isColorLight(color)

    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(composeColor)
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                },
                shape = CircleShape,
            )
            .clickable(
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = stringResource(R.string.color_picker_selected),
                tint = if (isLight) Color.Black else Color.White,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * Converts an ARGB color integer to a hex string (without #).
 */
private fun colorToHex(color: Int): String {
    return String.format("%06X", color and 0xFFFFFF)
}

/**
 * Parses a hex string to an ARGB color integer.
 * Returns null if the string is invalid.
 */
private fun parseHexColor(hex: String): Int? {
    return try {
        if (hex.length == 6) {
            // Add full opacity
            (0xFF shl 24) or hex.toLong(16).toInt()
        } else {
            null
        }
    } catch (_: NumberFormatException) {
        null
    }
}

/**
 * Determines if a color is light (for choosing contrasting text color).
 */
private fun isColorLight(color: Int): Boolean {
    val red = (color shr 16) and 0xFF
    val green = (color shr 8) and 0xFF
    val blue = color and 0xFF
    // Using relative luminance formula
    val luminance = (0.299 * red + 0.587 * green + 0.114 * blue) / 255
    return luminance > 0.5
}
