package com.notificationlab.ui.history

import com.notificationlab.data.model.HistoryEntry

/**
 * UI state for the History screen.
 */
data class HistoryUiState(
    val entries: List<HistoryEntry> = emptyList(),
    val groupedEntries: Map<String, List<HistoryEntry>> = emptyMap(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val selectedEntry: HistoryEntry? = null,
    val showClearConfirmation: Boolean = false,
    val resendResult: SendResult? = null,
)

/**
 * Result of attempting to resend a notification.
 */
sealed interface SendResult {
    data class Success(val notificationId: Int, val title: String) : SendResult
    data class Error(val message: String, val title: String) : SendResult
}
