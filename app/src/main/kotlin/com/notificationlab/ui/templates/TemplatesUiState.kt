package com.notificationlab.ui.templates

import com.notificationlab.data.BuiltInTemplate
import com.notificationlab.data.TemplateCategory
import com.notificationlab.data.model.Template

/**
 * UI state for the Templates screen.
 *
 * @property userTemplates List of user-created templates.
 * @property builtInByCategory Built-in templates organized by category.
 * @property expandedCategories Set of currently expanded category sections.
 * @property searchQuery Current search query.
 * @property isLoading Whether the screen is loading.
 * @property sendResult Result of the last send operation.
 * @property contextMenuTarget Template currently showing context menu, or null.
 */
data class TemplatesUiState(
    val userTemplates: List<Template> = emptyList(),
    val builtInByCategory: Map<TemplateCategory, List<BuiltInTemplate>> = emptyMap(),
    val expandedCategories: Set<TemplateCategory> = setOf(TemplateCategory.MESSAGING),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val sendResult: TemplateSendResult? = null,
    val contextMenuTarget: ContextMenuTarget? = null,
)

/**
 * Result of sending or duplicating a template.
 */
sealed class TemplateSendResult {
    /**
     * Template was sent successfully.
     *
     * @property templateName Name of the sent template.
     * @property notificationId ID of the notification.
     */
    data class Success(val templateName: String, val notificationId: Int) : TemplateSendResult()

    /**
     * Failed to send template.
     *
     * @property message Error message.
     */
    data class Error(val message: String) : TemplateSendResult()

    /**
     * Template was duplicated successfully.
     *
     * @property originalName Original template name.
     * @property newName New template name.
     */
    data class Duplicated(val originalName: String, val newName: String) : TemplateSendResult()

    /**
     * Template was deleted successfully.
     *
     * @property templateName Name of the deleted template.
     */
    data class Deleted(val templateName: String) : TemplateSendResult()
}

/**
 * Target for context menu operations.
 */
sealed class ContextMenuTarget {
    /**
     * Built-in template context menu.
     */
    data class BuiltIn(val template: BuiltInTemplate) : ContextMenuTarget()

    /**
     * User template context menu.
     */
    data class User(val template: Template) : ContextMenuTarget()
}
