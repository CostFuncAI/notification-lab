package com.notificationlab.ui.composer.sections

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.notificationlab.R
import com.notificationlab.data.model.ActionIcon
import com.notificationlab.data.model.ActionType
import com.notificationlab.data.model.NotificationAction
import com.notificationlab.data.model.NotificationConfig
import com.notificationlab.ui.components.ExpandableSection
import com.notificationlab.ui.components.LabeledSwitch
import com.notificationlab.ui.composer.components.ActionItemEditor

/**
 * Quick action types for preset action buttons.
 */
enum class QuickActionType(val icon: ActionIcon, val label: String, val actionType: ActionType) {
    MARK_READ(ActionIcon.CHECK, "Mark Read", ActionType.DISMISS),
    SHARE(ActionIcon.SHARE, "Share", ActionType.OPEN_APP),
    DELETE(ActionIcon.DELETE, "Delete", ActionType.DISMISS),
}

/**
 * Actions section for the notification composer.
 *
 * Allows configuration of:
 * - Up to 3 action buttons
 * - Quick-add preset actions (Mark Read, Share, Delete)
 * - Inline reply functionality
 *
 * @param config Current notification configuration.
 * @param expanded Whether the section is expanded.
 * @param onExpandedChange Callback when expansion state changes.
 * @param onActionsChange Callback when the actions list changes.
 * @param onReplyEnabledChange Callback when inline reply is toggled.
 * @param onReplyLabelChange Callback when reply label changes.
 * @param modifier Modifier for the section container.
 */
@Composable
fun ActionsSection(
    config: NotificationConfig,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onActionsChange: (List<NotificationAction>) -> Unit,
    onReplyEnabledChange: (Boolean) -> Unit,
    onReplyLabelChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    ExpandableSection(
        title = stringResource(R.string.composer_section_actions),
        subtitle = stringResource(R.string.composer_section_actions_subtitle),
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = modifier,
    ) {
        ActionsSectionContent(
            config = config,
            onActionsChange = onActionsChange,
            onReplyEnabledChange = onReplyEnabledChange,
            onReplyLabelChange = onReplyLabelChange,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActionsSectionContent(
    config: NotificationConfig,
    onActionsChange: (List<NotificationAction>) -> Unit,
    onReplyEnabledChange: (Boolean) -> Unit,
    onReplyLabelChange: (String) -> Unit,
) {
    val maxActions = 3
    val canAddMore = config.actions.size < maxActions

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header with count
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.actions_section_title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
                text = stringResource(R.string.actions_section_count, config.actions.size, maxActions),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Existing actions
        config.actions.forEachIndexed { index, action ->
            ActionItemEditor(
                action = action,
                index = index + 1,
                onActionChange = { updatedAction ->
                    val updated = config.actions.toMutableList()
                    updated[index] = updatedAction
                    onActionsChange(updated)
                },
                onDelete = {
                    val updated = config.actions.toMutableList()
                    updated.removeAt(index)
                    onActionsChange(updated)
                },
            )
        }

        // Add action button
        if (canAddMore) {
            Button(
                onClick = {
                    val updated = config.actions.toMutableList()
                    updated.add(NotificationAction())
                    onActionsChange(updated)
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp),
                )
                Text(stringResource(R.string.actions_add_action))
            }
        }

        // Quick-add actions
        if (canAddMore) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.actions_quick_add_label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuickActionType.entries.forEach { quickAction ->
                    val alreadyExists = config.actions.any { it.label == quickAction.label }
                    if (!alreadyExists) {
                        AssistChip(
                            onClick = {
                                if (config.actions.size < maxActions) {
                                    val updated = config.actions.toMutableList()
                                    updated.add(
                                        NotificationAction(
                                            icon = quickAction.icon,
                                            label = quickAction.label,
                                            actionType = quickAction.actionType,
                                        ),
                                    )
                                    onActionsChange(updated)
                                }
                            },
                            label = { Text(quickAction.label) },
                            leadingIcon = {
                                Icon(
                                    imageVector = when (quickAction) {
                                        QuickActionType.MARK_READ -> Icons.Default.Check
                                        QuickActionType.SHARE -> Icons.Default.Share
                                        QuickActionType.DELETE -> Icons.Default.Delete
                                    },
                                    contentDescription = null,
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            ),
                        )
                    }
                }
            }
        }

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(vertical = 8.dp),
        )

        // Inline Reply Section
        Text(
            text = stringResource(R.string.actions_inline_reply_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        LabeledSwitch(
            label = stringResource(R.string.actions_inline_reply_enabled),
            checked = config.replyEnabled,
            onCheckedChange = onReplyEnabledChange,
        )

        AnimatedVisibility(
            visible = config.replyEnabled,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            OutlinedTextField(
                value = config.replyLabel,
                onValueChange = onReplyLabelChange,
                label = { Text(stringResource(R.string.actions_reply_label)) },
                placeholder = { Text(stringResource(R.string.actions_reply_label_placeholder)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
