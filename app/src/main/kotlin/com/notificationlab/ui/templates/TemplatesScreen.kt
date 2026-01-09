package com.notificationlab.ui.templates

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.notificationlab.R
import com.notificationlab.data.BuiltInTemplate
import com.notificationlab.data.TemplateCategory
import com.notificationlab.data.model.NotificationConfig
import com.notificationlab.data.model.Template
import com.notificationlab.ui.templates.components.CategoryHeader
import com.notificationlab.ui.templates.components.TemplateCard
import com.notificationlab.ui.templates.components.TemplateContextMenu

/**
 * Template library screen showing built-in and user-created templates.
 *
 * @param onLoadTemplate Callback when user selects a template to load into composer.
 * @param modifier Modifier for the screen container.
 * @param viewModel The ViewModel for the templates screen.
 */
@Composable
fun TemplatesScreen(
    onLoadTemplate: (NotificationConfig) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: TemplatesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Handle send/action results
    LaunchedEffect(uiState.sendResult) {
        when (val result = uiState.sendResult) {
            is TemplateSendResult.Success -> {
                snackbarHostState.showSnackbar(
                    message = "Sent: ${result.templateName}",
                )
                viewModel.dismissSendResult()
            }

            is TemplateSendResult.Error -> {
                snackbarHostState.showSnackbar(
                    message = "Error: ${result.message}",
                )
                viewModel.dismissSendResult()
            }

            is TemplateSendResult.Duplicated -> {
                snackbarHostState.showSnackbar(
                    message = "Saved as: ${result.newName}",
                )
                viewModel.dismissSendResult()
            }

            is TemplateSendResult.Deleted -> {
                snackbarHostState.showSnackbar(
                    message = "Deleted: ${result.templateName}",
                )
                viewModel.dismissSendResult()
            }

            null -> { /* No result to handle */ }
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                )
            }
        },
    ) { paddingValues ->
        TemplatesContent(
            uiState = uiState,
            onSearchQueryChange = viewModel::searchTemplates,
            onToggleCategory = viewModel::toggleCategory,
            onTemplateClick = { config -> onLoadTemplate(config) },
            onBuiltInLongClick = viewModel::showContextMenu,
            onUserLongClick = viewModel::showContextMenu,
            onSendBuiltIn = viewModel::sendTemplate,
            onSendUser = viewModel::sendUserTemplate,
            onDuplicateBuiltIn = { template ->
                viewModel.duplicateAsUserTemplate(template, "${template.name} (Copy)")
            },
            onDuplicateUser = { template ->
                viewModel.duplicateUserTemplate(template, "${template.name} (Copy)")
            },
            onDeleteUser = { template ->
                viewModel.deleteUserTemplate(template.id, template.name)
            },
            onDismissContextMenu = viewModel::dismissContextMenu,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        )
    }
}

