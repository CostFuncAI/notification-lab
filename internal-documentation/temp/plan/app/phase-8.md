# Phase 8: Polish & Integration

**Duration Estimate:** 90 minutes
**Requirements:** FR-E1-001 through FR-E1-003, final integration, testing

## Objective
Complete permission handling, final UI polish, integration testing, and cleanup.

## Tasks

### Task 8.1: Complete Permission Handling
**File:** `app/src/main/kotlin/com/notificationlab/notification/PermissionHandler.kt`
```kotlin
class PermissionHandler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun hasNotificationPermission(): Boolean
    fun shouldShowRationale(activity: Activity): Boolean
    fun openNotificationSettings(activity: Activity)
}
```

### Task 8.2: Create Permission Request UI
**File:** `app/src/main/kotlin/com/notificationlab/ui/components/PermissionRequestCard.kt`
```kotlin
@Composable
fun PermissionRequestCard(
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    isPermanentlyDenied: Boolean,
    modifier: Modifier = Modifier
)
```
- Explanation of why permission is needed
- Request button or Settings link
- Dismissible card

### Task 8.3: Integrate Permission in Composer
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/ComposerScreen.kt`
- Check permission before send
- Show permission request if needed
- Remember denial state

### Task 8.4: Add Error Handling UI
**File:** `app/src/main/kotlin/com/notificationlab/ui/components/ErrorSnackbar.kt`
```kotlin
@Composable
fun ErrorSnackbar(
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: () -> Unit
)
```

### Task 8.5: Add Success Snackbar
**File:** `app/src/main/kotlin/com/notificationlab/ui/components/SuccessSnackbar.kt`
```kotlin
@Composable
fun SuccessSnackbar(
    message: String,
    onDismiss: () -> Unit
)
```

### Task 8.6: Add Loading Indicator to Send Button
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/components/SendButton.kt`
```kotlin
@Composable
fun SendButton(
    isLoading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
)
```
- Show CircularProgressIndicator when loading
- Disable during send

### Task 8.7: Implement Analytics Events (Optional Local Logging)
**File:** `app/src/main/kotlin/com/notificationlab/analytics/AnalyticsLogger.kt`
```kotlin
@Singleton
class AnalyticsLogger @Inject constructor() {
    fun logAppOpened(launchCount: Int)
    fun logNotificationSent(params: NotificationSentParams)
    fun logNotificationSendFailed(errorType: String, errorMessage: String?)
    fun logTemplateUsed(templateId: String, category: String, isBuiltin: Boolean, action: String)
    fun logTemplateSaved(name: String, style: String, hasActions: Boolean)
    fun logHistoryAction(action: String, entryAgeHours: Int?)
    fun logSectionExpanded(section: String)
    fun logTabChanged(fromTab: String, toTab: String)
}
```
- Simple logcat logging for development
- Can be replaced with real analytics later

### Task 8.8: Add Keyboard Handling
**File:** Various composables
- Hide keyboard on send
- Next button on keyboard for field navigation
- Done button on last field

### Task 8.9: Add Scroll Behavior
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/ComposerScreen.kt`
- Scroll to newly expanded section
- Keep send button visible

### Task 8.10: Add Content Descriptions for Accessibility
**File:** Various composables
- Add contentDescription to all icons
- Add semantics for screen readers
- Ensure touch targets are 48dp minimum

### Task 8.11: Final Integration Testing
Run through all flows:
1. Open app → Composer tab shown
2. Fill basic properties → Send Now → Success snackbar
3. Navigate to Templates → Load template → Edit and send
4. Navigate to History → See entry → Resend → Edit & Resend
5. Clear history
6. Save custom template → See in My Templates
7. Test all 26 built-in templates send correctly
8. Test permission denied flow

### Task 8.12: Code Cleanup
- Remove unused imports
- Format with spotless
- Verify no hardcoded strings (use resources)
- Check for memory leaks (no Context in ViewModels)

### Task 8.13: Update String Resources
**File:** `app/src/main/res/values/strings.xml`
Add all user-facing strings:
- Tab labels
- Section headers
- Button labels
- Error messages
- Snackbar messages
- Dialog content
- Accessibility descriptions

### Task 8.14: Final Build Verification
```bash
./gradlew assembleDebug
./gradlew test
./gradlew spotlessCheck
```

## Validation Criteria
- [ ] Permission request works on Android 13+
- [ ] Permission denied shows settings link
- [ ] All snackbars display correctly
- [ ] All flows work end-to-end
- [ ] No hardcoded strings
- [ ] Accessibility requirements met
- [ ] Build succeeds
- [ ] All tests pass
- [ ] Code formatted

## Requirements Covered
| Requirement | Description | Status |
|------------|-------------|--------|
| FR-E1-001 | POST_NOTIFICATIONS permission | IMPLEMENTING |
| FR-E1-002 | Permission denied handling | IMPLEMENTING |
| FR-E1-003 | QUERY_ALL_PACKAGES permission | ALREADY_DONE (manifest) |

## Final Summary

After Phase 8, all 105 requirements should be IMPLEMENTED:

| Category | Count | Status |
|----------|-------|--------|
| FR-A (App Structure) | 5 | ✅ |
| FR-B1 (App Selection) | 6 | ✅ |
| FR-B2 (Basic Properties) | 9 | ✅ |
| FR-B3 (Rich Content) | 7 | ✅ |
| FR-B4 (Actions) | 7 | ✅ |
| FR-B5 (Conversation) | 7 | ✅ |
| FR-B6 (Advanced) | 10 | ✅ |
| FR-B7 (Send Controls) | 7 | ✅ |
| FR-C1 (Template Categories) | 3 | ✅ |
| FR-C2 (Built-in Templates) | 26 | ✅ |
| FR-C3 (Template Actions) | 4 | ✅ |
| FR-C4 (User Templates) | 3 | ✅ |
| FR-D1 (History Display) | 4 | ✅ |
| FR-D2 (History Details) | 4 | ✅ |
| FR-D3 (History Management) | 5 | ✅ |
| FR-E1 (Permissions) | 3 | ✅ |
| FR-E2 (Notification Channel) | 3 | ✅ |
| **TOTAL** | **105** | ✅ |
