package com.notificationlab.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Room database for Notification Lab.
 * Stores notification history and user-created templates.
 */
@Database(
    entities = [
        HistoryEntity::class,
        TemplateEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun historyDao(): HistoryDao

    abstract fun templateDao(): TemplateDao

    companion object {
        const val DATABASE_NAME = "notification_lab_db"
    }
}
