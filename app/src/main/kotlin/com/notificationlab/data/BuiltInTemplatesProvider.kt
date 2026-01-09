package com.notificationlab.data

import com.notificationlab.data.model.ActionIcon
import com.notificationlab.data.model.ActionType
import com.notificationlab.data.model.ConversationMessage
import com.notificationlab.data.model.NotificationAction
import com.notificationlab.data.model.NotificationCategory
import com.notificationlab.data.model.NotificationConfig
import com.notificationlab.data.model.NotificationPriority
import com.notificationlab.data.model.NotificationStyle

/**
 * Provides built-in notification templates for common use cases.
 */
object BuiltInTemplatesProvider {

    /**
     * Returns all built-in templates.
     */
    fun getAllTemplates(): List<BuiltInTemplate> = allTemplates

    /**
     * Returns templates filtered by category.
     */
    fun getTemplatesByCategory(category: TemplateCategory): List<BuiltInTemplate> {
        return allTemplates.filter { it.category == category }
    }

    /**
     * Returns templates grouped by category.
     */
    fun getTemplatesGroupedByCategory(): Map<TemplateCategory, List<BuiltInTemplate>> {
        return allTemplates.groupBy { it.category }
    }

    private val allTemplates: List<BuiltInTemplate> = listOf(
        // ===============================================
        // MESSAGING TEMPLATES (5)
        // ===============================================
        BuiltInTemplate(
            id = "messaging_whatsapp_single",
            name = "WhatsApp Message",
            description = "Single message with reply action",
            category = TemplateCategory.MESSAGING,
            featureChips = listOf("MessagingStyle", "Reply", "Avatar"),
            config = NotificationConfig(
                sourceAppName = "WhatsApp",
                sourcePackage = "com.whatsapp",
                title = "Sarah Johnson",
                text = "Hey! Are you free for coffee tomorrow? I have some exciting news to share!",
                priority = NotificationPriority.HIGH,
                category = NotificationCategory.MESSAGE,
                style = NotificationStyle.MESSAGING,
                messagingStyleEnabled = true,
                conversationTitle = "",
                isGroupConversation = false,
                messages = listOf(
                    ConversationMessage(
                        sender = "Sarah Johnson",
                        text = "Hey! Are you free for coffee tomorrow? I have some exciting news to share!",
                        timestamp = System.currentTimeMillis(),
                        isUser = false,
                    ),
                ),
                replyEnabled = true,
                replyLabel = "Reply to Sarah",
                actions = listOf(
                    NotificationAction(
                        icon = ActionIcon.CHECK,
                        label = "Mark Read",
                        actionType = ActionType.DISMISS,
                    ),
                ),
            ),
        ),

        BuiltInTemplate(
            id = "messaging_whatsapp_group",
            name = "WhatsApp Group",
            description = "Group conversation with multiple senders",
            category = TemplateCategory.MESSAGING,
            featureChips = listOf("MessagingStyle", "Group", "Reply"),
            config = NotificationConfig(
                sourceAppName = "WhatsApp",
                sourcePackage = "com.whatsapp",
                title = "Family Group",
                text = "Mom: Don't forget about dinner on Sunday!",
                priority = NotificationPriority.HIGH,
                category = NotificationCategory.MESSAGE,
                style = NotificationStyle.MESSAGING,
                messagingStyleEnabled = true,
                conversationTitle = "Family Group",
                isGroupConversation = true,
                messages = listOf(
                    ConversationMessage(
                        sender = "Dad",
                        text = "Anyone know what time the game starts?",
                        timestamp = System.currentTimeMillis() - 120000,
                        isUser = false,
                    ),
                    ConversationMessage(
                        sender = "Mom",
                        text = "Don't forget about dinner on Sunday!",
                        timestamp = System.currentTimeMillis() - 60000,
                        isUser = false,
                    ),
                    ConversationMessage(
                        sender = "Sister",
                        text = "I'll bring dessert!",
                        timestamp = System.currentTimeMillis(),
                        isUser = false,
                    ),
                ),
                replyEnabled = true,
                replyLabel = "Reply to group",
                badgeCount = 3,
            ),
        ),

        BuiltInTemplate(
            id = "messaging_whatsapp_call",
            name = "WhatsApp Voice Call",
            description = "Incoming call notification",
            category = TemplateCategory.MESSAGING,
            featureChips = listOf("High Priority", "Actions", "Ongoing"),
            config = NotificationConfig(
                sourceAppName = "WhatsApp",
                sourcePackage = "com.whatsapp",
                title = "John Smith",
                text = "Incoming voice call",
                priority = NotificationPriority.MAX,
                category = NotificationCategory.CALL,
                ongoing = true,
                autoCancel = false,
                actions = listOf(
                    NotificationAction(
                        icon = ActionIcon.CHECK,
                        label = "Answer",
                        actionType = ActionType.OPEN_APP,
                    ),
                    NotificationAction(
                        icon = ActionIcon.DELETE,
                        label = "Decline",
                        actionType = ActionType.DISMISS,
                    ),
                ),
            ),
        ),

        BuiltInTemplate(
            id = "messaging_telegram",
            name = "Telegram Message",
            description = "Telegram message with inline reply",
            category = TemplateCategory.MESSAGING,
            featureChips = listOf("MessagingStyle", "Reply", "Quick Actions"),
            config = NotificationConfig(
                sourceAppName = "Telegram",
                sourcePackage = "org.telegram.messenger",
                title = "Alex Chen",
                text = "Check out this cool article I found! It's about AI and machine learning.",
                priority = NotificationPriority.HIGH,
                category = NotificationCategory.MESSAGE,
                style = NotificationStyle.MESSAGING,
                messagingStyleEnabled = true,
                messages = listOf(
                    ConversationMessage(
                        sender = "Alex Chen",
                        text = "Check out this cool article I found! It's about AI and machine learning.",
                        timestamp = System.currentTimeMillis(),
                        isUser = false,
                    ),
                ),
                replyEnabled = true,
                replyLabel = "Reply",
                actions = listOf(
                    NotificationAction(
                        icon = ActionIcon.CHECK,
                        label = "Read",
                        actionType = ActionType.DISMISS,
                    ),
                ),
            ),
        ),

        BuiltInTemplate(
            id = "messaging_discord",
            name = "Discord Mention",
            description = "Discord channel mention notification",
            category = TemplateCategory.MESSAGING,
            featureChips = listOf("MessagingStyle", "Channel", "Reply"),
            config = NotificationConfig(
                sourceAppName = "Discord",
                sourcePackage = "com.discord",
                title = "#general",
                text = "@you: Hey, can you review my PR?",
                priority = NotificationPriority.HIGH,
                category = NotificationCategory.MESSAGE,
                style = NotificationStyle.MESSAGING,
                messagingStyleEnabled = true,
                conversationTitle = "#general - Dev Server",
                isGroupConversation = true,
                messages = listOf(
                    ConversationMessage(
                        sender = "DevBot",
                        text = "New commit pushed to main branch",
                        timestamp = System.currentTimeMillis() - 300000,
                        isUser = false,
                    ),
                    ConversationMessage(
                        sender = "Mike_Dev",
                        text = "@you: Hey, can you review my PR?",
                        timestamp = System.currentTimeMillis(),
                        isUser = false,
                    ),
                ),
                replyEnabled = true,
                replyLabel = "Reply to #general",
            ),
        ),

        // ===============================================
        // EMAIL TEMPLATES (3)
        // ===============================================
        BuiltInTemplate(
            id = "email_gmail_single",
            name = "Gmail Email",
            description = "Single email with BigText style",
            category = TemplateCategory.EMAIL,
            featureChips = listOf("BigText", "Actions"),
            config = NotificationConfig(
                sourceAppName = "Gmail",
                sourcePackage = "com.google.android.gm",
                title = "Project Update - Q4 Review",
                text = "Hi team, I wanted to share the quarterly results...",
                priority = NotificationPriority.DEFAULT,
                category = NotificationCategory.EMAIL,
                style = NotificationStyle.BIG_TEXT,
                bigText = """Hi team,

I wanted to share the quarterly results from our recent project. We've exceeded our targets by 15% and received great feedback from stakeholders.

Key highlights:
- Revenue increased by 23%
- Customer satisfaction score: 4.8/5
- New features launched: 12

Let's discuss next steps in our meeting tomorrow.

Best regards,
Jennifer""",
                actions = listOf(
                    NotificationAction(
                        icon = ActionIcon.REPLY,
                        label = "Reply",
                        actionType = ActionType.OPEN_APP,
                    ),
                    NotificationAction(
                        icon = ActionIcon.ARCHIVE,
                        label = "Archive",
                        actionType = ActionType.DISMISS,
                    ),
                ),
            ),
        ),

        BuiltInTemplate(
            id = "email_gmail_inbox",
            name = "Gmail Inbox Summary",
            description = "Multiple emails with InboxStyle",
            category = TemplateCategory.EMAIL,
            featureChips = listOf("InboxStyle", "Summary"),
            config = NotificationConfig(
                sourceAppName = "Gmail",
                sourcePackage = "com.google.android.gm",
                title = "5 new emails",
                text = "John Smith, Sarah Lee, and 3 others",
                priority = NotificationPriority.DEFAULT,
                category = NotificationCategory.EMAIL,
                style = NotificationStyle.INBOX,
                inboxLines = listOf(
                    "John Smith - Meeting rescheduled to 3pm",
                    "Sarah Lee - RE: Budget approval needed",
                    "Mike Johnson - Weekly report attached",
                    "HR Team - Holiday schedule reminder",
                    "Newsletter - Your weekly digest is ready",
                ),
                badgeCount = 5,
            ),
        ),

        BuiltInTemplate(
            id = "email_outlook_meeting",
            name = "Outlook Meeting Invite",
            description = "Meeting invitation with accept/decline",
            category = TemplateCategory.EMAIL,
            featureChips = listOf("BigText", "Actions", "Calendar"),
            config = NotificationConfig(
                sourceAppName = "Outlook",
                sourcePackage = "com.microsoft.office.outlook",
                title = "Meeting: Sprint Planning",
                text = "Tomorrow 2:00 PM - 3:00 PM",
                priority = NotificationPriority.HIGH,
                category = NotificationCategory.EVENT,
                style = NotificationStyle.BIG_TEXT,
                bigText = """Sprint Planning Meeting

Date: Tomorrow, 2:00 PM - 3:00 PM
Location: Conference Room B / Teams Meeting
Organizer: David Wilson

Agenda:
1. Review completed stories
2. Discuss blockers
3. Plan next sprint

Please respond to confirm your attendance.""",
                actions = listOf(
                    NotificationAction(
                        icon = ActionIcon.CHECK,
                        label = "Accept",
                        actionType = ActionType.DISMISS,
                    ),
                    NotificationAction(
                        icon = ActionIcon.DELETE,
                        label = "Decline",
                        actionType = ActionType.DISMISS,
                    ),
                ),
            ),
        ),

        // ===============================================
        // SOCIAL TEMPLATES (4)
        // ===============================================
        BuiltInTemplate(
            id = "social_instagram_like",
            name = "Instagram Like",
            description = "Like notification from Instagram",
            category = TemplateCategory.SOCIAL,
            featureChips = listOf("Default", "Badge"),
            config = NotificationConfig(
                sourceAppName = "Instagram",
                sourcePackage = "com.instagram.android",
                title = "photo_enthusiast liked your photo",
                text = "and 24 others liked your photo from yesterday",
                priority = NotificationPriority.DEFAULT,
                category = NotificationCategory.SOCIAL,
                badgeCount = 25,
            ),
        ),

        BuiltInTemplate(
            id = "social_instagram_comment",
            name = "Instagram Comment",
            description = "Comment notification with reply option",
            category = TemplateCategory.SOCIAL,
            featureChips = listOf("BigText", "Reply"),
            config = NotificationConfig(
                sourceAppName = "Instagram",
                sourcePackage = "com.instagram.android",
                title = "travel_adventures commented",
                text = "This is absolutely stunning! Where was this taken?",
                priority = NotificationPriority.DEFAULT,
                category = NotificationCategory.SOCIAL,
                style = NotificationStyle.BIG_TEXT,
                bigText = "travel_adventures commented on your post: \"This is absolutely stunning! Where was this taken? The colors are incredible. Would love to visit someday!\"",
                replyEnabled = true,
                replyLabel = "Reply to comment",
            ),
        ),

        BuiltInTemplate(
            id = "social_twitter_mention",
            name = "X (Twitter) Mention",
            description = "Mention notification from X",
            category = TemplateCategory.SOCIAL,
            featureChips = listOf("Default", "Actions"),
            config = NotificationConfig(
                sourceAppName = "X",
                sourcePackage = "com.twitter.android",
                title = "@tech_news mentioned you",
                text = "Great thread on AI development! @you thoughts?",
                priority = NotificationPriority.DEFAULT,
                category = NotificationCategory.SOCIAL,
                actions = listOf(
                    NotificationAction(
                        icon = ActionIcon.REPLY,
                        label = "Reply",
                        actionType = ActionType.OPEN_APP,
                    ),
                    NotificationAction(
                        icon = ActionIcon.STAR,
                        label = "Like",
                        actionType = ActionType.DISMISS,
                    ),
                ),
            ),
        ),

        BuiltInTemplate(
            id = "social_facebook_friend",
            name = "Facebook Friend Request",
            description = "Friend request with accept/ignore",
            category = TemplateCategory.SOCIAL,
            featureChips = listOf("Default", "Actions"),
            config = NotificationConfig(
                sourceAppName = "Facebook",
                sourcePackage = "com.facebook.katana",
                title = "New friend request",
                text = "Emily Wilson sent you a friend request",
                priority = NotificationPriority.DEFAULT,
                category = NotificationCategory.SOCIAL,
                actions = listOf(
                    NotificationAction(
                        icon = ActionIcon.CHECK,
                        label = "Accept",
                        actionType = ActionType.DISMISS,
                    ),
                    NotificationAction(
                        icon = ActionIcon.DELETE,
                        label = "Ignore",
                        actionType = ActionType.DISMISS,
                    ),
                ),
            ),
        ),

        // ===============================================
        // SYSTEM TEMPLATES (4)
        // ===============================================
        BuiltInTemplate(
            id = "system_low_battery",
            name = "Low Battery Warning",
            description = "Battery at 15% warning",
            category = TemplateCategory.SYSTEM,
            featureChips = listOf("High Priority", "Ongoing"),
            config = NotificationConfig(
                sourceAppName = "System",
                sourcePackage = "android",
                title = "Battery Low",
                text = "15% remaining. Connect your charger.",
                priority = NotificationPriority.HIGH,
                category = NotificationCategory.SYSTEM,
                ongoing = true,
                autoCancel = false,
                actions = listOf(
                    NotificationAction(
                        icon = ActionIcon.CHECK,
                        label = "Battery Saver",
                        actionType = ActionType.OPEN_APP,
                    ),
                ),
            ),
        ),

        BuiltInTemplate(
            id = "system_download_complete",
            name = "Download Complete",
            description = "File download completed notification",
            category = TemplateCategory.SYSTEM,
            featureChips = listOf("Default", "Actions"),
            config = NotificationConfig(
                sourceAppName = "Downloads",
                sourcePackage = "com.android.providers.downloads",
                title = "Download complete",
                text = "project-files.zip (125 MB)",
                priority = NotificationPriority.DEFAULT,
                category = NotificationCategory.STATUS,
                actions = listOf(
                    NotificationAction(
                        icon = ActionIcon.CHECK,
                        label = "Open",
                        actionType = ActionType.OPEN_APP,
                    ),
                    NotificationAction(
                        icon = ActionIcon.SHARE,
                        label = "Share",
                        actionType = ActionType.OPEN_APP,
                    ),
                ),
            ),
        ),

        BuiltInTemplate(
            id = "system_app_update",
            name = "App Update Available",
            description = "Play Store update notification",
            category = TemplateCategory.SYSTEM,
            featureChips = listOf("Default", "Actions"),
            config = NotificationConfig(
                sourceAppName = "Play Store",
                sourcePackage = "com.android.vending",
                title = "Updates available",
                text = "3 apps can be updated",
                priority = NotificationPriority.LOW,
                category = NotificationCategory.RECOMMENDATION,
                actions = listOf(
                    NotificationAction(
                        icon = ActionIcon.DOWNLOAD,
                        label = "Update All",
                        actionType = ActionType.OPEN_APP,
                    ),
                ),
                badgeCount = 3,
            ),
        ),

        BuiltInTemplate(
            id = "system_storage_full",
            name = "Storage Almost Full",
            description = "Low storage warning notification",
            category = TemplateCategory.SYSTEM,
            featureChips = listOf("High Priority", "BigText"),
            config = NotificationConfig(
                sourceAppName = "System",
                sourcePackage = "android",
                title = "Storage almost full",
                text = "Less than 1 GB available. Free up space.",
                priority = NotificationPriority.HIGH,
                category = NotificationCategory.SYSTEM,
                style = NotificationStyle.BIG_TEXT,
                bigText = "Your device storage is almost full with less than 1 GB available. Some apps may not work properly. Free up space by removing unused apps, clearing cache, or moving files to cloud storage.",
                actions = listOf(
                    NotificationAction(
                        icon = ActionIcon.CHECK,
                        label = "Manage Storage",
                        actionType = ActionType.OPEN_APP,
                    ),
                ),
            ),
        ),

        // ===============================================
        // MEDIA TEMPLATES (3)
        // ===============================================
        BuiltInTemplate(
            id = "media_spotify_playing",
            name = "Spotify Now Playing",
            description = "Media notification with controls",
            category = TemplateCategory.MEDIA,
            featureChips = listOf("MediaStyle", "Controls", "Ongoing"),
            config = NotificationConfig(
                sourceAppName = "Spotify",
                sourcePackage = "com.spotify.music",
                title = "Bohemian Rhapsody",
                text = "Queen - A Night at the Opera",
                priority = NotificationPriority.LOW,
                category = NotificationCategory.TRANSPORT,
                style = NotificationStyle.MEDIA,
                ongoing = true,
                autoCancel = false,
            ),
        ),

        BuiltInTemplate(
            id = "media_youtube_upload",
            name = "YouTube Upload Complete",
            description = "Video upload finished notification",
            category = TemplateCategory.MEDIA,
            featureChips = listOf("Default", "Actions"),
            config = NotificationConfig(
                sourceAppName = "YouTube",
                sourcePackage = "com.google.android.youtube",
                title = "Upload complete",
                text = "\"My Vacation Highlights\" is now public",
                priority = NotificationPriority.DEFAULT,
                category = NotificationCategory.STATUS,
                actions = listOf(
                    NotificationAction(
                        icon = ActionIcon.CHECK,
                        label = "View",
                        actionType = ActionType.OPEN_APP,
                    ),
                    NotificationAction(
                        icon = ActionIcon.SHARE,
                        label = "Share",
                        actionType = ActionType.OPEN_APP,
                    ),
                ),
            ),
        ),

        BuiltInTemplate(
            id = "media_podcast_episode",
            name = "New Podcast Episode",
            description = "Podcast episode available notification",
            category = TemplateCategory.MEDIA,
            featureChips = listOf("BigText", "Actions"),
            config = NotificationConfig(
                sourceAppName = "Pocket Casts",
                sourcePackage = "au.com.shiftyjelly.pocketcasts",
                title = "New episode available",
                text = "The Daily - What's Next for AI",
                priority = NotificationPriority.DEFAULT,
                category = NotificationCategory.RECOMMENDATION,
                style = NotificationStyle.BIG_TEXT,
                bigText = "The Daily - What's Next for AI\n\nIn today's episode, we explore the latest developments in artificial intelligence and what they mean for the future of work, creativity, and society. 32 minutes.",
                actions = listOf(
                    NotificationAction(
                        icon = ActionIcon.CHECK,
                        label = "Play",
                        actionType = ActionType.OPEN_APP,
                    ),
                    NotificationAction(
                        icon = ActionIcon.DOWNLOAD,
                        label = "Download",
                        actionType = ActionType.DISMISS,
                    ),
                ),
            ),
        ),

        // ===============================================
        // PRODUCTIVITY TEMPLATES (4)
        // ===============================================
        BuiltInTemplate(
            id = "productivity_calendar_reminder",
            name = "Calendar Reminder",
            description = "Meeting starting in 15 minutes",
            category = TemplateCategory.PRODUCTIVITY,
            featureChips = listOf("High Priority", "Actions"),
            config = NotificationConfig(
                sourceAppName = "Calendar",
                sourcePackage = "com.google.android.calendar",
                title = "Team Standup in 15 min",
                text = "9:00 AM - 9:15 AM - Video call",
                priority = NotificationPriority.HIGH,
                category = NotificationCategory.REMINDER,
                actions = listOf(
                    NotificationAction(
                        icon = ActionIcon.CHECK,
                        label = "Join",
                        actionType = ActionType.OPEN_APP,
                    ),
                    NotificationAction(
                        icon = ActionIcon.DELETE,
                        label = "Snooze",
                        actionType = ActionType.DISMISS,
                    ),
                ),
            ),
        ),

        BuiltInTemplate(
            id = "productivity_slack_mention",
            name = "Slack Channel Mention",
            description = "Slack mention with reply",
            category = TemplateCategory.PRODUCTIVITY,
            featureChips = listOf("MessagingStyle", "Reply"),
            config = NotificationConfig(
                sourceAppName = "Slack",
                sourcePackage = "com.Slack",
                title = "#engineering",
                text = "@channel: Deployment starting in 30 minutes",
                priority = NotificationPriority.HIGH,
                category = NotificationCategory.MESSAGE,
                style = NotificationStyle.MESSAGING,
                messagingStyleEnabled = true,
                conversationTitle = "#engineering - ACME Inc",
                isGroupConversation = true,
                messages = listOf(
                    ConversationMessage(
                        sender = "DevOps Bot",
                        text = "@channel: Deployment starting in 30 minutes. Please save your work.",
                        timestamp = System.currentTimeMillis(),
                        isUser = false,
                    ),
                ),
                replyEnabled = true,
                replyLabel = "Reply to #engineering",
            ),
        ),

        BuiltInTemplate(
            id = "productivity_teams_meeting",
            name = "Teams Meeting Starting",
            description = "Microsoft Teams meeting notification",
            category = TemplateCategory.PRODUCTIVITY,
            featureChips = listOf("High Priority", "Actions"),
            config = NotificationConfig(
                sourceAppName = "Teams",
                sourcePackage = "com.microsoft.teams",
                title = "Project Review - Starting now",
                text = "Tap to join the meeting",
                priority = NotificationPriority.HIGH,
                category = NotificationCategory.EVENT,
                actions = listOf(
                    NotificationAction(
                        icon = ActionIcon.CHECK,
                        label = "Join",
                        actionType = ActionType.OPEN_APP,
                    ),
                    NotificationAction(
                        icon = ActionIcon.DELETE,
                        label = "Decline",
                        actionType = ActionType.DISMISS,
                    ),
                ),
            ),
        ),

        BuiltInTemplate(
            id = "productivity_todoist_task",
            name = "Todoist Task Due",
            description = "Task due reminder notification",
            category = TemplateCategory.PRODUCTIVITY,
            featureChips = listOf("Default", "Actions"),
            config = NotificationConfig(
                sourceAppName = "Todoist",
                sourcePackage = "com.todoist",
                title = "Task due today",
                text = "Review pull request #1234",
                priority = NotificationPriority.DEFAULT,
                category = NotificationCategory.REMINDER,
                actions = listOf(
                    NotificationAction(
                        icon = ActionIcon.CHECK,
                        label = "Complete",
                        actionType = ActionType.DISMISS,
                    ),
                    NotificationAction(
                        icon = ActionIcon.FORWARD,
                        label = "Postpone",
                        actionType = ActionType.DISMISS,
                    ),
                ),
            ),
        ),

        // ===============================================
        // ALERTS TEMPLATES (3)
        // ===============================================
        BuiltInTemplate(
            id = "alerts_bank_transaction",
            name = "Bank Transaction",
            description = "Bank transaction alert notification",
            category = TemplateCategory.ALERTS,
            featureChips = listOf("High Priority", "BigText"),
            config = NotificationConfig(
                sourceAppName = "Chase",
                sourcePackage = "com.chase.sig.android",
                title = "Transaction Alert",
                text = "Purchase of \$42.50 at Starbucks",
                priority = NotificationPriority.HIGH,
                category = NotificationCategory.STATUS,
                style = NotificationStyle.BIG_TEXT,
                bigText = "A purchase of \$42.50 was made at Starbucks on your card ending in 4523.\n\nDate: Today, 3:45 PM\nAvailable Balance: \$1,234.56\n\nIf you didn't make this purchase, please contact us immediately.",
            ),
        ),

        BuiltInTemplate(
            id = "alerts_otp_code",
            name = "OTP / Verification Code",
            description = "One-time password with copy action",
            category = TemplateCategory.ALERTS,
            featureChips = listOf("High Priority", "Copy", "Timeout"),
            config = NotificationConfig(
                sourceAppName = "Messages",
                sourcePackage = "com.google.android.apps.messaging",
                title = "Verification code",
                text = "Your verification code is 847291",
                priority = NotificationPriority.HIGH,
                category = NotificationCategory.MESSAGE,
                timeoutMs = 300000, // 5 minutes
                actions = listOf(
                    NotificationAction(
                        icon = ActionIcon.COPY,
                        label = "Copy Code",
                        actionType = ActionType.DISMISS,
                    ),
                ),
            ),
        ),

        BuiltInTemplate(
            id = "alerts_shipping_update",
            name = "Shipping Update",
            description = "Package delivery status notification",
            category = TemplateCategory.ALERTS,
            featureChips = listOf("Default", "BigText"),
            config = NotificationConfig(
                sourceAppName = "Amazon",
                sourcePackage = "com.amazon.mShop.android.shopping",
                title = "Your package is out for delivery",
                text = "Expected delivery: Today by 8 PM",
                priority = NotificationPriority.DEFAULT,
                category = NotificationCategory.STATUS,
                style = NotificationStyle.BIG_TEXT,
                bigText = "Your package is out for delivery!\n\nOrder: Wireless Headphones\nTracking: 1Z999AA10123456784\nExpected: Today by 8 PM\n\nYou can track your delivery in real-time on the Amazon app.",
                actions = listOf(
                    NotificationAction(
                        icon = ActionIcon.CHECK,
                        label = "Track",
                        actionType = ActionType.OPEN_APP,
                    ),
                ),
            ),
        ),
    )
}

/**
 * Categories for built-in templates.
 */
enum class TemplateCategory(val displayName: String) {
    MESSAGING("Messaging"),
    EMAIL("Email"),
    SOCIAL("Social"),
    SYSTEM("System"),
    MEDIA("Media"),
    PRODUCTIVITY("Productivity"),
    ALERTS("Alerts"),
}

/**
 * A built-in notification template.
 *
 * @property id Unique identifier for the template.
 * @property name Display name for the template.
 * @property description Brief description of the template.
 * @property category Category the template belongs to.
 * @property featureChips List of feature tags to display (e.g., "MessagingStyle", "Reply").
 * @property config The notification configuration.
 */
data class BuiltInTemplate(
    val id: String,
    val name: String,
    val description: String,
    val category: TemplateCategory,
    val featureChips: List<String>,
    val config: NotificationConfig,
)
