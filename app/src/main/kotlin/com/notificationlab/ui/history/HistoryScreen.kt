package com.notificationlab.ui.history

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.notificationlab.R
import com.notificationlab.data.model.NotificationConfig
import com.notificationlab.ui.history.components.ClearHistoryDialog
import com.notificationlab.ui.history.components.DateGroupHeader
import com.notificationlab.ui.history.components.HistoryDetailSheet
import com.notificationlab.ui.history.components.HistoryEmptyState
import com.notificationlab.ui.history.components.HistoryEntryItem

/**
 * History screen showing previously sent notifications.
 *
 * @param onEditAndResend Callback when user wants to edit and resend a historical notification.
 * @param modifier Modifier for the screen container.
 * @param viewModel The ViewModel for the history screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onEditAndResend: (NotificationConfig) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Handle resend results
    LaunchedEffect(uiState.resendResult) {
        when (val result = uiState.resendResult) {
            is SendResult.Success -> {
                snackbarHostState.showSnackbar(
                    message = "Resent: ${result.title}",
                )
                viewModel.dismissResendResult()
            }

            is SendResult.Error -> {
                snackbarHostState.showSnackbar(
                    message = "Failed: ${result.message}",
                )
                viewModel.dismissResendResult()
            }

            null -> { /* No result to handle */ }
        }
    }

    Scaffold(
        topBar = {
            HistoryTopBar(
                hasEntries = uiState.entries.isNotEmpty(),
                onClearAll = viewModel::showClearConfirmation,
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                )
            }
        },
        modifier = modifier,
    ) { paddingValues ->
        HistoryContent(
            uiState = uiState,
            onSearchQueryChange = viewModel::searchHistory,
            onEntryClick = viewModel::showDetails,
            onEntryDelete = viewModel::deleteEntry,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        )
    }

    // Clear confirmation dialog
    if (uiState.showClearConfirmation) {
        ClearHistoryDialog(
            entryCount = uiState.entries.size,
            onConfirm = viewModel::clearAll,
            onDismiss = viewModel::dismissClearConfirmation,
        )
    }

    // Detail bottom sheet
    uiState.selectedEntry?.let { entry ->
        HistoryDetailSheet(
            entry = entry,
            onResend = { viewModel.resend(entry) },
            onEditAndResend = {
                viewModel.hideDetails()
                onEditAndResend(entry.config)
            },
            onDismiss = viewModel::hideDetails,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryTopBar(
    hasEntries: Boolean,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.tab_history),
                style = MaterialTheme.typography.titleMedium,
            )
        },
        actions = {
            AnimatedVisibility(
                visible = hasEntries,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                IconButton(onClick = onClearAll) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = stringResource(R.string.history_clear_all),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        modifier = modifier,
    )
}

@Composable
private fun HistoryContent(
    uiState: HistoryUiState,
    onSearchQueryChange: (String) -> Unit,
    onEntryClick: (com.notificationlab.data.model.HistoryEntry) -> Unit,
    onEntryDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        // Search bar
        SearchBar(
            query = uiState.searchQuery,
            onQueryChange = onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )

        when {
            uiState.isLoading -> {
                LoadingState(modifier = Modifier.fillMaxSize())
            }

            uiState.entries.isEmpty() -> {
                HistoryEmptyState(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                )
            }

            else -> {
                HistoryList(
                    groupedEntries = uiState.groupedEntries,
                    onEntryClick = onEntryClick,
                    onEntryDelete = onEntryDelete,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(text = stringResource(R.string.history_search_hint))
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = stringResource(R.string.history_search_clear),
                    )
                }
            }
        },
        singleLine = true,
        modifier = modifier,
    )
}

@Composable
private fun LoadingState(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun HistoryList(
    groupedEntries: Map<String, List<com.notificationlab.data.model.HistoryEntry>>,
    onEntryClick: (com.notificationlab.data.model.HistoryEntry) -> Unit,
    onEntryDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    ) {
        groupedEntries.forEach { (dateLabel, entries) ->
            // Date group header
            item(key = "header_$dateLabel") {
                DateGroupHeader(
                    label = dateLabel,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }

            // Entries for this group
            items(
                items = entries,
                key = { "entry_${it.id}" },
            ) { entry ->
                HistoryEntryItem(
                    entry = entry,
                    onClick = { onEntryClick(entry) },
                    onDelete = { onEntryDelete(entry.id) },
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }

            // Spacer between groups
            item(key = "spacer_$dateLabel") {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
