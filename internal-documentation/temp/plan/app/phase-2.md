# Phase 2: Data Layer (Room Database & Models)

**Duration Estimate:** 90 minutes
**Requirements:** FR-D3-005, FR-C4-002, FR-C4-003, FR-D3-004

## Objective
Create complete data layer with Room database, data models, and repositories.

## Tasks

### Task 2.1: Create Notification Configuration Model
**File:** `app/src/main/kotlin/com/notificationlab/data/model/NotificationConfig.kt`
```kotlin
data class NotificationConfig(
    val id: Long = 0,
    val sourcePackage: String = "",
    val sourceAppName: String = "Self",
    val title: String = "",
    val text: String = "",
    val priority: NotificationPriority = NotificationPriority.DEFAULT,
    val category: NotificationCategory = NotificationCategory.MESSAGE,
    val channelId: String = "",
    val visibility: NotificationVisibility = NotificationVisibility.PUBLIC,
    val autoCancel: Boolean = true,
    val ongoing: Boolean = false,
    val badgeCount: Int = 0,
    // Rich content
    val style: NotificationStyle = NotificationStyle.DEFAULT,
    val bigText: String? = null,
    val bigPictureUrl: String? = null,
    val inboxLines: List<String> = emptyList(),
    val largeIconUrl: String? = null,
    val accentColor: Int? = null,
    val progressMax: Int = 0,
    val progressCurrent: Int = 0,
    val progressIndeterminate: Boolean = false,
    // Actions
    val actions: List<NotificationAction> = emptyList(),
    val replyEnabled: Boolean = false,
    val replyLabel: String = "Reply",
    // Conversation
    val messagingStyleEnabled: Boolean = false,
    val conversationTitle: String = "",
    val isGroupConversation: Boolean = false,
    val messages: List<ConversationMessage> = emptyList(),
    val showTypingIndicator: Boolean = false,
    // Advanced
    val groupKey: String = "",
    val isGroupSummary: Boolean = false,
    val sortKey: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val timeoutMs: Long = 0,
    val onlyAlertOnce: Boolean = false,
    val localOnly: Boolean = false,
    val soundUri: String? = null,
    val vibrationPattern: List<Long>? = null,
    val ledColor: Int? = null
)
```

### Task 2.2: Create Supporting Enums
**File:** `app/src/main/kotlin/com/notificationlab/data/model/NotificationEnums.kt`
- NotificationPriority enum (MIN, LOW, DEFAULT, HIGH, MAX)
- NotificationCategory enum (17 categories)
- NotificationVisibility enum (PUBLIC, PRIVATE, SECRET)
- NotificationStyle enum (DEFAULT, BIG_TEXT, BIG_PICTURE, INBOX, MEDIA, MESSAGING)

### Task 2.3: Create Action and Message Models
**File:** `app/src/main/kotlin/com/notificationlab/data/model/NotificationAction.kt`
- NotificationAction data class (icon, label, actionType)
- ActionType enum (OPEN_APP, DISMISS, CUSTOM)

**File:** `app/src/main/kotlin/com/notificationlab/data/model/ConversationMessage.kt`
- ConversationMessage data class (sender, text, timestamp, isUser, avatarUrl)

### Task 2.4: Create Room Type Converters
**File:** `app/src/main/kotlin/com/notificationlab/data/database/Converters.kt`
- Convert List<String> to/from JSON
- Convert List<NotificationAction> to/from JSON
- Convert List<ConversationMessage> to/from JSON
- Convert List<Long> to/from JSON (vibration pattern)

### Task 2.5: Create History Entity
**File:** `app/src/main/kotlin/com/notificationlab/data/database/HistoryEntity.kt`
```kotlin
@Entity(tableName = "notification_history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val configJson: String,  // Serialized NotificationConfig
    val sentAt: Long,
    val wasSuccessful: Boolean,
    val errorMessage: String? = null
)
```

### Task 2.6: Create Template Entity
**File:** `app/src/main/kotlin/com/notificationlab/data/database/TemplateEntity.kt`
```kotlin
@Entity(tableName = "user_templates")
data class TemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val configJson: String,  // Serialized NotificationConfig
    val createdAt: Long,
    val updatedAt: Long
)
```

### Task 2.7: Create DAOs
**File:** `app/src/main/kotlin/com/notificationlab/data/database/HistoryDao.kt`
- Insert history entry
- Get all history (Flow)
- Delete entry by ID
- Delete all
- Delete entries older than timestamp
- Search by title/text

**File:** `app/src/main/kotlin/com/notificationlab/data/database/TemplateDao.kt`
- Insert template
- Update template
- Delete template
- Get all templates (Flow)
- Get template by ID

### Task 2.8: Create AppDatabase
**File:** `app/src/main/kotlin/com/notificationlab/data/database/AppDatabase.kt`
```kotlin
@Database(
    entities = [HistoryEntity::class, TemplateEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao
    abstract fun templateDao(): TemplateDao
}
```

### Task 2.9: Create Database Module
**File:** `app/src/main/kotlin/com/notificationlab/di/DatabaseModule.kt`
- Provide Room database
- Provide HistoryDao
- Provide TemplateDao

### Task 2.10: Create Repositories
**File:** `app/src/main/kotlin/com/notificationlab/data/repository/HistoryRepository.kt`
- getAllHistory(): Flow<List<HistoryEntry>>
- addEntry(config, success, error)
- deleteEntry(id)
- clearAll()
- cleanOldEntries(olderThanDays = 30)
- searchHistory(query)

**File:** `app/src/main/kotlin/com/notificationlab/data/repository/TemplateRepository.kt`
- getAllTemplates(): Flow<List<Template>>
- saveTemplate(name, description, config)
- updateTemplate(id, name, description, config)
- deleteTemplate(id)
- getTemplate(id)

### Task 2.11: Create Domain Models
**File:** `app/src/main/kotlin/com/notificationlab/data/model/HistoryEntry.kt`
**File:** `app/src/main/kotlin/com/notificationlab/data/model/Template.kt`
- Clean domain models used by UI

## Validation Criteria
- [ ] Database compiles and initializes
- [ ] All DAOs compile without errors
- [ ] Converters handle all complex types
- [ ] Repositories inject correctly

## Requirements Covered
| Requirement | Description | Status |
|------------|-------------|--------|
| FR-D3-005 | Room database storage | IMPLEMENTING |
| FR-C4-002 | User templates in database | IMPLEMENTING |
| FR-C4-003 | Templates persist | IMPLEMENTING |
| FR-D3-004 | Auto-cleanup 30 days | IMPLEMENTING |
