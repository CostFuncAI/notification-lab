package com.notificationlab.ui.templates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.notificationlab.data.BuiltInTemplate
import com.notificationlab.data.BuiltInTemplatesProvider
import com.notificationlab.data.TemplateCategory
import com.notificationlab.data.model.NotificationConfig
import com.notificationlab.data.model.Template
import com.notificationlab.data.repository.HistoryRepository
import com.notificationlab.data.repository.TemplateRepository
import com.notificationlab.notification.NotificationSender
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the Templates screen.
 *
 * Manages loading and displaying both built-in and user-created templates.
 */
@HiltViewModel
class TemplatesViewModel @Inject constructor(
    private val templateRepository: TemplateRepository,
    private val notificationSender: NotificationSender,
    private val historyRepository: HistoryRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TemplatesUiState())
    val uiState: StateFlow<TemplatesUiState> = _uiState.asStateFlow()

    init {
        loadTemplates()
    }

    /**
     * Loads all templates (both built-in and user-created).
     */
    fun loadTemplates() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // Load built-in templates
            val builtInByCategory = BuiltInTemplatesProvider.getTemplatesGroupedByCategory()

            // Observe user templates
            templateRepository.getAllTemplates().collect { userTemplates ->
                _uiState.update { state ->
                    state.copy(
                        builtInByCategory = builtInByCategory,
                        userTemplates = userTemplates,
                        isLoading = false,
                    )
                }
            }
        }
    }

    /**
     * Toggles expansion state of a category.
     */
    fun toggleCategory(category: TemplateCategory) {
        _uiState.update { state ->
            val newExpanded = if (category in state.expandedCategories) {
                state.expandedCategories - category
            } else {
                state.expandedCategories + category
            }
            state.copy(expandedCategories = newExpanded)
        }
    }

    /**
     * Updates the search query and filters templates.
     */
    fun searchTemplates(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    /**
     * Sends a built-in template notification.
     */
    fun sendTemplate(template: BuiltInTemplate) {
        sendConfig(template.config, template.name)
    }

    /**
     * Sends a user template notification.
     */
    fun sendUserTemplate(template: Template) {
        sendConfig(template.config, template.name)
    }

    private fun sendConfig(config: NotificationConfig, templateName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val result = notificationSender.send(config)

            result.fold(
                onSuccess = { notificationId ->
                    // Record in history
                    historyRepository.addEntry(
                        config = config,
                        wasSuccessful = true,
                    )

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            sendResult = TemplateSendResult.Success(templateName, notificationId),
                        )
                    }
                },
                onFailure = { error ->
                    val errorMessage = error.message ?: "Unknown error"

                    historyRepository.addEntry(
                        config = config,
                        wasSuccessful = false,
                        errorMessage = errorMessage,
                    )

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            sendResult = TemplateSendResult.Error(errorMessage),
                        )
                    }
                },
            )
        }
    }

    /**
     * Duplicates a built-in template as a user template.
     */
    fun duplicateAsUserTemplate(template: BuiltInTemplate, newName: String) {
        viewModelScope.launch {
            try {
                templateRepository.saveTemplate(
                    name = newName,
                    description = template.description,
                    config = template.config,
                )

                _uiState.update {
                    it.copy(
                        sendResult = TemplateSendResult.Duplicated(template.name, newName),
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sendResult = TemplateSendResult.Error("Failed to duplicate: ${e.message}"),
                    )
                }
            }
        }
    }

    /**
     * Duplicates a user template.
     */
    fun duplicateUserTemplate(template: Template, newName: String) {
        viewModelScope.launch {
            try {
                templateRepository.saveTemplate(
                    name = newName,
                    description = template.description,
                    config = template.config,
                )

                _uiState.update {
                    it.copy(
                        sendResult = TemplateSendResult.Duplicated(template.name, newName),
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sendResult = TemplateSendResult.Error("Failed to duplicate: ${e.message}"),
                    )
                }
            }
        }
    }

    /**
     * Deletes a user template.
     */
    fun deleteUserTemplate(id: Long, name: String) {
        viewModelScope.launch {
            try {
                templateRepository.deleteTemplate(id)
                _uiState.update {
                    it.copy(
                        sendResult = TemplateSendResult.Deleted(name),
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sendResult = TemplateSendResult.Error("Failed to delete: ${e.message}"),
                    )
                }
            }
        }
    }

    /**
     * Shows context menu for a built-in template.
     */
    fun showContextMenu(template: BuiltInTemplate) {
        _uiState.update { it.copy(contextMenuTarget = ContextMenuTarget.BuiltIn(template)) }
    }

    /**
     * Shows context menu for a user template.
     */
    fun showContextMenu(template: Template) {
        _uiState.update { it.copy(contextMenuTarget = ContextMenuTarget.User(template)) }
    }

    /**
     * Dismisses the context menu.
     */
    fun dismissContextMenu() {
        _uiState.update { it.copy(contextMenuTarget = null) }
    }

    /**
     * Dismisses the send result snackbar.
     */
    fun dismissSendResult() {
        _uiState.update { it.copy(sendResult = null) }
    }
}
