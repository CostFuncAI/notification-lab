package com.notificationlab.data.model

import android.graphics.drawable.Drawable

/**
 * Represents an installed app that can be selected as the notification source.
 *
 * @property packageName The package name of the app (e.g., "com.whatsapp").
 * @property appName The user-friendly display name of the app.
 * @property icon The app's icon drawable, or null if not available.
 */
data class InstalledApp(
    val packageName: String,
    val appName: String,
    val icon: Drawable? = null,
)
