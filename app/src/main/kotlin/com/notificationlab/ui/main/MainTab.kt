package com.notificationlab.ui.main

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.ui.graphics.vector.ImageVector
import com.notificationlab.R

/**
 * Represents the tabs in the main screen.
 *
 * @property titleResId The string resource ID for the tab title.
 * @property icon The icon to show in the tab.
 * @property contentDescriptionResId The string resource ID for accessibility description.
 */
enum class MainTab(
    @StringRes val titleResId: Int,
    val icon: ImageVector,
    @StringRes val contentDescriptionResId: Int,
) {
    COMPOSER(R.string.tab_composer, Icons.Outlined.Edit, R.string.cd_tab_composer),
    TEMPLATES(R.string.tab_templates, Icons.Outlined.Description, R.string.cd_tab_templates),
    HISTORY(R.string.tab_history, Icons.Outlined.History, R.string.cd_tab_history),
    ;

    // Keep old property for compatibility but mark as deprecated
    @Deprecated("Use titleResId instead", ReplaceWith("titleResId"))
    val title: String
        get() = when (this) {
            COMPOSER -> "Composer"
            TEMPLATES -> "Templates"
            HISTORY -> "History"
        }
}
