# Phase 5: Composer UI - Advanced Sections

**Duration Estimate:** 150 minutes
**Requirements:** FR-B3-001 through FR-B6-010

## Objective
Build Rich Content, Actions & Buttons, Conversation Style, and Advanced Options sections.

## Tasks

### Task 5.1: Create Rich Content Section
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/sections/RichContentSection.kt`
```kotlin
@Composable
fun RichContentSection(
    config: NotificationConfig,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onStyleChange: (NotificationStyle) -> Unit,
    onBigTextChange: (String) -> Unit,
    onBigPictureUrlChange: (String) -> Unit,
    onInboxLinesChange: (List<String>) -> Unit,
    onLargeIconUrlChange: (String) -> Unit,
    onAccentColorChange: (Int?) -> Unit,
    onProgressChange: (max: Int, current: Int, indeterminate: Boolean) -> Unit,
    modifier: Modifier = Modifier
)
```
- Style radio group (None, BigText, BigPicture, Inbox, Media, Messaging)
- Conditional fields based on selected style
- BigText: multiline text field
- BigPicture: image URL with preview
- Inbox: up to 7 line inputs with add/remove
- Large icon URL field
- Color picker for accent color
- Progress bar configuration

### Task 5.2: Create Color Picker Component
**File:** `app/src/main/kotlin/com/notificationlab/ui/components/ColorPicker.kt`
```kotlin
@Composable
fun ColorPicker(
    label: String,
    selectedColor: Int?,
    onColorSelected: (Int?) -> Unit,
    modifier: Modifier = Modifier
)
```
- Preset color swatches
- Hex input field
- Preview swatch
- Clear button

### Task 5.3: Create Progress Bar Configuration
**File:** `app/src/main/kotlin/com/notificationlab/ui/components/ProgressBarConfig.kt`
```kotlin
@Composable
fun ProgressBarConfig(
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    max: Int,
    current: Int,
    indeterminate: Boolean,
    onMaxChange: (Int) -> Unit,
    onCurrentChange: (Int) -> Unit,
    onIndeterminateChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
)
```

### Task 5.4: Create Actions Section
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/sections/ActionsSection.kt`
```kotlin
@Composable
fun ActionsSection(
    config: NotificationConfig,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onActionsChange: (List<NotificationAction>) -> Unit,
    onReplyEnabledChange: (Boolean) -> Unit,
    onReplyLabelChange: (String) -> Unit,
    modifier: Modifier = Modifier
)
```
- List of up to 3 action buttons
- Each action: icon selector, label, action type dropdown
- Add/Remove action buttons
- Quick-add buttons: Mark Read, Share, Delete
- Inline Reply toggle with configuration

### Task 5.5: Create Action Item Editor
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/components/ActionItemEditor.kt`
```kotlin
@Composable
fun ActionItemEditor(
    action: NotificationAction,
    index: Int,
    onActionChange: (NotificationAction) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
)
```
- Icon selection dropdown
- Label text field
- Action type dropdown (Open App, Dismiss, Custom)
- Delete button

### Task 5.6: Create Conversation Section
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/sections/ConversationSection.kt`
```kotlin
@Composable
fun ConversationSection(
    config: NotificationConfig,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onMessagingStyleChange: (Boolean) -> Unit,
    onConversationTitleChange: (String) -> Unit,
    onGroupConversationChange: (Boolean) -> Unit,
    onMessagesChange: (List<ConversationMessage>) -> Unit,
    onTypingIndicatorChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
)
```
- MessagingStyle enable toggle
- Conversation title field
- Group conversation toggle
- Messages list (up to 10)
- Typing indicator toggle

### Task 5.7: Create Message Item Editor
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/components/MessageItemEditor.kt`
```kotlin
@Composable
fun MessageItemEditor(
    message: ConversationMessage,
    index: Int,
    onMessageChange: (ConversationMessage) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
)
```
- Sender name field
- Message text field
- Timestamp picker
- "Is from user" toggle
- Avatar URL field
- Delete button

### Task 5.8: Create Advanced Options Section
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/sections/AdvancedOptionsSection.kt`
```kotlin
@Composable
fun AdvancedOptionsSection(
    config: NotificationConfig,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onGroupKeyChange: (String) -> Unit,
    onIsGroupSummaryChange: (Boolean) -> Unit,
    onSortKeyChange: (String) -> Unit,
    onTimestampChange: (Long) -> Unit,
    onTimeoutChange: (Long) -> Unit,
    onOnlyAlertOnceChange: (Boolean) -> Unit,
    onLocalOnlyChange: (Boolean) -> Unit,
    onSoundUriChange: (String?) -> Unit,
    onVibrationPatternChange: (List<Long>?) -> Unit,
    onLedColorChange: (Int?) -> Unit,
    modifier: Modifier = Modifier
)
```

