package com.notificationlab.notification

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Handles notification permission checks and requests.
 *
 * On Android 13 (API 33) and above, POST_NOTIFICATIONS permission is required
 * to display notifications. This handler provides methods to check permission
 * status, request permissions, and open system settings.
 */
@Singleton
class PermissionHandler @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    /**
     * Checks if the app has notification permission.
     *
     * @return True if permission is granted or not required (API < 33).
     */
    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            // Permission not required before Android 13
            true
        }
    }

    /**
     * Checks if the app should show permission rationale to the user.
     *
     * This returns true if the user has previously denied the permission
     * but has not selected "Don't ask again".
     *
     * @param activity The activity context for checking rationale.
     * @return True if rationale should be shown.
     */
    fun shouldShowRationale(activity: Activity): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.shouldShowRequestPermissionRationale(
                activity,
                Manifest.permission.POST_NOTIFICATIONS,
            )
        } else {
            false
        }
    }

    /**
     * Checks if notification permission is permanently denied.
     *
     * This happens when the user has denied permission and selected
     * "Don't ask again", or has denied twice (on some devices).
     *
     * @param activity The activity context.
     * @param wasJustDenied True if the user just denied the permission in the current request.
     * @return True if permission is permanently denied.
     */
    fun isPermanentlyDenied(activity: Activity, wasJustDenied: Boolean): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return false
        }

        // If permission is granted, it's not denied
        if (hasNotificationPermission()) {
            return false
        }

        // If we just got denied and shouldShowRationale is false,
        // it means the user selected "Don't ask again"
        return wasJustDenied && !shouldShowRationale(activity)
    }

    /**
     * Opens the app's notification settings in system settings.
     *
     * This allows users to manually enable notifications when
     * permission was permanently denied.
     *
     * @param context The context to use for starting the activity.
     */
    fun openNotificationSettings(context: Context) {
        val intent = Intent().apply {
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> {
                    action = Settings.ACTION_APP_NOTIFICATION_SETTINGS
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                }
                else -> {
                    action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                    data = android.net.Uri.fromParts("package", context.packageName, null)
                }
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    /**
     * Returns true if notification permission is required on this device.
     *
     * @return True if the device is running Android 13 or higher.
     */
    fun isPermissionRequired(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    }

    companion object {
        /**
         * The notification permission string for Android 13+.
         */
        const val NOTIFICATION_PERMISSION = Manifest.permission.POST_NOTIFICATIONS
    }
}
