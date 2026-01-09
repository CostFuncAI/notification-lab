package com.notificationlab

import android.app.Application
import com.notificationlab.notification.NotificationChannelManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Application class for Notification Lab.
 *
 * Initializes Hilt dependency injection and creates the notification channel
 * on app start.
 */
@HiltAndroidApp
class NotificationLabApp : Application() {

    @Inject
    lateinit var notificationChannelManager: NotificationChannelManager

    override fun onCreate() {
        super.onCreate()
        notificationChannelManager.createChannel()
    }
}
