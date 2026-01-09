# Phase 3: Notification Sender & Main Screen

**Duration Estimate:** 75 minutes
**Requirements:** FR-A1-001 through FR-A1-005, FR-E1-001, FR-E1-002, FR-B7-001 (partial)

## Objective
Create the notification sending infrastructure and main screen with tab navigation.

## Tasks

### Task 3.1: Create NotificationSender
**File:** `app/src/main/kotlin/com/notificationlab/notification/NotificationSender.kt`
```kotlin
@Singleton
class NotificationSender @Inject constructor(
    @ApplicationContext private val context: Context,
    private val notificationManager: NotificationManager
) {
    suspend fun send(config: NotificationConfig): Result<Int>

    private fun buildNotification(config: NotificationConfig): Notification
    private fun applyStyle(builder: NotificationCompat.Builder, config: NotificationConfig)
    private fun addActions(builder: NotificationCompat.Builder, config: NotificationConfig)
    private fun applyAdvancedOptions(builder: NotificationCompat.Builder, config: NotificationConfig)
}
```
- Handle all notification styles (BigText, BigPicture, Inbox, Media, Messaging)
- Support all action types
- Handle MessagingStyle with conversation messages
- Apply all advanced options
- Return notification ID on success, error message on failure

### Task 3.2: Create Permission Handler
**File:** `app/src/main/kotlin/com/notificationlab/notification/PermissionHandler.kt`
- Check POST_NOTIFICATIONS permission (Android 13+)
- Request permission with rationale
- Handle permission result
- Provide settings deep-link for denied state

### Task 3.3: Create InstalledAppsProvider
**File:** `app/src/main/kotlin/com/notificationlab/data/InstalledAppsProvider.kt`
```kotlin
@Singleton
class InstalledAppsProvider @Inject constructor(
    private val packageManager: PackageManager
) {
    fun getInstalledApps(): List<InstalledApp>
    fun getPresetApps(): List<InstalledApp>
    fun searchApps(query: String): List<InstalledApp>
    fun getAppIcon(packageName: String): Drawable?
}
```
- Provide list of all installed apps
- Filter by preset packages (WhatsApp, Gmail, etc.)
- Search functionality
- Cache app icons

### Task 3.4: Create InstalledApp Model
**File:** `app/src/main/kotlin/com/notificationlab/data/model/InstalledApp.kt`
```kotlin
data class InstalledApp(
    val packageName: String,
    val appName: String,
    val icon: Drawable?
)
```

### Task 3.5: Create Main Screen Navigation
**File:** `app/src/main/kotlin/com/notificationlab/ui/main/MainScreen.kt`
```kotlin
@Composable
fun MainScreen(
    onNavigateToComposer: (NotificationConfig?) -> Unit
)
```
- TopAppBar with "Notification Lab" title
- TabRow with Composer, Templates, History tabs
- HorizontalPager for swipeable tabs
- State hoisting for selected tab

### Task 3.6: Create Tab Enum
**File:** `app/src/main/kotlin/com/notificationlab/ui/main/MainTab.kt`
```kotlin
enum class MainTab(val title: String, val icon: ImageVector) {
    COMPOSER("Composer", Icons.Outlined.Edit),
    TEMPLATES("Templates", Icons.Outlined.Description),
    HISTORY("History", Icons.Outlined.History)
}
```

### Task 3.7: Create Placeholder Tab Screens
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/ComposerScreen.kt`
**File:** `app/src/main/kotlin/com/notificationlab/ui/templates/TemplatesScreen.kt`
**File:** `app/src/main/kotlin/com/notificationlab/ui/history/HistoryScreen.kt`
- Placeholder composables that will be filled in later phases
- Accept required parameters for later integration

### Task 3.8: Update MainActivity
**File:** `app/src/main/kotlin/com/notificationlab/MainActivity.kt`
- Add MainScreen composable
- Handle permission requests
- Create notification channel on start

## Validation Criteria
- [ ] App shows three tabs
- [ ] Tab switching works (tap and swipe)
- [ ] Dark theme with orange accents applied
- [ ] Title bar shows "Notification Lab"
- [ ] NotificationSender compiles (full testing in later phase)

## Requirements Covered
| Requirement | Description | Status |
|------------|-------------|--------|
| FR-A1-001 | Three tabs: Composer, Templates, History | IMPLEMENTING |
| FR-A1-002 | Dark theme with orange accents | IMPLEMENTING |
| FR-A1-003 | Composer tab is default | IMPLEMENTING |
| FR-A1-004 | Tab navigation | IMPLEMENTING |
| FR-A1-005 | App title in top bar | IMPLEMENTING |
| FR-E1-001 | POST_NOTIFICATIONS permission | IMPLEMENTING |
| FR-E1-002 | Permission denied handling | IMPLEMENTING |
