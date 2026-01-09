package com.notificationlab.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.notificationlab.data.model.HistoryEntry
import com.notificationlab.data.repository.HistoryRepository
import com.notificationlab.notification.NotificationSender
import com.notificationlab.util.RelativeTimeFormatter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the History screen.
 * Manages notification send history display, search, and management.
 */
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val notificationSender: NotificationSender,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        loadHistory()
        cleanOldEntries()
    }

    /**
     * Filters history entries by search query.
     *
     * @param query The search query to filter by title or text.
     */
    fun searchHistory(query: String) {
        _uiState.update { it.copy(searchQuery = query) }

        viewModelScope.launch {
            if (query.isBlank()) {
                // Reset to all entries
                historyRepository.getAllHistory().collectLatest { entries ->
                    updateEntriesState(entries)
                }
            } else {
                // Filter entries
                historyRepository.searchHistory(query).collectLatest { entries ->
                    updateEntriesState(entries)
                }
            }
        }
    }

    /**
     * Deletes a single history entry.
     *
     * @param id The ID of the entry to delete.
     */
    fun deleteEntry(id: Long) {
        viewModelScope.launch {
            historyRepository.deleteEntry(id)
        }
    }

    /**
     * Shows the clear all confirmation dialog.
     */
    fun showClearConfirmation() {
        _uiState.update { it.copy(showClearConfirmation = true) }
    }

    /**
     * Dismisses the clear all confirmation dialog.
     */
    fun dismissClearConfirmation() {
        _uiState.update { it.copy(showClearConfirmation = false) }
    }

    /**
     * Clears all history entries.
     */
    fun clearAll() {
        viewModelScope.launch {
            historyRepository.clearAll()
            dismissClearConfirmation()
        }
    }

    /**
     * Resends a notification from history.
     *
     * @param entry The history entry to resend.
     */
    fun resend(entry: HistoryEntry) {
        viewModelScope.launch {
            val result = notificationSender.send(entry.config)
            result.fold(
                onSuccess = { notificationId ->
                    // Log this resend to history as well
                    historyRepository.addEntry(
                        config = entry.config,
                        wasSuccessful = true,
                    )
                    _uiState.update { state ->
                        state.copy(
                            resendResult = SendResult.Success(
                                notificationId = notificationId,
                                title = entry.config.title,
                            ),
                            selectedEntry = null,
                        )
                    }
                },
                onFailure = { error ->
                    // Log failed resend to history
                    historyRepository.addEntry(
                        config = entry.config,
                        wasSuccessful = false,
                        errorMessage = error.message,
                    )
                    _uiState.update { state ->
                        state.copy(
                            resendResult = SendResult.Error(
                                message = error.message ?: "Unknown error",
                                title = entry.config.title,
                            ),
                            selectedEntry = null,
                        )
                    }
                },
            )
        }
    }

    /**
     * Shows the detail sheet for an entry.
     *
     * @param entry The entry to show details for.
     */
    fun showDetails(entry: HistoryEntry) {
        _uiState.update { it.copy(selectedEntry = entry) }
    }

    /**
     * Hides the detail sheet.
     */
    fun hideDetails() {
        _uiState.update { it.copy(selectedEntry = null) }
    }

    /**
     * Dismisses the resend result snackbar.
     */
    fun dismissResendResult() {
        _uiState.update { it.copy(resendResult = null) }
    }

    private fun loadHistory() {
        viewModelScope.launch {
            historyRepository.getAllHistory().collectLatest { entries ->
                updateEntriesState(entries)
            }
        }
    }

    private fun updateEntriesState(entries: List<HistoryEntry>) {
        val grouped = entries.groupBy { entry ->
            RelativeTimeFormatter.getGroupLabel(entry.sentAt)
        }
        _uiState.update { state ->
            state.copy(
                entries = entries,
                groupedEntries = grouped,
                isLoading = false,
            )
        }
    }

    /**
     * Cleans up entries older than 30 days on initialization.
     */
    private fun cleanOldEntries() {
        viewModelScope.launch {
            historyRepository.cleanOldEntries(olderThanDays = 30)
        }
    }
}
