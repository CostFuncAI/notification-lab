package com.notificationlab.ui.composer

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.notificationlab.MainActivity
import com.notificationlab.R
import com.notificationlab.data.model.NotificationConfig
import com.notificationlab.notification.PermissionHandler
import com.notificationlab.ui.components.PermissionRequestBanner
import com.notificationlab.ui.composer.components.AppSelectorBottomSheet
import com.notificationlab.ui.composer.components.AppSelectorCard
import com.notificationlab.ui.composer.components.BasicPropertiesSection
import com.notificationlab.ui.composer.components.SaveTemplateDialog
import com.notificationlab.ui.composer.components.SendControlsSection
import com.notificationlab.ui.composer.sections.ActionsSection
import com.notificationlab.ui.composer.sections.AdvancedOptionsSection
import com.notificationlab.ui.composer.sections.ConversationSection
import com.notificationlab.ui.composer.sections.RichContentSection
import kotlinx.coroutines.launch

/**
 * Notification composer screen.
 *
 * Allows users to build and send custom notifications with full control
 * over all notification properties.
 *
 * @param initialConfig Optional config to pre-populate the form (for edit/resend).
 * @param onSaveTemplate Callback when user saves the current config as a template.
 * @param modifier Modifier for the screen container.
 * @param viewModel The ViewModel for the composer screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComposerScreen(
    initialConfig: NotificationConfig? = null,
    onSaveTemplate: (NotificationConfig) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: ComposerViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Bottom sheet state for app selector
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showAppSelector by remember { mutableStateOf(false) }

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { isGranted ->
        val activity = context as? MainActivity
        val shouldShowRationale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && activity != null) {
            ActivityCompat.shouldShowRequestPermissionRationale(
                activity,
                Manifest.permission.POST_NOTIFICATIONS,
            )
        } else {
            false
        }
        viewModel.onPermissionResult(isGranted, shouldShowRationale)
    }

    // Check permission on resume
    LaunchedEffect(Unit) {
        viewModel.checkPermission()
    }

    // Load initial config if provided
    LaunchedEffect(initialConfig) {
        initialConfig?.let { config ->
            viewModel.loadConfig(config)
        }
    }

    // State for save template dialog
    var showSaveTemplateDialog by remember { mutableStateOf(false) }

    // Handle send result
    LaunchedEffect(uiState.sendResult) {
        when (val result = uiState.sendResult) {
            is SendResult.Success -> {
                snackbarHostState.showSnackbar(
                    message = "Notification sent (ID: ${result.notificationId})",
                )
                viewModel.dismissSendResult()
            }

            is SendResult.Error -> {
                snackbarHostState.showSnackbar(
                    message = "Failed to send: ${result.message}",
                )
                viewModel.dismissSendResult()
            }

            is SendResult.TemplateSaved -> {
                snackbarHostState.showSnackbar(
                    message = "Template saved: ${result.templateName}",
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Permission request banner (shown when permission not granted)
            if (!uiState.hasNotificationPermission) {
                item {
                    PermissionRequestBanner(
                        onRequestPermission = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(PermissionHandler.NOTIFICATION_PERMISSION)
                            }
                        },
                        onOpenSettings = {
                            val permissionHandler = PermissionHandler(context)
                            permissionHandler.openNotificationSettings(context)
                        },
                        isPermanentlyDenied = uiState.isPermanentlyDenied,
                    )
                }
            }

            // App Selector Card
            item {
                SectionLabel(text = stringResource(R.string.composer_section_source))
                Spacer(modifier = Modifier.height(8.dp))
                AppSelectorCard(
                    selectedApp = uiState.selectedApp,
                    packageName = uiState.config.sourcePackage,
                    onClick = { showAppSelector = true },
                )
            }

            // Basic Properties Section
            item {
                SectionLabel(text = stringResource(R.string.composer_section_basic))
                Spacer(modifier = Modifier.height(8.dp))
                BasicPropertiesSection(
                    config = uiState.config,
                    validationErrors = uiState.validationErrors,
                    onTitleChange = viewModel::updateTitle,
                    onTextChange = viewModel::updateText,
                    onPriorityChange = viewModel::updatePriority,
                    onCategoryChange = viewModel::updateCategory,
                    onChannelIdChange = viewModel::updateChannelId,
                    onVisibilityChange = viewModel::updateVisibility,
                    onAutoCancelChange = viewModel::updateAutoCancel,
                    onOngoingChange = viewModel::updateOngoing,
                    onBadgeCountChange = viewModel::updateBadgeCount,
                )
            }

            // Rich Content Section
            item {
                RichContentSection(
                    config = uiState.config,
                    expanded = ComposerSection.RICH_CONTENT in uiState.expandedSections,
                    onExpandedChange = { viewModel.toggleSection(ComposerSection.RICH_CONTENT) },
                    onStyleChange = viewModel::updateStyle,
                    onBigTextChange = viewModel::updateBigText,
                    onBigPictureUrlChange = viewModel::updateBigPictureUrl,
                    onInboxLinesChange = viewModel::updateInboxLines,
                    onLargeIconUrlChange = viewModel::updateLargeIconUrl,
                    onAccentColorChange = viewModel::updateAccentColor,
                    onProgressChange = viewModel::updateProgress,
                )
            }

            // Actions Section
            item {
                ActionsSection(
                    config = uiState.config,
                    expanded = ComposerSection.ACTIONS in uiState.expandedSections,
                    onExpandedChange = { viewModel.toggleSection(ComposerSection.ACTIONS) },
                    onActionsChange = viewModel::updateActions,
                    onReplyEnabledChange = viewModel::updateReplyEnabled,
                    onReplyLabelChange = viewModel::updateReplyLabel,
                )
            }

            // Conversation Section
            item {
                ConversationSection(
                    config = uiState.config,
                    expanded = ComposerSection.CONVERSATION in uiState.expandedSections,
                    onExpandedChange = { viewModel.toggleSection(ComposerSection.CONVERSATION) },
                    onMessagingStyleChange = viewModel::updateMessagingStyleEnabled,
                    onConversationTitleChange = viewModel::updateConversationTitle,
                    onGroupConversationChange = viewModel::updateGroupConversation,
                    onMessagesChange = viewModel::updateMessages,
                    onTypingIndicatorChange = viewModel::updateTypingIndicator,
                )
            }

            // Advanced Options Section
            item {
                AdvancedOptionsSection(
                    config = uiState.config,
                    expanded = ComposerSection.ADVANCED in uiState.expandedSections,
                    onExpandedChange = { viewModel.toggleSection(ComposerSection.ADVANCED) },
                    onGroupKeyChange = viewModel::updateGroupKey,
                    onIsGroupSummaryChange = viewModel::updateIsGroupSummary,
                    onSortKeyChange = viewModel::updateSortKey,
                    onTimestampChange = viewModel::updateTimestamp,
                    onTimeoutChange = viewModel::updateTimeout,
                    onOnlyAlertOnceChange = viewModel::updateOnlyAlertOnce,
                    onLocalOnlyChange = viewModel::updateLocalOnly,
                    onSoundUriChange = viewModel::updateSoundUri,
                    onVibrationPatternChange = viewModel::updateVibrationPattern,
                    onLedColorChange = viewModel::updateLedColor,
                )
            }

            // Send Controls
            item {
                Spacer(modifier = Modifier.height(8.dp))
                SendControlsSection(
                    isLoading = uiState.isLoading,
                    onSendNow = viewModel::sendNotification,
                    onSendDelayed = viewModel::sendDelayed,
                    onSendMultiple = viewModel::sendMultiple,
                    onSaveTemplate = { showSaveTemplateDialog = true },
                    onReset = viewModel::reset,
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // App Selector Bottom Sheet
        if (showAppSelector) {
            AppSelectorBottomSheet(
                presetApps = uiState.presetApps,
                allApps = uiState.filteredApps,
                searchQuery = uiState.appSearchQuery,
                onSearchQueryChange = viewModel::searchApps,
                onAppSelected = { app ->
                    viewModel.selectApp(app)
                    coroutineScope.launch {
                        sheetState.hide()
                        showAppSelector = false
                    }
                },
                onSelfSelected = {
                    viewModel.clearSelectedApp()
                    coroutineScope.launch {
                        sheetState.hide()
                        showAppSelector = false
                    }
                },
                onDismiss = { showAppSelector = false },
                sheetState = sheetState,
                selectedApp = uiState.selectedApp,
            )
        }

        // Save Template Dialog
        if (showSaveTemplateDialog) {
            SaveTemplateDialog(
                onDismiss = { showSaveTemplateDialog = false },
                onSave = { name, description ->
                    showSaveTemplateDialog = false
                    viewModel.saveAsTemplate(name, description)
                },
            )
        }
    }
}

/**
 * Section label for grouping form fields.
 */
@Composable
private fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier,
    )
}

