package com.notificationlab.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Extended colors that are not part of Material 3 color scheme.
 * These semantic colors are used for status indicators and feedback.
 */
data class ExtendedColors(
    val success: Color = Success,
    val info: Color = Info,
)

val LocalExtendedColors = staticCompositionLocalOf { ExtendedColors() }

private val DarkColorScheme = darkColorScheme(
    primary = Orange,
    onPrimary = Color.Black,
    primaryContainer = OrangeDark,
    onPrimaryContainer = Color.White,
    secondary = OrangeLight,
    onSecondary = Color.Black,
    background = Background,
    onBackground = OnSurface,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    error = Error,
    onError = Color.Black,
)

/**
 * Notification Lab theme.
 *
 * Uses a dark theme with orange as the primary accent color.
 * Extended colors (success, info) are provided via CompositionLocal.
 */
@Composable
fun NotificationLabTheme(
    content: @Composable () -> Unit,
) {
    val extendedColors = ExtendedColors()

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = DarkColorScheme,
            content = content,
        )
    }
}

/**
 * Access extended colors from the current theme.
 */
object NotificationLabTheme {
    val extendedColors: ExtendedColors
        @Composable
        get() = LocalExtendedColors.current
}
