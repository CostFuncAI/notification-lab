package com.notificationlab.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.notificationlab.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages the notification channel for test notifications.
 *
 * Creates and configures the notification channel used by Notification Lab
 * to send test notifications. The channel is created on app start.
 */
@Singleton
class NotificationChannelManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val notificationManager: NotificationManager,
) {

    companion object {
        /**
         * Unique identifier for the test notifications channel.
         */
        const val CHANNEL_ID = "test_notifications"
    }

    /**
     * Creates the notification channel for test notifications.
     *
     * This method is idempotent - calling it multiple times will not
     * recreate or modify the existing channel (user preferences are preserved).
     */
    fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.channel_description)
            enableLights(true)
            enableVibration(true)
        }

        notificationManager.createNotificationChannel(channel)
    }
}