### Task 5.9: Create Sound Selector
**File:** `app/src/main/kotlin/com/notificationlab/ui/components/SoundSelector.kt`
```kotlin
@Composable
fun SoundSelector(
    label: String,
    selectedUri: String?,
    onSoundSelected: (String?) -> Unit,
    modifier: Modifier = Modifier
)
```
- Options: Silent, Default, Custom URI
- URI input when custom selected

### Task 5.10: Create Vibration Pattern Input
**File:** `app/src/main/kotlin/com/notificationlab/ui/components/VibrationPatternInput.kt`
```kotlin
@Composable
fun VibrationPatternInput(
    label: String,
    pattern: List<Long>?,
    onPatternChange: (List<Long>?) -> Unit,
    modifier: Modifier = Modifier
)
```
- Text field for comma-separated values
- Validation and parsing
- Preset patterns (short, long, SOS, etc.)

### Task 5.11: Create Timestamp Picker
**File:** `app/src/main/kotlin/com/notificationlab/ui/components/TimestampPicker.kt`
```kotlin
@Composable
fun TimestampPicker(
    label: String,
    timestamp: Long,
    onTimestampChange: (Long) -> Unit,
    modifier: Modifier = Modifier
)
```
- "Now" quick button
- Date/Time picker dialog
- Display formatted timestamp

### Task 5.12: Update ComposerViewModel with Advanced Methods
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/ComposerViewModel.kt`
- Add all update methods for rich content, actions, conversation, advanced options
- Handle section state (expanded/collapsed)

### Task 5.13: Update ComposerScreen Integration
**File:** `app/src/main/kotlin/com/notificationlab/ui/composer/ComposerScreen.kt`
- Integrate all four expandable sections
- Wire up all callbacks to ViewModel
- Manage section expansion state

## Validation Criteria
- [ ] All 4 sections expand/collapse correctly
- [ ] Rich Content style selection works
- [ ] Actions can be added/removed (max 3)
- [ ] Quick-add actions work
- [ ] Conversation messages can be added/removed (max 10)
- [ ] All advanced options render and update state
- [ ] Color picker shows preview
- [ ] Timestamp picker opens and updates

## Requirements Covered
| Requirement | Description | Status |
|------------|-------------|--------|
| FR-B3-001 | BigTextStyle | IMPLEMENTING |
| FR-B3-002 | BigPictureStyle | IMPLEMENTING |
| FR-B3-003 | InboxStyle | IMPLEMENTING |
| FR-B3-004 | MediaStyle | IMPLEMENTING |
| FR-B3-005 | Large icon picker | IMPLEMENTING |
| FR-B3-006 | Color picker | IMPLEMENTING |
| FR-B3-007 | Progress bar config | IMPLEMENTING |
| FR-B4-001 | Add action buttons (up to 3) | IMPLEMENTING |
| FR-B4-002 | Action configuration | IMPLEMENTING |
| FR-B4-003 | Inline reply toggle | IMPLEMENTING |
| FR-B4-004 | Reply configuration | IMPLEMENTING |
| FR-B4-005 | Mark as Read quick-add | IMPLEMENTING |
| FR-B4-006 | Share quick-add | IMPLEMENTING |
| FR-B4-007 | Delete quick-add | IMPLEMENTING |
| FR-B5-001 | MessagingStyle toggle | IMPLEMENTING |
| FR-B5-002 | Conversation title | IMPLEMENTING |
| FR-B5-003 | Group conversation toggle | IMPLEMENTING |
| FR-B5-004 | Add messages | IMPLEMENTING |
| FR-B5-005 | Sender profile image | IMPLEMENTING |
| FR-B5-006 | Up to 10 messages | IMPLEMENTING |
| FR-B5-007 | Typing indicator toggle | IMPLEMENTING |
| FR-B6-001 | Group key field | IMPLEMENTING |
| FR-B6-002 | Group summary toggle | IMPLEMENTING |
| FR-B6-003 | Sort key field | IMPLEMENTING |
| FR-B6-004 | Timestamp override | IMPLEMENTING |
| FR-B6-005 | Timeout duration | IMPLEMENTING |
| FR-B6-006 | Only alert once toggle | IMPLEMENTING |
| FR-B6-007 | Local only toggle | IMPLEMENTING |
| FR-B6-008 | Sound selection | IMPLEMENTING |
| FR-B6-009 | Vibration pattern | IMPLEMENTING |
| FR-B6-010 | LED color picker | IMPLEMENTING |
