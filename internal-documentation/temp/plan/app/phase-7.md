# Phase 7: History Screen

**Duration Estimate:** 75 minutes
**Requirements:** FR-D1-001 through FR-D3-005

## Objective
Build the complete History screen with list display, details, and management features.

## Tasks

### Task 7.1: Create HistoryViewModel
**File:** `app/src/main/kotlin/com/notificationlab/ui/history/HistoryViewModel.kt`
```kotlin
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val notificationSender: NotificationSender
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        loadHistory()
        cleanOldEntries()
    }

    fun searchHistory(query: String)
    fun deleteEntry(id: Long)
    fun clearAll()
    fun resend(entry: HistoryEntry)
    fun showDetails(entry: HistoryEntry)
    fun hideDetails()

    private fun loadHistory()
    private fun cleanOldEntries()
}
```

### Task 7.2: Create HistoryUiState
**File:** `app/src/main/kotlin/com/notificationlab/ui/history/HistoryUiState.kt`
```kotlin
data class HistoryUiState(
    val entries: List<HistoryEntry> = emptyList(),
    val groupedEntries: Map<String, List<HistoryEntry>> = emptyMap(),  // "Today", "Yesterday", dates
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val selectedEntry: HistoryEntry? = null,
    val showClearConfirmation: Boolean = false,
    val resendResult: SendResult? = null
)
```

### Task 7.3: Create History Entry Item
**File:** `app/src/main/kotlin/com/notificationlab/ui/history/components/HistoryEntryItem.kt`
```kotlin
@Composable
fun HistoryEntryItem(
    entry: HistoryEntry,
    onClick: () -> Unit,
    onSwipeToDelete: () -> Unit,
    modifier: Modifier = Modifier
)
```
- SwipeToDismiss for delete
- App icon
- Title (truncated)
- Text preview (truncated)
- Relative timestamp ("2 min ago", "Yesterday 3:45 PM")
- Style chip (Default, BigText, Messaging, etc.)
- Error indicator if send failed

### Task 7.4: Create Relative Time Formatter
**File:** `app/src/main/kotlin/com/notificationlab/util/RelativeTimeFormatter.kt`
```kotlin
object RelativeTimeFormatter {
    fun format(timestamp: Long): String
    fun getGroupLabel(timestamp: Long): String  // "Today", "Yesterday", "Jan 5"
}
```
- "Just now" for < 1 min
- "X min ago" for < 60 min
- "X hours ago" for same day
- "Yesterday X:XX PM" for yesterday
- "Mon Jan 5 X:XX PM" for older

### Task 7.5: Create History Screen
**File:** `app/src/main/kotlin/com/notificationlab/ui/history/HistoryScreen.kt`
```kotlin
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel = hiltViewModel(),
    onEditAndResend: (NotificationConfig) -> Unit
)
```
- Search bar
- Clear All button in top bar
- Grouped LazyColumn (Today, Yesterday, etc.)
- Empty state when no history
- SwipeToDismiss for each item

### Task 7.6: Create History Detail Bottom Sheet
**File:** `app/src/main/kotlin/com/notificationlab/ui/history/components/HistoryDetailSheet.kt`
```kotlin
@Composable
fun HistoryDetailSheet(
    entry: HistoryEntry,
    onResend: () -> Unit,
    onEditAndResend: () -> Unit,
    onDismiss: () -> Unit
)
```
- App icon and name
- Full notification config display:
  - Title, Text
  - Priority, Category, Visibility
  - Style used
  - Actions configured
  - Sent timestamp (absolute)
  - Success/Error status
- Two action buttons: Resend, Edit & Resend

### Task 7.7: Create Clear All Confirmation Dialog
**File:** `app/src/main/kotlin/com/notificationlab/ui/history/components/ClearHistoryDialog.kt`
```kotlin
@Composable
fun ClearHistoryDialog(
    entryCount: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
)
```
- Warning icon
- Message: "Clear all X history entries?"
- Destructive confirm button
- Cancel button

### Task 7.8: Create History Empty State
**File:** `app/src/main/kotlin/com/notificationlab/ui/history/components/HistoryEmptyState.kt`
```kotlin
@Composable
fun HistoryEmptyState(modifier: Modifier = Modifier)
```
- Illustration or icon
- "No notifications sent yet"
- Suggestion text

### Task 7.9: Create Group Header
**File:** `app/src/main/kotlin/com/notificationlab/ui/history/components/DateGroupHeader.kt`
```kotlin
@Composable
fun DateGroupHeader(
    label: String,
    modifier: Modifier = Modifier
)
```
- Sticky header style
- Date label (Today, Yesterday, Jan 5, etc.)

### Task 7.10: Add Style Chip Component
**File:** `app/src/main/kotlin/com/notificationlab/ui/components/StyleChip.kt`
```kotlin
@Composable
fun StyleChip(
    style: NotificationStyle,
    modifier: Modifier = Modifier
)
```
- Small chip with style name
- Color-coded by style type

### Task 7.11: Wire Up History with Main Navigation
**File:** `app/src/main/kotlin/com/notificationlab/ui/main/MainScreen.kt`
- Pass onEditAndResend callback to HistoryScreen
- Navigate to Composer tab with pre-filled config

## Validation Criteria
- [ ] History list displays all sent notifications
- [ ] Entries sorted newest first
- [ ] Relative timestamps display correctly
- [ ] Entries grouped by day
- [ ] Swipe to delete works
- [ ] Clear All shows confirmation and clears
- [ ] Tap entry shows detail sheet
- [ ] Resend sends same notification
- [ ] Edit & Resend navigates to Composer
- [ ] Search filters by title/text
- [ ] Auto-cleanup removes entries > 30 days

## Requirements Covered
| Requirement | Description | Status |
|------------|-------------|--------|
| FR-D1-001 | History list | IMPLEMENTING |
| FR-D1-002 | Entry display | IMPLEMENTING |
| FR-D1-003 | Relative timestamps | IMPLEMENTING |
| FR-D1-004 | Style indicator chips | IMPLEMENTING |
| FR-D2-001 | Detail bottom sheet | IMPLEMENTING |
| FR-D2-002 | Full properties display | IMPLEMENTING |
| FR-D2-003 | Resend button | IMPLEMENTING |
| FR-D2-004 | Edit & Resend | IMPLEMENTING |
| FR-D3-001 | Swipe to delete | IMPLEMENTING |
| FR-D3-002 | Clear All with confirmation | IMPLEMENTING |
| FR-D3-003 | Search history | IMPLEMENTING |
| FR-D3-004 | Auto-cleanup 30 days | IMPLEMENTING |
| FR-D3-005 | Room database storage | IMPLEMENTING |
