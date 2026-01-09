package com.notificationlab.ui.composer

import com.notificationlab.data.model.InstalledApp
import com.notificationlab.data.model.NotificationConfig

/**
 * UI state for the Composer screen.
 *
 * @property config The current notification configuration being built.
 * @property selectedApp The currently selected source app, or null for "Self".
 * @property installedApps All installed apps on the device.
 * @property filteredApps Apps filtered by the current search query.
 * @property presetApps Commonly used apps for quick selection.
 * @property appSearchQuery Current search query for filtering apps.
 * @property isLoading Whether the screen is in a loading state.
 * @property sendResult Result of the last send operation.
 * @property validationErrors Current validation errors for form fields.
 * @property expandedSections Set of currently expanded collapsible sections.
 * @property hasNotificationPermission Whether notification permission is granted.
 * @property isPermanentlyDenied Whether permission was permanently denied.
 */
data class ComposerUiState(
    val config: NotificationConfig = NotificationConfig(),
    val selectedApp: InstalledApp? = null,
    val installedApps: List<InstalledApp> = emptyList(),
    val filteredApps: List<InstalledApp> = emptyList(),
    val presetApps: List<InstalledApp> = emptyList(),
    val appSearchQuery: String = "",
    val isLoading: Boolean = false,
    val sendResult: SendResult? = null,
    val validationErrors: ValidationErrors = ValidationErrors(),
    val expandedSections: Set<ComposerSection> = emptySet(),
    val hasNotificationPermission: Boolean = true,
    val isPermanentlyDenied: Boolean = false,
)

/**
 * Validation errors for the composer form fields.
 *
 * @property titleError Error message for the title field.
 * @property textError Error message for the text/content field.
 */
data class ValidationErrors(
    val titleError: String? = null,
    val textError: String? = null,
) {
    /**
     * Returns true if there are no validation errors.
     */
    val isValid: Boolean
        get() = titleError == null && textError == null
}

/**
 * Result of sending a notification or related action.
 */
sealed class SendResult {
    /**
     * Notification was sent successfully.
     *
     * @property notificationId The ID assigned to the notification.
     */
    data class Success(val notificationId: Int) : SendResult()

    /**
     * Failed to send notification.
     *
     * @property message Error message describing the failure.
     */
    data class Error(val message: String) : SendResult()

    /**
     * Template was saved successfully.
     *
     * @property templateName The name of the saved template.
     */
    data class TemplateSaved(val templateName: String) : SendResult()
}

/**
 * Collapsible sections in the composer UI.
 */
enum class ComposerSection {
    /** Rich content options (big text, big picture, inbox, etc.) */
    RICH_CONTENT,

    /** Action buttons and inline reply */
    ACTIONS,

    /** Messaging style / conversation settings */
    CONVERSATION,

    /** Advanced options (grouping, timeout, sound, etc.) */
    ADVANCED,
}
