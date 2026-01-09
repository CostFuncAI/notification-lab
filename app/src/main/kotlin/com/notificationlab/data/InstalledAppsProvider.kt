package com.notificationlab.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.notificationlab.data.model.InstalledApp
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Provides information about installed apps on the device.
 *
 * Used to populate the app selector in the notification composer,
 * allowing users to spoof notifications from other apps.
 */
@Singleton
class InstalledAppsProvider @Inject constructor(
    @ApplicationContext private val context: Context,
    private val packageManager: PackageManager,
) {

    companion object {
        /**
         * List of commonly used app packages that appear as presets.
         * These are shown first for quick selection.
         */
        val PRESET_PACKAGES = listOf(
            "com.whatsapp",
            "com.google.android.gm",
            "com.Slack",
            "org.telegram.messenger",
            "com.instagram.android",
            "com.twitter.android",
            "com.facebook.orca",
            "com.discord",
            "com.microsoft.teams",
            "com.microsoft.office.outlook",
        )
    }

    /**
     * Returns all installed apps with launcher activities.
     *
     * @return List of [InstalledApp] sorted alphabetically by app name.
     */
    fun getInstalledApps(): List<InstalledApp> {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        return packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .mapNotNull { resolveInfo ->
                val applicationInfo = resolveInfo.activityInfo.applicationInfo
                try {
                    InstalledApp(
                        packageName = applicationInfo.packageName,
                        appName = packageManager.getApplicationLabel(applicationInfo).toString(),
                        icon = packageManager.getApplicationIcon(applicationInfo),
                    )
                } catch (e: Exception) {
                    null
                }
            }
            .distinctBy { it.packageName }
            .sortedBy { it.appName.lowercase() }
    }

    /**
     * Returns preset apps that are installed on the device.
     *
     * @return List of [InstalledApp] for common apps that are actually installed.
     */
    fun getPresetApps(): List<InstalledApp> {
        return PRESET_PACKAGES.mapNotNull { packageName ->
            try {
                val applicationInfo = packageManager.getApplicationInfo(packageName, 0)
                InstalledApp(
                    packageName = packageName,
                    appName = packageManager.getApplicationLabel(applicationInfo).toString(),
                    icon = packageManager.getApplicationIcon(applicationInfo),
                )
            } catch (e: PackageManager.NameNotFoundException) {
                null
            }
        }
    }

    /**
     * Searches installed apps by name or package.
     *
     * @param query The search query (case-insensitive).
     * @return List of matching [InstalledApp] entries.
     */
    fun searchApps(query: String): List<InstalledApp> {
        if (query.isBlank()) {
            return getInstalledApps()
        }

        val lowerQuery = query.lowercase()
        return getInstalledApps().filter { app ->
            app.appName.lowercase().contains(lowerQuery) ||
                app.packageName.lowercase().contains(lowerQuery)
        }
    }

    /**
     * Gets information about a specific app by package name.
     *
     * @param packageName The package name to look up.
     * @return [InstalledApp] if found, null otherwise.
     */
    fun getAppInfo(packageName: String): InstalledApp? {
        return try {
            val applicationInfo = packageManager.getApplicationInfo(packageName, 0)
            InstalledApp(
                packageName = packageName,
                appName = packageManager.getApplicationLabel(applicationInfo).toString(),
                icon = packageManager.getApplicationIcon(applicationInfo),
            )
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }
    }
}
