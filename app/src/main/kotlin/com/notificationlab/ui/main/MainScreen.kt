package com.notificationlab.ui.main

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.notificationlab.R
import com.notificationlab.data.model.NotificationConfig
import com.notificationlab.ui.composer.ComposerScreen
import com.notificationlab.ui.history.HistoryScreen
import com.notificationlab.ui.templates.TemplatesScreen
import kotlinx.coroutines.launch

/**
 * Main screen with tab navigation for Composer, Templates, and History.
 *
 * @param modifier Modifier for the main screen container.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
) {
    val tabs = MainTab.entries
    val pagerState = rememberPagerState(
        initialPage = MainTab.COMPOSER.ordinal,
        pageCount = { tabs.size },
    )
    val coroutineScope = rememberCoroutineScope()

    // Shared state for passing config from templates/history to composer
    var pendingConfig by remember { mutableStateOf<NotificationConfig?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontWeight = FontWeight.Bold,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
            )
        },
        modifier = modifier,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            // Tab Row
            TabRow(
                selectedTabIndex = pagerState.currentPage,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                indicator = { tabPositions ->
                    if (pagerState.currentPage < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[pagerState.currentPage]),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
            ) {
                tabs.forEachIndexed { index, tab ->
                    val tabTitle = stringResource(tab.titleResId)
                    val tabContentDescription = stringResource(tab.contentDescriptionResId)
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                        text = {
                            Text(
                                text = tabTitle,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tabContentDescription,
                            )
                        },
                        selectedContentColor = MaterialTheme.colorScheme.primary,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Pager content
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth(),
                // Disable user swiping to prevent accidental tab switches while scrolling
                userScrollEnabled = true,
            ) { page ->
                when (tabs[page]) {
                    MainTab.COMPOSER -> {
                        ComposerScreen(
                            // Pass the pending config and clear it after loading
                            initialConfig = pendingConfig.also {
                                // Clear after being consumed
                                if (it != null && pagerState.currentPage == MainTab.COMPOSER.ordinal) {
                                    pendingConfig = null
                                }
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    MainTab.TEMPLATES -> {
                        TemplatesScreen(
                            onLoadTemplate = { config ->
                                // Set config and navigate to composer tab
                                pendingConfig = config
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(MainTab.COMPOSER.ordinal)
                                }
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    MainTab.HISTORY -> {
                        HistoryScreen(
                            onEditAndResend = { config ->
                                // Set config and navigate to composer tab
                                pendingConfig = config
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(MainTab.COMPOSER.ordinal)
                                }
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}
