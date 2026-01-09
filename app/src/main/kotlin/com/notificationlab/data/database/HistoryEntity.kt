package com.notificationlab.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for storing notification send history.
 * The NotificationConfig is stored as a JSON string for flexibility.
 */
@Entity(tableName = "notification_history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val configJson: String,
    val sentAt: Long,
    val wasSuccessful: Boolean,
    val errorMessage: String? = null,
)
