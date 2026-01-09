package com.notificationlab.data.model

import kotlinx.serialization.Serializable

/**
 * Represents an action button that can be added to a notification.
 */
@Serializable
data class NotificationAction(
    val icon: ActionIcon = ActionIcon.REPLY,
    val label: String = "",
    val actionType: ActionType = ActionType.OPEN_APP,
)

/**
 * Icons available for notification action buttons.
 */
@Serializable
enum class ActionIcon(val displayName: String) {
    REPLY("Reply"),
    CHECK("Check"),
    DELETE("Delete"),
    SHARE("Share"),
    STAR("Star"),
    FORWARD("Forward"),
    ARCHIVE("Archive"),
    DOWNLOAD("Download"),
    COPY("Copy"),
}

/**
 * Types of actions that can be performed when a notification action is tapped.
 */
@Serializable
enum class ActionType(val displayName: String) {
    OPEN_APP("Open App"),
    DISMISS("Dismiss"),
    CUSTOM("Custom"),
}
