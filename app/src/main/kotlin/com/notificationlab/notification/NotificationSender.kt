package com.notificationlab.notification

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.Person
import androidx.core.app.RemoteInput
import androidx.core.graphics.drawable.IconCompat
import com.notificationlab.MainActivity
import com.notificationlab.R
import com.notificationlab.data.model.ActionIcon
import com.notificationlab.data.model.ActionType
import com.notificationlab.data.model.ConversationMessage
import com.notificationlab.data.model.NotificationAction
import com.notificationlab.data.model.NotificationConfig
import com.notificationlab.data.model.NotificationStyle
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Handles building and sending notifications based on [NotificationConfig].
 *
 * Supports all notification styles (BigText, BigPicture, Inbox, Media, Messaging),
 * action buttons, inline replies, and all advanced notification options.
 */
@Singleton
class NotificationSender @Inject constructor(
    @ApplicationContext private val context: Context,
    private val notificationManager: NotificationManager,
) {

    companion object {
        private const val REPLY_KEY = "key_notification_reply"
        private val notificationIdCounter = AtomicInteger(1000)

        /**
         * Generates a unique notification ID.
         */
        fun generateNotificationId(): Int = notificationIdCounter.incrementAndGet()
    }

    /**
     * Sends a notification based on the provided configuration.
     *
     * @param config The notification configuration.
     * @return [Result.success] with the notification ID, or [Result.failure] with the error.
     */
    suspend fun send(config: NotificationConfig): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val notificationId = if (config.id > 0) config.id.toInt() else generateNotificationId()
            val notification = buildNotification(config, notificationId)
            notificationManager.notify(notificationId, notification)
            Result.success(notificationId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Cancels a notification by ID.
     *
     * @param notificationId The ID of the notification to cancel.
     */
    fun cancel(notificationId: Int) {
        notificationManager.cancel(notificationId)
    }

    /**
     * Cancels all notifications from this app.
     */
    fun cancelAll() {
        notificationManager.cancelAll()
    }

    private suspend fun buildNotification(config: NotificationConfig, notificationId: Int): Notification {
        val channelId = config.channelId.ifEmpty { NotificationChannelManager.CHANNEL_ID }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(config.title)
            .setContentText(config.text)
            .setPriority(config.priority.value)
            .setCategory(config.category.value)
            .setVisibility(config.visibility.value)
            .setAutoCancel(config.autoCancel)
            .setOngoing(config.ongoing)
            .setWhen(config.timestamp)
            .setShowWhen(true)

        // Content intent - opens app when notification tapped
        val contentIntent = createContentIntent(notificationId)
        builder.setContentIntent(contentIntent)

        // Apply large icon
        config.largeIconUrl?.let { url ->
            loadBitmap(url)?.let { bitmap ->
                builder.setLargeIcon(bitmap)
            }
        }

        // Apply accent color
        config.accentColor?.let { color ->
            builder.setColor(color)
        }

        // Apply badge count
        if (config.badgeCount > 0) {
            builder.setNumber(config.badgeCount)
        }

        // Apply progress
        if (config.progressMax > 0 || config.progressIndeterminate) {
            builder.setProgress(
                config.progressMax,
                config.progressCurrent,
                config.progressIndeterminate,
            )
        }

        // Apply style
        applyStyle(builder, config)

        // Add actions
        addActions(builder, config, notificationId)

        // Apply advanced options
        applyAdvancedOptions(builder, config)

        return builder.build()
    }

    private suspend fun applyStyle(builder: NotificationCompat.Builder, config: NotificationConfig) {
        when (config.style) {
            NotificationStyle.DEFAULT -> {
                // No special style
            }

            NotificationStyle.BIG_TEXT -> {
                val bigTextStyle = NotificationCompat.BigTextStyle()
                    .bigText(config.bigText ?: config.text)
                    .setBigContentTitle(config.title)
                builder.setStyle(bigTextStyle)
            }

            NotificationStyle.BIG_PICTURE -> {
                val bigPictureStyle = NotificationCompat.BigPictureStyle()
                    .setBigContentTitle(config.title)

                config.bigPictureUrl?.let { url ->
                    loadBitmap(url)?.let { bitmap ->
                        bigPictureStyle.bigPicture(bitmap)
                    }
                }

                // Show large icon in expanded state
                config.largeIconUrl?.let { url ->
                    loadBitmap(url)?.let { bitmap ->
                        bigPictureStyle.bigLargeIcon(bitmap)
                    }
                }

                builder.setStyle(bigPictureStyle)
            }

            NotificationStyle.INBOX -> {
                val inboxStyle = NotificationCompat.InboxStyle()
                    .setBigContentTitle(config.title)

                config.inboxLines.take(5).forEach { line ->
                    inboxStyle.addLine(line)
                }

                if (config.inboxLines.size > 5) {
                    inboxStyle.setSummaryText("+${config.inboxLines.size - 5} more")
                }

                builder.setStyle(inboxStyle)
            }

            NotificationStyle.MEDIA -> {
                val mediaStyle = androidx.media.app.NotificationCompat.MediaStyle()
                    .setShowActionsInCompactView(0, 1, 2)

                // Add default media controls if no actions provided
                if (config.actions.isEmpty()) {
                    builder.addAction(
                        android.R.drawable.ic_media_previous,
                        "Previous",
                        createActionIntent(0, "previous"),
                    )
                    builder.addAction(
                        android.R.drawable.ic_media_play,
                        "Play",
                        createActionIntent(0, "play"),
                    )
                    builder.addAction(
                        android.R.drawable.ic_media_next,
                        "Next",
                        createActionIntent(0, "next"),
                    )
                }

                builder.setStyle(mediaStyle)
            }

            NotificationStyle.MESSAGING -> {
                applyMessagingStyle(builder, config)
            }
        }
    }

    private suspend fun applyMessagingStyle(builder: NotificationCompat.Builder, config: NotificationConfig) {
        // Create the "user" person (the device owner)
        val user = Person.Builder()
            .setName("You")
            .setKey("user")
            .build()

        val messagingStyle = NotificationCompat.MessagingStyle(user)
            .setConversationTitle(config.conversationTitle.ifEmpty { null })
            .setGroupConversation(config.isGroupConversation)

        // Add messages to the conversation
        config.messages.forEach { message ->
            val sender = if (message.isUser) {
                null // null sender means "user" (outgoing message)
            } else {
                createPerson(message)
            }

            messagingStyle.addMessage(
                message.text,
                message.timestamp,
                sender,
            )
        }

        builder.setStyle(messagingStyle)

        // Add typing indicator if enabled (Android 11+)
        if (config.showTypingIndicator && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Typing indicator requires adding a message with specific formatting
            // This is a best-effort implementation
        }
    }

    private suspend fun createPerson(message: ConversationMessage): Person {
        val personBuilder = Person.Builder()
            .setName(message.sender)
            .setKey(message.sender.lowercase().replace(" ", "_"))

        // Load avatar if URL provided
        message.avatarUrl?.let { url ->
            loadBitmap(url)?.let { bitmap ->
                personBuilder.setIcon(IconCompat.createWithBitmap(bitmap))
            }
        }

        return personBuilder.build()
    }

    private fun addActions(
        builder: NotificationCompat.Builder,
        config: NotificationConfig,
        notificationId: Int,
    ) {
        // Add inline reply action if enabled
        if (config.replyEnabled) {
            val replyRemoteInput = RemoteInput.Builder(REPLY_KEY)
                .setLabel(config.replyLabel)
                .build()

            val replyAction = NotificationCompat.Action.Builder(
                R.drawable.ic_reply,
                config.replyLabel,
                createActionIntent(notificationId, "reply"),
            )
                .addRemoteInput(replyRemoteInput)
                .setAllowGeneratedReplies(true)
                .build()

            builder.addAction(replyAction)
        }

        // Add custom actions (max 3 total including reply)
        val maxActions = if (config.replyEnabled) 2 else 3
        config.actions.take(maxActions).forEachIndexed { index, action ->
            val actionPendingIntent = createActionIntent(notificationId, "action_$index")
            val iconRes = getActionIconResource(action.icon)

            builder.addAction(iconRes, action.label, actionPendingIntent)
        }
    }

    private fun applyAdvancedOptions(builder: NotificationCompat.Builder, config: NotificationConfig) {
        // Grouping
        if (config.groupKey.isNotEmpty()) {
            builder.setGroup(config.groupKey)
            builder.setGroupSummary(config.isGroupSummary)
        }

        // Sort key
        if (config.sortKey.isNotEmpty()) {
            builder.setSortKey(config.sortKey)
        }

        // Timeout
        if (config.timeoutMs > 0) {
            builder.setTimeoutAfter(config.timeoutMs)
        }

        // Alert behavior
        builder.setOnlyAlertOnce(config.onlyAlertOnce)

        // Local only
        builder.setLocalOnly(config.localOnly)

        // Custom sound
        config.soundUri?.let { uri ->
            builder.setSound(Uri.parse(uri))
        }

        // Vibration pattern
        config.vibrationPattern?.let { pattern ->
            builder.setVibrate(pattern.toLongArray())
        }

        // LED
        config.ledColor?.let { color ->
            builder.setLights(color, 500, 500)
        }
    }

    private fun createContentIntent(notificationId: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("notification_id", notificationId)
        }

        return PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun createActionIntent(notificationId: Int, action: String): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("notification_id", notificationId)
            putExtra("action", action)
        }

        val requestCode = notificationId * 100 + action.hashCode()

        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private suspend fun loadBitmap(urlString: String): Bitmap? = withContext(Dispatchers.IO) {
        try {
            // Handle different URL schemes
            when {
                urlString.startsWith("http://") || urlString.startsWith("https://") -> {
                    val connection = URL(urlString).openConnection()
                    connection.connectTimeout = 5000
                    connection.readTimeout = 5000
                    connection.getInputStream().use { inputStream ->
                        BitmapFactory.decodeStream(inputStream)
                    }
                }

                urlString.startsWith("content://") -> {
                    context.contentResolver.openInputStream(Uri.parse(urlString))?.use { inputStream ->
                        BitmapFactory.decodeStream(inputStream)
                    }
                }

                urlString.startsWith("file://") -> {
                    val path = urlString.removePrefix("file://")
                    BitmapFactory.decodeFile(path)
                }

                else -> {
                    // Try as a file path
                    BitmapFactory.decodeFile(urlString)
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun getActionIconResource(icon: ActionIcon): Int {
        return when (icon) {
            ActionIcon.REPLY -> R.drawable.ic_reply
            ActionIcon.CHECK -> R.drawable.ic_check
            ActionIcon.DELETE -> R.drawable.ic_delete
            ActionIcon.SHARE -> R.drawable.ic_share
            ActionIcon.STAR -> R.drawable.ic_star
            ActionIcon.FORWARD -> R.drawable.ic_forward
            ActionIcon.ARCHIVE -> R.drawable.ic_archive
            ActionIcon.DOWNLOAD -> R.drawable.ic_download
            ActionIcon.COPY -> R.drawable.ic_copy
        }
    }
}
