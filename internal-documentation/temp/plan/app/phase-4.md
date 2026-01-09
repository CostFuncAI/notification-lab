# Phase 4: Composer UI - Basic Properties

**Duration Estimate:** 120 minutes
**Requirements:** FR-B1-001 through FR-B2-009

## Objective
Build the Composer screen with app selector and basic notification properties.

## Tasks

### Task 4.1: Create ComposerViewModel
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/ComposerViewModel.kt`
```kotlin
@HiltViewModel
class ComposerViewModel @Inject constructor(
    private val notificationSender: NotificationSender,
    private val historyRepository: HistoryRepository,
    private val templateRepository: TemplateRepository,
    private val installedAppsProvider: InstalledAppsProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(ComposerUiState())
    val uiState: StateFlow<ComposerUiState> = _uiState.asStateFlow()

    // App selection
    fun selectApp(app: InstalledApp)
    fun searchApps(query: String)
    fun loadInstalledApps()

    // Basic properties
    fun updateTitle(title: String)
    fun updateText(text: String)
    fun updatePriority(priority: NotificationPriority)
    fun updateCategory(category: NotificationCategory)
    fun updateChannelId(channelId: String)
    fun updateVisibility(visibility: NotificationVisibility)
    fun updateAutoCancel(autoCancel: Boolean)
    fun updateOngoing(ongoing: Boolean)
    fun updateBadgeCount(count: Int)

    // Actions
    fun sendNotification()
    fun reset()
    fun loadTemplate(config: NotificationConfig)
}
```

### Task 4.2: Create ComposerUiState
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/ComposerUiState.kt`
```kotlin
data class ComposerUiState(
    val config: NotificationConfig = NotificationConfig(),
    val installedApps: List<InstalledApp> = emptyList(),
    val filteredApps: List<InstalledApp> = emptyList(),
    val presetApps: List<InstalledApp> = emptyList(),
    val appSearchQuery: String = "",
    val isLoading: Boolean = false,
    val sendResult: SendResult? = null,
    val validationErrors: ValidationErrors = ValidationErrors()
)

data class ValidationErrors(
    val titleError: String? = null,
    val textError: String? = null
)

sealed class SendResult {
    data class Success(val notificationId: Int) : SendResult()
    data class Error(val message: String) : SendResult()
}
```

### Task 4.3: Create App Selector Card
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/components/AppSelectorCard.kt`
```kotlin
@Composable
fun AppSelectorCard(
    selectedApp: InstalledApp?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
)
```
- Display selected app icon and name
- Show package name in monospace
- Dropdown indicator
- Default to "Self (Notification Lab)"

### Task 4.4: Create App Selector Bottom Sheet
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/components/AppSelectorBottomSheet.kt`
```kotlin
@Composable
fun AppSelectorBottomSheet(
    presetApps: List<InstalledApp>,
    allApps: List<InstalledApp>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onAppSelected: (InstalledApp) -> Unit,
    onDismiss: () -> Unit
)
```
- Search field at top
- "Self" option always first
- Presets section in 2-column grid
- All Apps section as alphabetical list
- Dim unavailable preset apps (not installed)

### Task 4.5: Create Basic Properties Section
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/components/BasicPropertiesSection.kt`
```kotlin
@Composable
fun BasicPropertiesSection(
    config: NotificationConfig,
    validationErrors: ValidationErrors,
    onTitleChange: (String) -> Unit,
    onTextChange: (String) -> Unit,
    onPriorityChange: (NotificationPriority) -> Unit,
    onCategoryChange: (NotificationCategory) -> Unit,
    onChannelIdChange: (String) -> Unit,
    onVisibilityChange: (NotificationVisibility) -> Unit,
    onAutoCancelChange: (Boolean) -> Unit,
    onOngoingChange: (Boolean) -> Unit,
    onBadgeCountChange: (Int) -> Unit,
    modifier: Modifier = Modifier
)
```

### Task 4.6: Create Dropdown Components
**File:** `app/src/main/kotlin/com/notificationlab/ui/components/LabeledDropdown.kt`
```kotlin
@Composable
fun <T> LabeledDropdown(
    label: String,
    selectedValue: T,
    options: List<T>,
    onValueChange: (T) -> Unit,
    valueLabel: (T) -> String,
    modifier: Modifier = Modifier
)
```

### Task 4.7: Create Toggle Row Component
**File:** `app/src/main/kotlin/com/notificationlab/ui/components/LabeledSwitch.kt`
```kotlin
@Composable
fun LabeledSwitch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
)
```

### Task 4.8: Create Number Input Component
**File:** `app/src/main/kotlin/com/notificationlab/ui/components/NumberInput.kt`
```kotlin
@Composable
fun NumberInput(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    minValue: Int = 0,
    maxValue: Int = Int.MAX_VALUE,
    modifier: Modifier = Modifier
)
```

### Task 4.9: Update ComposerScreen
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/ComposerScreen.kt`
- Integrate AppSelectorCard
- Integrate BasicPropertiesSection
- Add placeholder expandable sections (Rich Content, Actions, etc.)
- Add Send Now button at bottom
- Handle bottom sheet state

### Task 4.10: Create Expandable Section Component
**File:** `app/src/main/kotlin/com/notificationlab/ui/components/ExpandableSection.kt`
```kotlin
@Composable
fun ExpandableSection(
    title: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    content: @Composable () -> Unit
)
```
- Header with chevron animation
- Smooth expand/collapse animation
- Consistent styling with theme

## Validation Criteria
- [ ] App selector bottom sheet opens and closes
- [ ] Apps list loads with presets and all apps
- [ ] Search filters apps correctly
- [ ] Selected app shows in composer
- [ ] All basic property fields render correctly
- [ ] Dropdowns work for Priority, Category, Visibility
- [ ] Toggles work for Auto Cancel, Ongoing
- [ ] Badge count accepts 0-999

## Requirements Covered
| Requirement | Description | Status |
|------------|-------------|--------|
| FR-B1-001 | App selection bottom sheet | IMPLEMENTING |
| FR-B1-002 | 10 preset apps | IMPLEMENTING |
| FR-B1-003 | All apps list | IMPLEMENTING |
| FR-B1-004 | App search/filter | IMPLEMENTING |
| FR-B1-005 | Selected app display | IMPLEMENTING |
| FR-B1-006 | Default "Self" selection | IMPLEMENTING |
| FR-B2-001 | Title text field | IMPLEMENTING |
| FR-B2-002 | Content text field | IMPLEMENTING |
| FR-B2-003 | Priority dropdown | IMPLEMENTING |
| FR-B2-004 | Category dropdown | IMPLEMENTING |
| FR-B2-005 | Channel ID field | IMPLEMENTING |
| FR-B2-006 | Visibility dropdown | IMPLEMENTING |
| FR-B2-007 | Auto Cancel toggle | IMPLEMENTING |
| FR-B2-008 | Ongoing toggle | IMPLEMENTING |
| FR-B2-009 | Badge count input | IMPLEMENTING |
