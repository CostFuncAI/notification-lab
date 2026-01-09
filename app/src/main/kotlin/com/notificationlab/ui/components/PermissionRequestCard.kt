package com.notificationlab.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.notificationlab.R

/**
 * Card prompting the user to grant notification permission.
 *
 * Shows different content based on whether the permission was permanently denied.
 * When permanently denied, directs the user to settings instead of requesting again.
 *
 * @param onRequestPermission Callback when user clicks to request permission.
 * @param onOpenSettings Callback when user clicks to open settings.
 * @param isPermanentlyDenied True if user selected "Don't ask again".
 * @param modifier Modifier for the card container.
 */
@Composable
fun PermissionRequestCard(
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    isPermanentlyDenied: Boolean,
    modifier: Modifier = Modifier,
) {
    val cardContentDescription = stringResource(R.string.permission_card_content_description)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = cardContentDescription },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Icon
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary,
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Title
            Text(
                text = stringResource(R.string.permission_notification_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Description
            Text(
                text = if (isPermanentlyDenied) {
                    stringResource(R.string.permission_permanently_denied_message)
                } else {
                    stringResource(R.string.permission_notification_rationale)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Action buttons
            if (isPermanentlyDenied) {
                // Show settings button when permanently denied
                Button(
                    onClick = onOpenSettings,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.permission_open_settings))
                }
            } else {
                // Show request button when not permanently denied
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onRequestPermission,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(text = stringResource(R.string.permission_enable_notifications))
                    }
                }
            }
        }
    }
}

/**
 * Compact version of the permission request card shown inline in the composer.
 *
 * @param onRequestPermission Callback when user clicks to request permission.
 * @param onOpenSettings Callback when user clicks to open settings.
 * @param isPermanentlyDenied True if user selected "Don't ask again".
 * @param modifier Modifier for the card container.
 */
@Composable
fun PermissionRequestBanner(
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    isPermanentlyDenied: Boolean,
    modifier: Modifier = Modifier,
) {
    val bannerContentDescription = stringResource(R.string.permission_banner_content_description)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = bannerContentDescription },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.error,
            )

            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = stringResource(R.string.permission_notification_required),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                    text = stringResource(R.string.permission_notification_required_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f),
                )
            }

            if (isPermanentlyDenied) {
                OutlinedButton(onClick = onOpenSettings) {
                    Text(text = stringResource(R.string.permission_settings))
                }
            } else {
                Button(onClick = onRequestPermission) {
                    Text(text = stringResource(R.string.permission_enable))
                }
            }
        }
    }
}
