# Phase 6: Send Controls & Templates

**Duration Estimate:** 120 minutes
**Requirements:** FR-B7-001 through FR-B7-007, FR-C1-001 through FR-C4-003

## Objective
Complete send controls in Composer and build the full Templates screen with 26 pre-built templates.

## Tasks

### Task 6.1: Create Send Controls Section
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/components/SendControlsSection.kt`
```kotlin
@Composable
fun SendControlsSection(
    isLoading: Boolean,
    onSendNow: () -> Unit,
    onSendDelayed: (delaySeconds: Int) -> Unit,
    onSendMultiple: (count: Int, intervalSeconds: Int) -> Unit,
    onSaveTemplate: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
)
```
- Primary "Send Now" button (large, orange)
- Row of secondary actions: Delayed, Multiple, Save
- Reset button with confirmation

### Task 6.2: Create Delay Picker Dialog
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/components/DelayPickerDialog.kt`
```kotlin
@Composable
fun DelayPickerDialog(
    onDismiss: () -> Unit,
    onDelaySelected: (seconds: Int) -> Unit
)
```
- Options: 5s, 10s, 30s, 1m, 5m
- Custom input option

### Task 6.3: Create Multiple Send Dialog
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/components/MultipleSendDialog.kt`
```kotlin
@Composable
fun MultipleSendDialog(
    onDismiss: () -> Unit,
    onConfirm: (count: Int, intervalSeconds: Int) -> Unit
)
```
- Count input (2-100)
- Interval input (1-60 seconds)
- Preview text showing total duration

### Task 6.4: Create Save Template Dialog
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/components/SaveTemplateDialog.kt`
```kotlin
@Composable
fun SaveTemplateDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, description: String) -> Unit
)
```
- Template name field (required)
- Description field (optional)
- Save/Cancel buttons

### Task 6.5: Update ComposerViewModel with Send Logic
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/ComposerViewModel.kt`
- sendNow(): Validate, send, record history
- sendDelayed(delay): Schedule with delay
- sendMultiple(count, interval): Send in sequence
- saveAsTemplate(name, desc): Save to database
- reset(): Clear all fields with confirmation state

### Task 6.6: Create Built-in Templates Provider
**File:** `app/src/main/kotlin/com/notificationlab/data/BuiltInTemplatesProvider.kt`
```kotlin
object BuiltInTemplatesProvider {
    fun getAllTemplates(): List<BuiltInTemplate>
    fun getTemplatesByCategory(category: TemplateCategory): List<BuiltInTemplate>
}

data class BuiltInTemplate(
    val id: String,
    val name: String,
    val description: String,
    val category: TemplateCategory,
    val config: NotificationConfig,
    val featureChips: List<String>
)

