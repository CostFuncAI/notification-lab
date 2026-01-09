package com.notificationlab.data.database

import androidx.room.TypeConverter
import com.notificationlab.data.model.ConversationMessage
import com.notificationlab.data.model.NotificationAction
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Room type converters for complex types that need to be stored as JSON strings.
 */
class Converters {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    // List<String> converters
    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return value?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        return value?.let { json.decodeFromString<List<String>>(it) }
    }

    // List<NotificationAction> converters
    @TypeConverter
    fun fromActionList(value: List<NotificationAction>?): String? {
        return value?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toActionList(value: String?): List<NotificationAction>? {
        return value?.let { json.decodeFromString<List<NotificationAction>>(it) }
    }

    // List<ConversationMessage> converters
    @TypeConverter
    fun fromMessageList(value: List<ConversationMessage>?): String? {
        return value?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toMessageList(value: String?): List<ConversationMessage>? {
        return value?.let { json.decodeFromString<List<ConversationMessage>>(it) }
    }

    // List<Long> converters (for vibration pattern)
    @TypeConverter
    fun fromLongList(value: List<Long>?): String? {
        return value?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toLongList(value: String?): List<Long>? {
        return value?.let { json.decodeFromString<List<Long>>(it) }
    }
}
