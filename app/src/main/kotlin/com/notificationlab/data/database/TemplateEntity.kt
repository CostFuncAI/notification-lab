package com.notificationlab.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for storing user-created notification templates.
 * The NotificationConfig is stored as a JSON string for flexibility.
 */
@Entity(tableName = "user_templates")
data class TemplateEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String,
    val configJson: String,
    val createdAt: Long,
    val updatedAt: Long,
)
