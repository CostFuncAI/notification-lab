package com.notificationlab.analytics

import android.util.Log
import com.notificationlab.data.model.NotificationStyle
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Simple analytics logger for development and debugging.
 *
 * Logs events to Logcat for tracking user interactions and app behavior.
 * In production, this could be replaced with a real analytics service
 * like Firebase Analytics, Amplitude, or Mixpanel.
 */
@Singleton
class AnalyticsLogger @Inject constructor() {

    private companion object {
        const val TAG = "NotificationLabAnalytics"
    }

    /**
     * Logs when the app is opened.
     *
     * @param launchCount The number of times the app has been launched.
     */
    fun logAppOpened(launchCount: Int = 1) {
        log("app_opened", mapOf("launch_count" to launchCount))
    }

    /**
     * Logs when a notification is sent successfully.
     *
     * @param style The notification style used.
     * @param hasActions Whether the notification has action buttons.
     * @param hasReply Whether inline reply is enabled.
     * @param fromTemplate Whether sent from a template.
     * @param isDelayed Whether it was a delayed send.
     * @param isMultiple Whether it was a multiple send.
     */
    fun logNotificationSent(
        style: NotificationStyle,
        hasActions: Boolean,
        hasReply: Boolean = false,
        fromTemplate: Boolean = false,
        isDelayed: Boolean = false,
        isMultiple: Boolean = false,
    ) {
        log(
            "notification_sent",
            mapOf(
                "style" to style.name,
                "has_actions" to hasActions,
                "has_reply" to hasReply,
                "from_template" to fromTemplate,
                "is_delayed" to isDelayed,
                "is_multiple" to isMultiple,
            ),
        )
    }

    /**
     * Logs when a notification send fails.
     *
     * @param errorType The type of error.
     * @param errorMessage Optional error message.
     */
    fun logNotificationSendFailed(
        errorType: String,
        errorMessage: String? = null,
    ) {
        log(
            "notification_send_failed",
            mapOf(
                "error_type" to errorType,
                "error_message" to (errorMessage ?: "unknown"),
            ),
        )
    }

    /**
     * Logs when a template is used.
     *
     * @param templateId The template ID.
     * @param templateName The template name.
     * @param category The template category.
     * @param isBuiltin Whether it's a built-in template.
     * @param action The action performed (load, send, duplicate, delete).
     */
    fun logTemplateUsed(
        templateId: String,
        templateName: String,
        category: String,
        isBuiltin: Boolean,
        action: String,
    ) {
        log(
            "template_used",
            mapOf(
                "template_id" to templateId,
                "template_name" to templateName,
                "category" to category,
                "is_builtin" to isBuiltin,
                "action" to action,
            ),
        )
    }

    /**
     * Logs when a template is saved.
     *
     * @param name The template name.
     * @param style The notification style.
     * @param hasActions Whether the template has actions.
     */
    fun logTemplateSaved(
        name: String,
        style: String,
        hasActions: Boolean,
    ) {
        log(
            "template_saved",
            mapOf(
                "name" to name,
                "style" to style,
                "has_actions" to hasActions,
            ),
        )
    }

    /**
     * Logs history-related actions.
     *
     * @param action The action performed (view, resend, edit_resend, delete, clear_all).
     * @param entryAgeHours Optional age of the entry in hours.
     */
    fun logHistoryAction(
        action: String,
        entryAgeHours: Int? = null,
    ) {
        val params = mutableMapOf<String, Any>("action" to action)
        entryAgeHours?.let { params["entry_age_hours"] = it }
        log("history_action", params)
    }

    /**
     * Logs when a collapsible section is expanded or collapsed.
     *
     * @param section The section name.
     * @param isExpanded Whether it's now expanded.
     */
    fun logSectionToggled(
        section: String,
        isExpanded: Boolean,
    ) {
        log(
            "section_toggled",
            mapOf(
                "section" to section,
                "is_expanded" to isExpanded,
            ),
        )
    }

    /**
     * Logs tab navigation changes.
     *
     * @param fromTab The tab navigated from.
     * @param toTab The tab navigated to.
     */
    fun logTabChanged(
        fromTab: String,
        toTab: String,
    ) {
        log(
            "tab_changed",
            mapOf(
                "from_tab" to fromTab,
                "to_tab" to toTab,
            ),
        )
    }

    /**
     * Logs permission-related events.
     *
     * @param permissionType The permission type.
     * @param action The action (requested, granted, denied, permanently_denied).
     */
    fun logPermissionEvent(
        permissionType: String,
        action: String,
    ) {
        log(
            "permission_event",
            mapOf(
                "permission_type" to permissionType,
                "action" to action,
            ),
        )
    }

    /**
     * Logs app selection events.
     *
     * @param packageName The selected app package.
     * @param appName The selected app name.
     * @param isPreset Whether it was from presets.
     */
    fun logAppSelected(
        packageName: String,
        appName: String,
        isPreset: Boolean,
    ) {
        log(
            "app_selected",
            mapOf(
                "package_name" to packageName,
                "app_name" to appName,
                "is_preset" to isPreset,
            ),
        )
    }

    /**
     * Logs search events.
     *
     * @param searchType The type of search (apps, templates, history).
     * @param queryLength The length of the search query.
     * @param resultCount The number of results.
     */
    fun logSearch(
        searchType: String,
        queryLength: Int,
        resultCount: Int,
    ) {
        log(
            "search",
            mapOf(
                "search_type" to searchType,
                "query_length" to queryLength,
                "result_count" to resultCount,
            ),
        )
    }

    /**
     * Logs a generic event with parameters.
     *
     * @param eventName The event name.
     * @param params The event parameters.
     */
    private fun log(eventName: String, params: Map<String, Any>) {
        val paramsString = params.entries.joinToString(", ") { "${it.key}=${it.value}" }
        Log.d(TAG, "[$eventName] $paramsString")
    }
}