@Composable
private fun TemplatesContent(
    uiState: TemplatesUiState,
    onSearchQueryChange: (String) -> Unit,
    onToggleCategory: (TemplateCategory) -> Unit,
    onTemplateClick: (NotificationConfig) -> Unit,
    onBuiltInLongClick: (BuiltInTemplate) -> Unit,
    onUserLongClick: (Template) -> Unit,
    onSendBuiltIn: (BuiltInTemplate) -> Unit,
    onSendUser: (Template) -> Unit,
    onDuplicateBuiltIn: (BuiltInTemplate) -> Unit,
    onDuplicateUser: (Template) -> Unit,
    onDeleteUser: (Template) -> Unit,
    onDismissContextMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Filter templates by search query
    val searchQuery = uiState.searchQuery.lowercase()
    val filteredUserTemplates = if (searchQuery.isBlank()) {
        uiState.userTemplates
    } else {
        uiState.userTemplates.filter { template ->
            template.name.lowercase().contains(searchQuery) ||
                template.description.lowercase().contains(searchQuery)
        }
    }

    val filteredBuiltIn = if (searchQuery.isBlank()) {
        uiState.builtInByCategory
    } else {
        uiState.builtInByCategory.mapValues { (_, templates) ->
            templates.filter { template ->
                template.name.lowercase().contains(searchQuery) ||
                    template.description.lowercase().contains(searchQuery)
            }
        }.filterValues { it.isNotEmpty() }
    }

    Column(modifier = modifier) {
        // Search bar
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text(stringResource(R.string.templates_search_hint)) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // User templates section
            if (filteredUserTemplates.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.templates_my_templates),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                }

                items(
                    items = filteredUserTemplates,
                    key = { "user_${it.id}" },
                ) { template ->
                    UserTemplateItem(
                        template = template,
                        isContextMenuTarget = uiState.contextMenuTarget is ContextMenuTarget.User &&
                            (uiState.contextMenuTarget as ContextMenuTarget.User).template.id == template.id,
                        onClick = { onTemplateClick(template.config) },
                        onLongClick = { onUserLongClick(template) },
                        onSendNow = { onSendUser(template) },
                        onEdit = { onTemplateClick(template.config) },
                        onDuplicate = { onDuplicateUser(template) },
                        onDelete = { onDeleteUser(template) },
                        onDismissContextMenu = onDismissContextMenu,
                    )
                }

                item {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
            }

            // Built-in templates by category
            TemplateCategory.entries.forEach { category ->
                val templates = filteredBuiltIn[category] ?: return@forEach
                if (templates.isEmpty()) return@forEach

                item(key = "category_header_${category.name}") {
                    CategoryHeader(
                        title = category.displayName,
                        count = templates.size,
                        expanded = category in uiState.expandedCategories,
                        onToggle = { onToggleCategory(category) },
                    )
                }

                item(key = "category_content_${category.name}") {
                    AnimatedVisibility(
                        visible = category in uiState.expandedCategories,
                        enter = expandVertically(animationSpec = tween(200)),
                        exit = shrinkVertically(animationSpec = tween(200)),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            templates.forEach { template ->
                                BuiltInTemplateItem(
                                    template = template,
                                    isContextMenuTarget = uiState.contextMenuTarget is ContextMenuTarget.BuiltIn &&
                                        (uiState.contextMenuTarget as ContextMenuTarget.BuiltIn).template.id == template.id,
                                    onClick = { onTemplateClick(template.config) },
                                    onLongClick = { onBuiltInLongClick(template) },
                                    onSendNow = { onSendBuiltIn(template) },
                                    onEdit = { onTemplateClick(template.config) },
                                    onDuplicate = { onDuplicateBuiltIn(template) },
                                    onDismissContextMenu = onDismissContextMenu,
                                )
                            }
                        }
                    }
                }
            }

            // Bottom spacing
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun BuiltInTemplateItem(
    template: BuiltInTemplate,
    isContextMenuTarget: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onSendNow: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDismissContextMenu: () -> Unit,
) {
    Box {
        TemplateCard(
            name = template.name,
            description = template.description,
            featureChips = template.featureChips,
            isUserTemplate = false,
            onClick = onClick,
            onLongClick = onLongClick,
        )

        TemplateContextMenu(
            isUserTemplate = false,
            templateName = template.name,
            expanded = isContextMenuTarget,
            onDismiss = onDismissContextMenu,
            onSendNow = onSendNow,
            onEdit = onEdit,
            onDuplicate = onDuplicate,
            onDelete = { /* Not applicable for built-in */ },
        )
    }
}

@Composable
private fun UserTemplateItem(
    template: Template,
    isContextMenuTarget: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onSendNow: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onDismissContextMenu: () -> Unit,
) {
    Box {
        TemplateCard(
            name = template.name,
            description = template.description,
            featureChips = buildUserTemplateChips(template),
            isUserTemplate = true,
            onClick = onClick,
            onLongClick = onLongClick,
        )

        TemplateContextMenu(
            isUserTemplate = true,
            templateName = template.name,
            expanded = isContextMenuTarget,
            onDismiss = onDismissContextMenu,
            onSendNow = onSendNow,
            onEdit = onEdit,
            onDuplicate = onDuplicate,
            onDelete = onDelete,
        )
    }
}

/**
 * Builds feature chips for a user template based on its configuration.
 */
private fun buildUserTemplateChips(template: Template): List<String> {
    val chips = mutableListOf<String>()
    val config = template.config

    // Style
    when {
        config.messagingStyleEnabled -> chips.add("MessagingStyle")
        config.style.displayName != "Default" -> chips.add(config.style.displayName)
    }

    // Features
    if (config.replyEnabled) chips.add("Reply")
    if (config.actions.isNotEmpty()) chips.add("Actions")
    if (config.progressMax > 0) chips.add("Progress")
    if (config.ongoing) chips.add("Ongoing")

    return chips.take(4)
}
