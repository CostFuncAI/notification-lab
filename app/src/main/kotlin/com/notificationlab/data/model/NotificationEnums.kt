package com.notificationlab.data.model

import kotlinx.serialization.Serializable

/**
 * Notification priority levels matching Android's NotificationCompat.PRIORITY_* constants.
 */
@Serializable
enum class NotificationPriority(val value: Int, val displayName: String) {
    MIN(-2, "Minimum"),
    LOW(-1, "Low"),
    DEFAULT(0, "Default"),
    HIGH(1, "High"),
    MAX(2, "Maximum"),
}

/**
 * Notification categories matching Android's Notification.CATEGORY_* constants.
 * These help the system determine how to handle notifications.
 */
@Serializable
enum class NotificationCategory(val value: String, val displayName: String) {
    MESSAGE("msg", "Message"),
    EMAIL("email", "Email"),
    CALL("call", "Call"),
    ALARM("alarm", "Alarm"),
    EVENT("event", "Event"),
    PROMO("promo", "Promotion"),
    SOCIAL("social", "Social"),
    PROGRESS("progress", "Progress"),
    STATUS("status", "Status"),
    SYSTEM("sys", "System"),
    TRANSPORT("transport", "Media Transport"),
    RECOMMENDATION("recommendation", "Recommendation"),
    REMINDER("reminder", "Reminder"),
    ERROR("err", "Error"),
    NAVIGATION("navigation", "Navigation"),
    SERVICE("service", "Service"),
    WORKOUT("workout", "Workout"),
}

/**
 * Notification visibility levels matching Android's Notification.VISIBILITY_* constants.
 */
@Serializable
enum class NotificationVisibility(val value: Int, val displayName: String) {
    PUBLIC(1, "Public"),
    PRIVATE(0, "Private"),
    SECRET(-1, "Secret"),
}

/**
 * Notification styles supported by NotificationCompat.
 */
@Serializable
enum class NotificationStyle(val displayName: String) {
    DEFAULT("Default"),
    BIG_TEXT("Big Text"),
    BIG_PICTURE("Big Picture"),
    INBOX("Inbox"),
    MEDIA("Media"),
    MESSAGING("Messaging"),
}
