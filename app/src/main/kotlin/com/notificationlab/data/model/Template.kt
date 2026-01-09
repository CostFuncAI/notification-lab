package com.notificationlab.data.model

/**
 * Domain model for a user-created notification template.
 * Used by the UI layer to display and manage templates.
 */
data class Template(
    val id: Long,
    val name: String,
    val description: String,
    val config: NotificationConfig,
    val createdAt: Long,
    val updatedAt: Long,
)