enum class TemplateCategory {
    MESSAGING, EMAIL, SOCIAL, SYSTEM, MEDIA, PRODUCTIVITY, ALERTS
}
```

### Task 6.7: Define All 26 Templates
**File:** `app/src/main/kotlin/com/notificationlab/data/BuiltInTemplates.kt`
Create configurations for all 26 templates:

**Messaging (5):**
- WhatsApp single message (MessagingStyle, reply action)
- WhatsApp group message (MessagingStyle, group, multiple senders)
- WhatsApp voice call (fullscreen intent style)
- Telegram message with inline reply
- Discord mention (with channel context)

**Email (3):**
- Gmail single email (BigTextStyle)
- Gmail inbox summary (InboxStyle, 5 emails)
- Outlook meeting invite (accept/decline actions)

**Social (4):**
- Instagram like
- Instagram comment
- Twitter/X mention
- Facebook friend request (accept/ignore actions)

**System (4):**
- Low battery warning (15%)
- Download complete (open action)
- App update available (update action)
- Storage almost full

**Media (3):**
- Spotify now playing (MediaStyle with controls)
- YouTube video upload complete
- Podcast episode available

**Productivity (4):**
- Calendar reminder (15 min before)
- Slack channel mention
- Teams meeting starting (join action)
- Todoist task due

**Alerts (3):**
- Bank transaction
- OTP/Verification code (copy action)
- Shipping update

### Task 6.8: Create TemplatesViewModel
**File:** `app/src/main/kotlin/com/notificationlab/ui/templates/TemplatesViewModel.kt`
```kotlin
@HiltViewModel
class TemplatesViewModel @Inject constructor(
    private val templateRepository: TemplateRepository,
    private val notificationSender: NotificationSender,
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TemplatesUiState())
    val uiState: StateFlow<TemplatesUiState> = _uiState.asStateFlow()

    fun loadTemplates()
    fun searchTemplates(query: String)
    fun toggleCategory(category: TemplateCategory)
    fun sendTemplate(template: BuiltInTemplate)
    fun duplicateTemplate(template: BuiltInTemplate)
    fun deleteUserTemplate(templateId: Long)
}
```

### Task 6.9: Create TemplatesUiState
**File:** `app/src/main/kotlin/com/notificationlab/ui/templates/TemplatesUiState.kt`
```kotlin
data class TemplatesUiState(
    val userTemplates: List<Template> = emptyList(),
    val builtInTemplates: Map<TemplateCategory, List<BuiltInTemplate>> = emptyMap(),
    val expandedCategories: Set<TemplateCategory> = setOf(TemplateCategory.MESSAGING),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val contextMenuTemplate: Any? = null  // Template being long-pressed
)
```

### Task 6.10: Create TemplatesScreen
**File:** `app/src/main/kotlin/com/notificationlab/ui/templates/TemplatesScreen.kt`
```kotlin
@Composable
fun TemplatesScreen(
    viewModel: TemplatesViewModel = hiltViewModel(),
    onLoadTemplate: (NotificationConfig) -> Unit
)
```
- Search bar at top
- My Templates section (if user templates exist)
- Category sections (collapsible)
- Long-press context menu

### Task 6.11: Create Template Card
**File:** `app/src/main/kotlin/com/notificationlab/ui/templates/components/TemplateCard.kt`
```kotlin
@Composable
fun TemplateCard(
    template: Any,  // BuiltInTemplate or Template
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
)
```
- App icon (or placeholder for built-in)
- Template name
- Description
- Feature chips (MessagingStyle, BigText, Actions, etc.)

### Task 6.12: Create Template Context Menu
**File:** `app/src/main/kotlin/com/notificationlab/ui/templates/components/TemplateContextMenu.kt`
```kotlin
@Composable
fun TemplateContextMenu(
    template: Any,
    isUserTemplate: Boolean,
    onSendNow: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
)
```
- DropdownMenu with actions
- Delete only for user templates

### Task 6.13: Create Category Header
**File:** `app/src/main/kotlin/com/notificationlab/ui/templates/components/CategoryHeader.kt`
```kotlin
@Composable
fun CategoryHeader(
    category: TemplateCategory,
    count: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
)
```
- Category name
- Count badge
- Expand/collapse chevron

## Validation Criteria
- [ ] Send Now sends notification and shows success
- [ ] Send Delayed waits correct time
- [ ] Send Multiple sends correct count with intervals
- [ ] Save as Template saves to database
- [ ] Reset clears all fields
- [ ] All 26 templates display correctly
- [ ] Templates organized by category
- [ ] Tap template loads into composer
- [ ] Long-press shows context menu
- [ ] User templates appear in My Templates

## Requirements Covered
| Requirement | Description | Status |
|------------|-------------|--------|
| FR-B7-001 | Send Now button | IMPLEMENTING |
| FR-B7-002 | Send Delayed | IMPLEMENTING |
| FR-B7-003 | Send Multiple | IMPLEMENTING |
| FR-B7-004 | Save as Template | IMPLEMENTING |
| FR-B7-005 | Reset button | IMPLEMENTING |
| FR-B7-006 | Success feedback | IMPLEMENTING |
| FR-B7-007 | Error feedback | IMPLEMENTING |
| FR-C1-001 | Collapsible categories | IMPLEMENTING |
| FR-C1-002 | Category count badge | IMPLEMENTING |
| FR-C1-003 | Template card display | IMPLEMENTING |
| FR-C2-001 to FR-C2-026 | All 26 templates | IMPLEMENTING |
| FR-C3-001 | Tap loads template | IMPLEMENTING |
| FR-C3-002 | Long-press context menu | IMPLEMENTING |
| FR-C3-003 | Delete for user templates only | IMPLEMENTING |
| FR-C3-004 | Fields editable after load | IMPLEMENTING |
| FR-C4-001 | My Templates section | IMPLEMENTING |
| FR-C4-002 | User templates in database | IMPLEMENTING |
| FR-C4-003 | Templates persist | IMPLEMENTING |
