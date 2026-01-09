package com.notificationlab.data.model

import kotlinx.serialization.Serializable

/**
 * Complete configuration for a test notification.
 * This model contains all possible notification parameters that can be configured
 * through the Notification Lab app.
 */
@Serializable
data class NotificationConfig(
    val id: Long = 0,
    val sourcePackage: String = "",
    val sourceAppName: String = "Self",
    val title: String = "",
    val text: String = "",
    val priority: NotificationPriority = NotificationPriority.DEFAULT,
    val category: NotificationCategory = NotificationCategory.MESSAGE,
    val channelId: String = "",
    val visibility: NotificationVisibility = NotificationVisibility.PUBLIC,
    val autoCancel: Boolean = true,
    val ongoing: Boolean = false,
    val badgeCount: Int = 0,

    // Rich content
    val style: NotificationStyle = NotificationStyle.DEFAULT,
    val bigText: String? = null,
    val bigPictureUrl: String? = null,
    val inboxLines: List<String> = emptyList(),
    val largeIconUrl: String? = null,
    val accentColor: Int? = null,
    val progressMax: Int = 0,
    val progressCurrent: Int = 0,
    val progressIndeterminate: Boolean = false,

    // Actions
    val actions: List<NotificationAction> = emptyList(),
    val replyEnabled: Boolean = false,
    val replyLabel: String = "Reply",

    // Conversation (Messaging Style)
    val messagingStyleEnabled: Boolean = false,
    val conversationTitle: String = "",
    val isGroupConversation: Boolean = false,
    val messages: List<ConversationMessage> = emptyList(),
    val showTypingIndicator: Boolean = false,

    // Advanced
    val groupKey: String = "",
    val isGroupSummary: Boolean = false,
    val sortKey: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val timeoutMs: Long = 0,
    val onlyAlertOnce: Boolean = false,
    val localOnly: Boolean = false,
    val soundUri: String? = null,
    val vibrationPattern: List<Long>? = null,
    val ledColor: Int? = null,
)
