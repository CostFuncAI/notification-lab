# Notification Lab - User Flows

**Status:** FINAL
**Version:** 1.0

## Flow 1: Send Basic Notification

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│  Open App   │────▶│   Enter     │────▶│  Tap Send   │────▶│  See Toast  │
│             │     │Title + Text │     │    Now      │     │  "Sent!"    │
└─────────────┘     └─────────────┘     └─────────────┘     └─────────────┘
```

**Steps:**
1. User opens Notification Lab
2. Composer tab shown by default
3. User enters title in required field
4. User enters text in required field
5. User taps "Send Now" button
6. Notification appears in system tray
7. Success snackbar shown

## Flow 2: Send Spoofed Notification

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│  Tap App    │────▶│  Search or  │────▶│  Select     │────▶│  Fill &     │
│  Selector   │     │  Browse     │     │  WhatsApp   │     │  Send       │
└─────────────┘     └─────────────┘     └─────────────┘     └─────────────┘
```

**Steps:**
1. User taps app selector card
2. Bottom sheet opens with search + app list
3. User searches "whats" or scrolls to presets
4. User taps WhatsApp
5. Sheet closes, WhatsApp icon shown in composer
6. User fills title/text
7. User taps Send Now
8. Notification appears with WhatsApp icon

## Flow 3: Use Template

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│  Templates  │────▶│  Browse     │────▶│  Tap        │────▶│  Edit &     │
│     Tab     │     │  Categories │     │  Template   │     │  Send       │
└─────────────┘     └─────────────┘     └─────────────┘     └─────────────┘
```

**Steps:**
1. User taps Templates tab
2. User expands category (e.g., Messaging)
3. User taps "WhatsApp Message" template
4. Switches to Composer tab with all fields pre-filled
5. User optionally modifies fields
6. User taps Send Now

## Flow 4: Quick Send Template

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│  Long-press │────▶│  Tap "Send  │────▶│  Notif      │
│  Template   │     │   Now"      │     │  Sent       │
└─────────────┘     └─────────────┘     └─────────────┘
```

**Steps:**
1. User long-presses template card
2. Context menu appears
3. User taps "Send Now"
4. Notification sent immediately without editing

## Flow 5: Create User Template

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│  Configure  │────▶│  Tap Save   │────▶│  Enter      │────▶│  Template   │
│  Composer   │     │  as Template│     │  Name       │     │  Saved      │
└─────────────┘     └─────────────┘     └─────────────┘     └─────────────┘
```

**Steps:**
1. User configures notification in Composer
2. User taps "Save as Template" button
3. Dialog prompts for template name
4. User enters name and confirms
5. Template appears in "My Templates" section

## Flow 6: Send Delayed Notification

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│  Configure  │────▶│  Tap Send   │────▶│  Select     │────▶│  Wait &     │
│  Notif      │     │  Delayed    │     │  30 sec     │     │  Receive    │
└─────────────┘     └─────────────┘     └─────────────┘     └─────────────┘
```

**Steps:**
1. User configures notification
2. User taps "Send Delayed" button
3. Picker shows: 5s, 10s, 30s, 1m, 5m
4. User selects delay duration
5. Snackbar: "Sending in 30 seconds..."
6. After delay, notification appears

## Flow 7: Send Multiple Notifications

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│  Configure  │────▶│  Tap Send   │────▶│  Set Count  │────▶│  Multiple   │
│  Notif      │     │  Multiple   │     │  & Interval │     │  Sent       │
└─────────────┘     └─────────────┘     └─────────────┘     └─────────────┘
```

**Steps:**
1. User configures notification
2. User taps "Send Multiple" button
3. Dialog shows count (default: 5) and interval (default: 1s)
4. User adjusts if needed
5. User taps "Send"
6. Progress shown as notifications are sent
7. Snackbar: "Sent 5 notifications"

## Flow 8: Resend from History

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│  History    │────▶│  Tap        │────▶│  Tap        │────▶│  Notif      │
│    Tab      │     │  Entry      │     │  Resend     │     │  Sent       │
└─────────────┘     └─────────────┘     └─────────────┘     └─────────────┘
```

**Steps:**
1. User taps History tab
2. User taps a history entry
3. Detail bottom sheet opens
4. User taps "Resend" button
5. Same notification sent again
6. Sheet closes with success feedback

## Flow 9: Edit & Resend from History

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│  History    │────▶│  Tap Entry  │────▶│  Tap Edit   │────▶│  Modify &   │
│  Detail     │     │  Details    │     │  & Resend   │     │  Send       │
└─────────────┘     └─────────────┘     └─────────────┘     └─────────────┘
```

**Steps:**
1. User views history entry details
2. User taps "Edit & Resend"
3. Switches to Composer with all fields pre-filled
4. User modifies as needed
5. User taps Send Now

## Flow 10: Configure MessagingStyle

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│  Expand     │────▶│  Enable     │────▶│  Add        │────▶│  Send       │
│  Convo Sect │     │  Messaging  │     │  Messages   │     │  Notif      │
└─────────────┘     └─────────────┘     └─────────────┘     └─────────────┘
```

**Steps:**
1. User expands "Conversation Style" section
2. User enables MessagingStyle toggle
3. User enters conversation title
4. User taps "Add Message"
5. User enters sender name, message text
6. User repeats for additional messages
7. User taps Send Now
8. Conversation-style notification appears

## Flow 11: Permission Request (First Launch)

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│  First      │────▶│  Tap Send   │────▶│  Permission │────▶│  Grant &    │
│  Launch     │     │  Now        │     │  Dialog     │     │  Send       │
└─────────────┘     └─────────────┘     └─────────────┘     └─────────────┘
```

**Steps:**
1. User launches app for first time
2. User configures and taps Send Now
3. System permission dialog shown
4. User grants notification permission
5. Notification sent successfully

## Flow 12: Handle Permission Denied

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│  Send       │────▶│  Permission │────▶│  Tap Enable │────▶│  System     │
│  Attempt    │     │  Error      │     │  Button     │     │  Settings   │
└─────────────┘     └─────────────┘     └─────────────┘     └─────────────┘
```

**Steps:**
1. User tries to send notification
2. Error snackbar: "Notification permission required"
3. Snackbar has "Enable" action button
4. User taps "Enable"
5. System notification settings open
6. User enables permission
7. Returns to app, can now send

## Error Flows

### Empty Required Fields
```
User taps Send → Error shown on empty fields → User fills fields → Success
```

### Invalid Input
```
User enters invalid value → Field shows error → User corrects → Error clears
```

### Send Failure
```
Send fails → Error snackbar with reason → User can retry
```
