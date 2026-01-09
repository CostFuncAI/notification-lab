package com.notificationlab.data.model

/**
 * Domain model for a notification history entry.
 * Used by the UI layer to display send history.
 */
data class HistoryEntry(
    val id: Long,
    val config: NotificationConfig,
    val sentAt: Long,
    val wasSuccessful: Boolean,
    val errorMessage: String?,
)
