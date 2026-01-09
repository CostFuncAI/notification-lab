# Notification Lab - Acceptance Criteria

**Status:** FINAL
**Version:** 1.0

## AC-A: Main Screen & Navigation

### AC-A1: App Structure
- [ ] App opens to Composer tab by default
- [ ] Three tabs visible: Composer, Templates, History
- [ ] Tab switching works via tap and swipe
- [ ] Dark theme applied throughout
- [ ] Orange accent color used for interactive elements
- [ ] "Notification Lab" title visible in top bar

## AC-B1: App Selection
- [ ] Tapping app selector opens bottom sheet
- [ ] "Self" option shown at top
- [ ] 10 preset apps shown in grid (2 columns)
- [ ] Only installed preset apps are tappable
- [ ] All installed apps listed alphabetically below presets
- [ ] Search field filters both presets and all apps
- [ ] Selected app shows icon and name in composer
- [ ] Default selection is "Self"

## AC-B2: Basic Properties
- [ ] Title field shows error if empty on send attempt
- [ ] Text field shows error if empty on send attempt
- [ ] Priority dropdown has 5 options (Min to Max)
- [ ] Category dropdown has 17 options
- [ ] Channel ID auto-generates if left empty
- [ ] Visibility dropdown has 3 options
- [ ] Auto Cancel toggle defaults to ON
- [ ] Ongoing toggle defaults to OFF
- [ ] Badge count accepts 0-999

## AC-B3: Rich Content
- [ ] Section is collapsible/expandable
- [ ] Only one style can be active at a time
- [ ] BigTextStyle shows multiline text field when enabled
- [ ] BigPictureStyle shows image URL field when enabled
- [ ] InboxStyle shows up to 7 line inputs when enabled
- [ ] MediaStyle shows action selector when enabled
- [ ] Large icon URL field available
- [ ] Color picker shows preview of selected color
- [ ] Progress config shows max/progress/indeterminate options

## AC-B4: Actions & Buttons
- [ ] Section is collapsible/expandable
- [ ] Can add up to 3 action buttons
- [ ] Each action has icon, label, and type fields
- [ ] Reply action toggle shows configuration when enabled
- [ ] Quick-add buttons add pre-configured actions

## AC-B5: Conversation Style
- [ ] Section is collapsible/expandable
- [ ] MessagingStyle toggle enables conversation inputs
- [ ] Can add up to 10 messages
- [ ] Each message has sender, text, timestamp, isUser fields
- [ ] Group toggle changes conversation behavior
- [ ] Typing indicator toggle available

## AC-B6: Advanced Options
- [ ] Section is collapsible/expandable
- [ ] All fields have appropriate input types
- [ ] Timestamp picker defaults to now
- [ ] Timeout accepts seconds input
- [ ] Vibration pattern validates format

## AC-B7: Send Controls
- [ ] "Send Now" sends notification immediately
- [ ] Success snackbar shown after send
- [ ] Error snackbar shown on failure with reason
- [ ] "Send Delayed" shows delay picker
- [ ] Delayed notification sent after selected time
- [ ] "Send Multiple" shows count and interval inputs
- [ ] Multiple notifications sent with correct timing
- [ ] "Save as Template" prompts for name
- [ ] "Reset" clears all fields with confirmation

## AC-C: Templates

### AC-C1: Template Display
- [ ] Categories shown as collapsible sections
- [ ] Each category shows template count
- [ ] Template cards show icon, name, description
- [ ] Feature chips indicate style/actions used

### AC-C2: Built-in Templates
- [ ] 26 built-in templates available
- [ ] Templates organized in 7 categories
- [ ] Each template sends valid notification
- [ ] Templates cover all notification styles

### AC-C3: Template Actions
- [ ] Tap loads template into Composer
- [ ] All fields pre-filled correctly
- [ ] Fields remain editable
- [ ] Long-press shows context menu
- [ ] "Send Now" sends without editing
- [ ] "Duplicate" creates copy in My Templates
- [ ] "Delete" only shown for user templates

### AC-C4: User Templates
- [ ] "My Templates" section appears when templates exist
- [ ] Saved templates appear in My Templates
- [ ] Templates persist after app restart
- [ ] Templates can be deleted

## AC-D: History

### AC-D1: History Display
- [ ] Sent notifications appear in list
- [ ] Newest notifications at top
- [ ] Entry shows app icon, title, text, timestamp
- [ ] Timestamps are relative (e.g., "2 min ago")
- [ ] Style chips indicate notification type

### AC-D2: History Details
- [ ] Tap opens detail bottom sheet
- [ ] All properties displayed
- [ ] "Resend" sends exact same notification
- [ ] "Edit & Resend" opens in Composer

### AC-D3: History Management
- [ ] Swipe deletes individual entry
- [ ] "Clear All" shows confirmation
- [ ] Clearing removes all entries
- [ ] Search filters by title/text
- [ ] History persists after app restart

## AC-E: Permissions

### AC-E1: Notification Permission
- [ ] Permission requested on first send attempt
- [ ] Clear explanation shown before request
- [ ] Denied state shows re-request option
- [ ] Settings deep-link available

### AC-E2: Notification Channel
- [ ] Channel created on app start
- [ ] Channel appears in system settings
- [ ] Channel has correct name and description
