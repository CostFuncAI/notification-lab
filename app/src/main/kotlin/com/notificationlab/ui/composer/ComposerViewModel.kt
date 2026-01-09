package com.notificationlab.ui.composer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.notificationlab.data.InstalledAppsProvider
import com.notificationlab.data.model.InstalledApp
import com.notificationlab.data.model.ConversationMessage
import com.notificationlab.data.model.NotificationAction
import com.notificationlab.data.model.NotificationCategory
import com.notificationlab.data.model.NotificationConfig
import com.notificationlab.data.model.NotificationPriority
import com.notificationlab.data.model.NotificationStyle
import com.notificationlab.data.model.NotificationVisibility
import com.notificationlab.data.repository.HistoryRepository
import com.notificationlab.data.repository.TemplateRepository
import com.notificationlab.notification.NotificationSender
import com.notificationlab.notification.PermissionHandler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the Composer screen.
 *
 * Manages notification configuration state, app selection, validation,
 * and sending notifications.
 */
@HiltViewModel
class ComposerViewModel @Inject constructor(
    private val notificationSender: NotificationSender,
    private val historyRepository: HistoryRepository,
    private val templateRepository: TemplateRepository,
    private val installedAppsProvider: InstalledAppsProvider,
    private val permissionHandler: PermissionHandler,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ComposerUiState())
    val uiState: StateFlow<ComposerUiState> = _uiState.asStateFlow()

    init {
        loadInstalledApps()
        checkPermission()
    }

    // region Permission

    /**
     * Checks and updates the notification permission state.
     */
    fun checkPermission() {
        val hasPermission = permissionHandler.hasNotificationPermission()
        _uiState.update { state ->
            state.copy(
                hasNotificationPermission = hasPermission,
                // Reset permanently denied when permission is granted
                isPermanentlyDenied = if (hasPermission) false else state.isPermanentlyDenied,
            )
        }
    }

    /**
     * Called when permission request result is received.
     *
     * @param isGranted Whether the permission was granted.
     * @param shouldShowRationale Whether rationale should be shown (false means permanently denied).
     */
    fun onPermissionResult(isGranted: Boolean, shouldShowRationale: Boolean) {
        _uiState.update { state ->
            state.copy(
                hasNotificationPermission = isGranted,
                // If denied and no rationale should be shown, it's permanently denied
                isPermanentlyDenied = !isGranted && !shouldShowRationale,
            )
        }
    }

    // endregion

    // region App Selection

    /**
     * Loads all installed apps and preset apps from the device.
     */
    fun loadInstalledApps() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoading = true) }

            val allApps = installedAppsProvider.getInstalledApps()
            val presets = installedAppsProvider.getPresetApps()

            _uiState.update { state ->
                state.copy(
                    installedApps = allApps,
                    filteredApps = allApps,
                    presetApps = presets,
                    isLoading = false,
                )
            }
        }
    }

    /**
     * Selects an app as the notification source.
     *
     * @param app The app to select.
     */
    fun selectApp(app: InstalledApp) {
        _uiState.update { state ->
            state.copy(
                selectedApp = app,
                config = state.config.copy(
                    sourcePackage = app.packageName,
                    sourceAppName = app.appName,
                ),
                appSearchQuery = "",
                filteredApps = state.installedApps,
            )
        }
    }

    /**
     * Clears the selected app, returning to "Self" mode.
     */
    fun clearSelectedApp() {
        _uiState.update { state ->
            state.copy(
                selectedApp = null,
                config = state.config.copy(
                    sourcePackage = "",
                    sourceAppName = "Self",
                ),
                appSearchQuery = "",
                filteredApps = state.installedApps,
            )
        }
    }

    /**
     * Filters the app list based on a search query.
     *
     * @param query The search query.
     */
    fun searchApps(query: String) {
        _uiState.update { state ->
            val filtered = if (query.isBlank()) {
                state.installedApps
            } else {
                val lowerQuery = query.lowercase()
                state.installedApps.filter { app ->
                    app.appName.lowercase().contains(lowerQuery) ||
                        app.packageName.lowercase().contains(lowerQuery)
                }
            }
            state.copy(
                appSearchQuery = query,
                filteredApps = filtered,
            )
        }
    }

    // endregion

    // region Basic Properties

    /**
     * Updates the notification title.
     *
     * @param title The new title.
     */
    fun updateTitle(title: String) {
        _uiState.update { state ->
            state.copy(
                config = state.config.copy(title = title),
                validationErrors = state.validationErrors.copy(
                    titleError = validateTitle(title),
                ),
            )
        }
    }

    /**
     * Updates the notification text content.
     *
     * @param text The new text content.
     */
    fun updateText(text: String) {
        _uiState.update { state ->
            state.copy(
                config = state.config.copy(text = text),
                validationErrors = state.validationErrors.copy(
                    textError = validateText(text),
                ),
            )
        }
    }

    /**
     * Updates the notification priority.
     *
     * @param priority The new priority level.
     */
    fun updatePriority(priority: NotificationPriority) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(priority = priority))
        }
    }

    /**
     * Updates the notification category.
     *
     * @param category The new category.
     */
    fun updateCategory(category: NotificationCategory) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(category = category))
        }
    }

    /**
     * Updates the notification channel ID.
     *
     * @param channelId The new channel ID.
     */
    fun updateChannelId(channelId: String) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(channelId = channelId))
        }
    }

    /**
     * Updates the notification visibility level.
     *
     * @param visibility The new visibility.
     */
    fun updateVisibility(visibility: NotificationVisibility) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(visibility = visibility))
        }
    }

    /**
     * Updates the auto-cancel setting.
     *
     * @param autoCancel True if notification should be dismissed when tapped.
     */
    fun updateAutoCancel(autoCancel: Boolean) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(autoCancel = autoCancel))
        }
    }

    /**
     * Updates the ongoing setting.
     *
     * @param ongoing True if notification should be persistent.
     */
    fun updateOngoing(ongoing: Boolean) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(ongoing = ongoing))
        }
    }

    /**
     * Updates the badge count.
     *
     * @param count The badge number (0-999).
     */
    fun updateBadgeCount(count: Int) {
        val validatedCount = count.coerceIn(0, 999)
        _uiState.update { state ->
            state.copy(config = state.config.copy(badgeCount = validatedCount))
        }
    }

    // endregion

    // region Rich Content

    /**
     * Updates the notification style.
     *
     * @param style The new notification style.
     */
    fun updateStyle(style: NotificationStyle) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(style = style))
        }
    }

    /**
     * Updates the big text content for BigTextStyle.
     *
     * @param text The expanded text content.
     */
    fun updateBigText(text: String) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(bigText = text.ifBlank { null }))
        }
    }

    /**
     * Updates the big picture URL for BigPictureStyle.
     *
     * @param url The image URL.
     */
    fun updateBigPictureUrl(url: String) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(bigPictureUrl = url.ifBlank { null }))
        }
    }

    /**
     * Updates the inbox lines for InboxStyle.
     *
     * @param lines The list of inbox lines.
     */
    fun updateInboxLines(lines: List<String>) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(inboxLines = lines))
        }
    }

    /**
     * Updates the large icon URL.
     *
     * @param url The image URL.
     */
    fun updateLargeIconUrl(url: String) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(largeIconUrl = url.ifBlank { null }))
        }
    }

    /**
     * Updates the accent color.
     *
     * @param color The ARGB color value, or null to use default.
     */
    fun updateAccentColor(color: Int?) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(accentColor = color))
        }
    }

    /**
     * Updates the progress bar configuration.
     *
     * @param max Maximum progress value (0 to disable).
     * @param current Current progress value.
     * @param indeterminate Whether to show indeterminate progress.
     */
    fun updateProgress(max: Int, current: Int, indeterminate: Boolean) {
        _uiState.update { state ->
            state.copy(
                config = state.config.copy(
                    progressMax = max,
                    progressCurrent = current.coerceIn(0, max),
                    progressIndeterminate = indeterminate,
                ),
            )
        }
    }

    // endregion

    // region Actions & Reply

    /**
     * Updates the notification action buttons.
     *
     * @param actions The list of actions (max 3).
     */
    fun updateActions(actions: List<NotificationAction>) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(actions = actions.take(3)))
        }
    }

    /**
     * Updates whether inline reply is enabled.
     *
     * @param enabled True to enable inline reply.
     */
    fun updateReplyEnabled(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(replyEnabled = enabled))
        }
    }

    /**
     * Updates the inline reply label.
     *
     * @param label The reply hint text.
     */
    fun updateReplyLabel(label: String) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(replyLabel = label))
        }
    }

    // endregion

    // region Conversation / Messaging Style

    /**
     * Enables or disables MessagingStyle.
     *
     * @param enabled True to enable MessagingStyle.
     */
    fun updateMessagingStyleEnabled(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(messagingStyleEnabled = enabled))
        }
    }

    /**
     * Updates the conversation title.
     *
     * @param title The conversation/group name.
     */
    fun updateConversationTitle(title: String) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(conversationTitle = title))
        }
    }

    /**
     * Updates whether this is a group conversation.
     *
     * @param isGroup True for group conversations.
     */
    fun updateGroupConversation(isGroup: Boolean) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(isGroupConversation = isGroup))
        }
    }

    /**
     * Updates the conversation messages.
     *
     * @param messages The list of messages (max 10).
     */
    fun updateMessages(messages: List<ConversationMessage>) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(messages = messages.take(10)))
        }
    }

    /**
     * Updates whether to show the typing indicator.
     *
     * @param show True to show typing indicator.
     */
    fun updateTypingIndicator(show: Boolean) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(showTypingIndicator = show))
        }
    }

    // endregion

    // region Advanced Options

    /**
     * Updates the notification group key.
     *
     * @param key The group key for bundling.
     */
    fun updateGroupKey(key: String) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(groupKey = key))
        }
    }

    /**
     * Updates whether this notification is a group summary.
     *
     * @param isGroupSummary True if this is the summary notification.
     */
    fun updateIsGroupSummary(isGroupSummary: Boolean) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(isGroupSummary = isGroupSummary))
        }
    }

    /**
     * Updates the sort key for ordering within a group.
     *
     * @param key The sort key string.
     */
    fun updateSortKey(key: String) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(sortKey = key))
        }
    }

    /**
     * Updates the notification timestamp.
     *
     * @param timestamp The timestamp in milliseconds.
     */
    fun updateTimestamp(timestamp: Long) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(timestamp = timestamp))
        }
    }

    /**
     * Updates the notification timeout duration.
     *
     * @param timeoutMs Timeout in milliseconds (0 for no timeout).
     */
    fun updateTimeout(timeoutMs: Long) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(timeoutMs = timeoutMs.coerceAtLeast(0)))
        }
    }

    /**
     * Updates whether the notification should only alert once.
     *
     * @param onlyAlertOnce True to suppress repeat alerts.
     */
    fun updateOnlyAlertOnce(onlyAlertOnce: Boolean) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(onlyAlertOnce = onlyAlertOnce))
        }
    }

    /**
     * Updates whether the notification should be local only (not bridged to wearables).
     *
     * @param localOnly True to prevent bridging.
     */
    fun updateLocalOnly(localOnly: Boolean) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(localOnly = localOnly))
        }
    }

    /**
     * Updates the notification sound URI.
     *
     * @param uri The sound URI, or null for silent.
     */
    fun updateSoundUri(uri: String?) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(soundUri = uri))
        }
    }

    /**
     * Updates the vibration pattern.
     *
     * @param pattern List of durations in milliseconds, or null for default.
     */
    fun updateVibrationPattern(pattern: List<Long>?) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(vibrationPattern = pattern))
        }
    }

    /**
     * Updates the LED notification color.
     *
     * @param color The ARGB color value, or null for default.
     */
    fun updateLedColor(color: Int?) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(ledColor = color))
        }
    }

    // endregion

    // region Section Expansion

    /**
     * Toggles the expansion state of a collapsible section.
     *
     * @param section The section to toggle.
     */
    fun toggleSection(section: ComposerSection) {
        _uiState.update { state ->
            val newExpanded = if (section in state.expandedSections) {
                state.expandedSections - section
            } else {
                state.expandedSections + section
            }
            state.copy(expandedSections = newExpanded)
        }
    }

    // endregion

    // region Actions

    /**
     * Sends the notification with the current configuration.
     */
    fun sendNotification() {
        val state = _uiState.value

        // Validate before sending
        val titleError = validateTitle(state.config.title)
        val textError = validateText(state.config.text)

        if (titleError != null || textError != null) {
            _uiState.update {
                it.copy(
                    validationErrors = ValidationErrors(
                        titleError = titleError,
                        textError = textError,
                    ),
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val result = notificationSender.send(state.config)

            result.fold(
                onSuccess = { notificationId ->
                    // Save to history
                    historyRepository.addEntry(
                        config = state.config,
                        wasSuccessful = true,
                    )

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            sendResult = SendResult.Success(notificationId),
                        )
                    }
                },
                onFailure = { error ->
                    val errorMessage = error.message ?: "Unknown error"

                    // Save failed attempt to history
                    historyRepository.addEntry(
                        config = state.config,
                        wasSuccessful = false,
                        errorMessage = errorMessage,
                    )

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            sendResult = SendResult.Error(errorMessage),
                        )
                    }
                },
            )
        }
    }

    /**
     * Resets the composer to its default state.
     */
    fun reset() {
        _uiState.update { state ->
            state.copy(
                config = NotificationConfig(),
                selectedApp = null,
                validationErrors = ValidationErrors(),
                expandedSections = emptySet(),
                sendResult = null,
            )
        }
    }

    /**
     * Loads a notification configuration into the composer.
     * Used when editing from history or loading a template.
     *
     * @param config The configuration to load.
     */
    fun loadConfig(config: NotificationConfig) {
        viewModelScope.launch(Dispatchers.IO) {
            // Try to find the selected app
            val selectedApp = if (config.sourcePackage.isNotEmpty()) {
                installedAppsProvider.getAppInfo(config.sourcePackage)
            } else {
                null
            }

            _uiState.update { state ->
                state.copy(
                    config = config,
                    selectedApp = selectedApp,
                    validationErrors = ValidationErrors(),
                )
            }
        }
    }

    /**
     * Dismisses the send result snackbar.
     */
    fun dismissSendResult() {
        _uiState.update { it.copy(sendResult = null) }
    }

    /**
     * Sends the notification after a specified delay.
     *
     * @param delaySeconds The delay in seconds before sending.
     */
    fun sendDelayed(delaySeconds: Int) {
        val state = _uiState.value

        // Validate before sending
        val titleError = validateTitle(state.config.title)
        val textError = validateText(state.config.text)

        if (titleError != null || textError != null) {
            _uiState.update {
                it.copy(
                    validationErrors = ValidationErrors(
                        titleError = titleError,
                        textError = textError,
                    ),
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // Wait for the specified delay
            delay(delaySeconds * 1000L)

            val result = notificationSender.send(state.config)

            result.fold(
                onSuccess = { notificationId ->
                    historyRepository.addEntry(
                        config = state.config,
                        wasSuccessful = true,
                    )
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            sendResult = SendResult.Success(notificationId),
                        )
                    }
                },
                onFailure = { error ->
                    val errorMessage = error.message ?: "Unknown error"
                    historyRepository.addEntry(
                        config = state.config,
                        wasSuccessful = false,
                        errorMessage = errorMessage,
                    )
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            sendResult = SendResult.Error(errorMessage),
                        )
                    }
                },
            )
        }
    }

    /**
     * Sends multiple notifications at specified intervals.
     *
     * @param count The number of notifications to send.
     * @param intervalSeconds The interval between notifications in seconds.
     */
    fun sendMultiple(count: Int, intervalSeconds: Int) {
        val state = _uiState.value

        // Validate before sending
        val titleError = validateTitle(state.config.title)
        val textError = validateText(state.config.text)

        if (titleError != null || textError != null) {
            _uiState.update {
                it.copy(
                    validationErrors = ValidationErrors(
                        titleError = titleError,
                        textError = textError,
                    ),
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            var successCount = 0
            var lastError: String? = null

            repeat(count) { index ->
                if (index > 0) {
                    delay(intervalSeconds * 1000L)
                }

                val result = notificationSender.send(state.config)
                result.fold(
                    onSuccess = {
                        successCount++
                    },
                    onFailure = { error ->
                        lastError = error.message
                    },
                )
            }

            // Record in history
            historyRepository.addEntry(
                config = state.config.copy(
                    title = "${state.config.title} (x$count)",
                ),
                wasSuccessful = successCount == count,
                errorMessage = if (successCount < count) {
                    "Sent $successCount/$count: ${lastError ?: "Unknown error"}"
                } else {
                    null
                },
            )

            _uiState.update {
                it.copy(
                    isLoading = false,
                    sendResult = if (successCount == count) {
                        SendResult.Success(successCount)
                    } else {
                        SendResult.Error("Sent $successCount of $count notifications")
                    },
                )
            }
        }
    }

    /**
     * Saves the current notification configuration as a template.
     *
     * @param name The template name.
     * @param description The template description.
     */
    fun saveAsTemplate(name: String, description: String) {
        val state = _uiState.value

        viewModelScope.launch {
            try {
                templateRepository.saveTemplate(
                    name = name,
                    description = description,
                    config = state.config,
                )
                _uiState.update {
                    it.copy(sendResult = SendResult.TemplateSaved(name))
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(sendResult = SendResult.Error("Failed to save template: ${e.message}"))
                }
            }
        }
    }

    // endregion

    // region Validation

    private fun validateTitle(title: String): String? {
        return when {
            title.isBlank() -> "Title is required"
            title.length > 100 -> "Title must be 100 characters or less"
            else -> null
        }
    }

    private fun validateText(text: String): String? {
        return when {
            text.isBlank() -> "Content is required"
            text.length > 5000 -> "Content must be 5000 characters or less"
            else -> null
        }
    }

    // endregion
}
