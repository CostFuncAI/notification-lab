package com.notificationlab.data.model

import kotlinx.serialization.Serializable

/**
 * Represents a single message in a messaging-style notification conversation.
 */
@Serializable
data class ConversationMessage(
    val sender: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isUser: Boolean = false,
    val avatarUrl: String? = null,
)
