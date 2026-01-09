# Notification Lab - Requirements Specification

**Status:** FINAL
**Version:** 1.0
**Last Updated:** 2026-01-09

## Overview

Notification Lab is a standalone Android developer tool for sending configurable test notifications. It allows developers to test notification handling in other apps (like Nix) by sending notifications that appear to come from any installed app, with full control over every notification property.

## Goals

1. **Notification Testing**: Send fully configurable notifications to test other apps' notification handling
2. **App Spoofing**: Send notifications that appear to come from any installed app
3. **Template Library**: Provide 26+ pre-built templates for common notification scenarios
4. **History Tracking**: Track all sent notifications with details
5. **Developer-Friendly**: Quick access to common configurations and presets

## Functional Requirements

### FR-A: Main Screen & Navigation

#### FR-A1: App Structure
- **FR-A1-001**: Single-activity app with three tabs: Composer, Templates, History
- **FR-A1-002**: Dark theme with orange accent colors
- **FR-A1-003**: Composer tab is the default/initial tab
- **FR-A1-004**: Bottom navigation or tab bar for switching between tabs
- **FR-A1-005**: App title "Notification Lab" in top bar

### FR-B: Notification Composer

#### FR-B1: App Selection
- **FR-B1-001**: Bottom sheet to select source app for notification spoofing
- **FR-B1-002**: "Presets" section with 10 common apps: WhatsApp, Gmail, Slack, Telegram, Instagram, Twitter/X, Messenger, Discord, Teams, Outlook
- **FR-B1-003**: "All Apps" section lists all installed apps alphabetically
- **FR-B1-004**: Search/filter functionality for app list
- **FR-B1-005**: Selected app's icon and name displayed prominently in composer
- **FR-B1-006**: Default selection is "Self" (this app's package name)

#### FR-B2: Basic Properties
- **FR-B2-001**: Text field for notification title (required)
- **FR-B2-002**: Text field for notification text/content (required)
- **FR-B2-003**: Dropdown for priority level: Min, Low, Default, High, Max
- **FR-B2-004**: Dropdown for category: Message, Email, Call, Alarm, Event, Promo, Social, Progress, Status, System, Transport, Recommendation, Reminder, Error, Navigation, Service, Workout
- **FR-B2-005**: Text field for channel ID (optional, auto-generated if empty)
- **FR-B2-006**: Dropdown for visibility: Public, Private, Secret
- **FR-B2-007**: Toggle for "Auto Cancel" (dismiss on tap)
- **FR-B2-008**: Toggle for "Ongoing" (non-dismissible)
- **FR-B2-009**: Number input for badge count (0-999)

#### FR-B3: Rich Content (Expandable Section)
- **FR-B3-001**: Toggle to enable BigTextStyle with multiline text field
- **FR-B3-002**: Toggle to enable BigPictureStyle with image URL input
- **FR-B3-003**: Toggle to enable InboxStyle with multiple line inputs (up to 7 lines)
- **FR-B3-004**: Toggle to enable MediaStyle with media session controls
- **FR-B3-005**: Image picker/URL input for large icon (circular avatar)
- **FR-B3-006**: Color picker for notification accent color
- **FR-B3-007**: Progress bar configuration: determinate (0-100) or indeterminate

#### FR-B4: Actions & Buttons (Expandable Section)
- **FR-B4-001**: Add up to 3 action buttons
- **FR-B4-002**: Each action has: icon selection, label text, action type (open app, dismiss, custom)
- **FR-B4-003**: Toggle to add inline reply action (RemoteInput)
- **FR-B4-004**: Reply action configuration: label, result key, choices array
- **FR-B4-005**: Quick-add button for "Mark as Read" action
- **FR-B4-006**: Quick-add button for "Share" action
- **FR-B4-007**: Quick-add button for "Delete" action

#### FR-B5: Conversation Style (Expandable Section)
- **FR-B5-001**: Toggle to enable MessagingStyle
- **FR-B5-002**: Input for conversation title
- **FR-B5-003**: Toggle for group conversation
- **FR-B5-004**: Add multiple messages with: sender name, text, timestamp, is user flag
- **FR-B5-005**: Sender can have profile image URL
- **FR-B5-006**: Support for up to 10 messages in conversation
- **FR-B5-007**: Toggle for showing "is typing" indicator

#### FR-B6: Advanced Options (Expandable Section)
- **FR-B6-001**: Text field for group key (for notification bundling)
- **FR-B6-002**: Toggle for group summary notification
- **FR-B6-003**: Text field for sort key
- **FR-B6-004**: Timestamp override picker (default: now)
- **FR-B6-005**: Timeout duration input in seconds (auto-dismiss after)
- **FR-B6-006**: Toggle for "Only alert once"
- **FR-B6-007**: Toggle for "Local only" (don't sync to other devices)
- **FR-B6-008**: Sound selection: silent, default, or custom URI
- **FR-B6-009**: Vibration pattern input (comma-separated ms values)
- **FR-B6-010**: LED color picker for devices with notification LED

#### FR-B7: Send Controls
- **FR-B7-001**: "Send Now" button sends notification immediately
- **FR-B7-002**: "Send Delayed" button with delay picker (5s, 10s, 30s, 1m, 5m)
- **FR-B7-003**: "Send Multiple" with count and interval inputs
- **FR-B7-004**: "Save as Template" button saves current configuration
- **FR-B7-005**: "Reset" button clears all fields to defaults
- **FR-B7-006**: Visual feedback on successful send (snackbar)
- **FR-B7-007**: Error feedback with actionable message on failure

### FR-C: Template Library

#### FR-C1: Template Categories
- **FR-C1-001**: Templates organized by category with collapsible sections
- **FR-C1-002**: Each category shows template count badge
- **FR-C1-003**: Template card shows: app icon, name, description, feature chips

#### FR-C2: Pre-built Templates (26 required)

**Messaging (5):**
- **FR-C2-001**: WhatsApp single message (MessagingStyle, reply action)
- **FR-C2-002**: WhatsApp group message (MessagingStyle, group, multiple senders)
- **FR-C2-003**: WhatsApp voice call incoming (fullscreen intent style)
- **FR-C2-004**: Telegram message with inline reply
- **FR-C2-005**: Discord mention (with channel context)

**Email (3):**
- **FR-C2-006**: Gmail single email (BigTextStyle)
- **FR-C2-007**: Gmail inbox summary (InboxStyle, 5 emails)
- **FR-C2-008**: Outlook meeting invite (with accept/decline actions)

**Social (4):**
- **FR-C2-009**: Instagram like notification
- **FR-C2-010**: Instagram comment notification
- **FR-C2-011**: Twitter/X mention
- **FR-C2-012**: Facebook friend request (with accept/ignore actions)

**System (4):**
- **FR-C2-013**: Low battery warning (15%)
- **FR-C2-014**: Download complete (with open action)
- **FR-C2-015**: App update available (with update action)
- **FR-C2-016**: Storage almost full warning

**Media (3):**
- **FR-C2-017**: Spotify now playing (MediaStyle with controls)
- **FR-C2-018**: YouTube video upload complete
- **FR-C2-019**: Podcast episode available

**Productivity (4):**
- **FR-C2-020**: Calendar reminder (15 min before event)
- **FR-C2-021**: Slack channel mention
- **FR-C2-022**: Teams meeting starting (with join action)
- **FR-C2-023**: Todoist task due

**Alerts (3):**
- **FR-C2-024**: Bank transaction notification
- **FR-C2-025**: OTP/Verification code (with copy action)
- **FR-C2-026**: Shipping update (package arriving today)

#### FR-C3: Template Actions
- **FR-C3-001**: Tap template to load into Composer (pre-fill all fields)
- **FR-C3-002**: Long-press shows context menu: Send Now, Edit, Duplicate, Delete
- **FR-C3-003**: Delete only available for user-created templates
- **FR-C3-004**: All fields editable after loading template

#### FR-C4: User Templates
- **FR-C4-001**: "My Templates" section at top if user templates exist
- **FR-C4-002**: User templates stored in local database
- **FR-C4-003**: User templates persist across app restarts

### FR-D: Notification History

#### FR-D1: History Display
- **FR-D1-001**: List all sent notifications, newest first
- **FR-D1-002**: Each entry shows: app icon, title, text (truncated), timestamp
- **FR-D1-003**: Relative timestamps (e.g., "2 min ago", "Yesterday")
- **FR-D1-004**: Visual indicator for notification style used (chip)

#### FR-D2: History Entry Details
- **FR-D2-001**: Tap entry to view full notification details in bottom sheet
- **FR-D2-002**: Shows all configured properties
- **FR-D2-003**: "Resend" button to send same notification again
- **FR-D2-004**: "Edit & Resend" opens in Composer with pre-filled values

#### FR-D3: History Management
- **FR-D3-001**: Swipe to delete individual entries
- **FR-D3-002**: "Clear All" button in toolbar with confirmation dialog
- **FR-D3-003**: Search history by title/text content
- **FR-D3-004**: History auto-cleans entries older than 30 days
- **FR-D3-005**: History stored in Room database

### FR-E: Permissions & Setup

#### FR-E1: Required Permissions
- **FR-E1-001**: Request POST_NOTIFICATIONS permission on Android 13+
- **FR-E1-002**: Handle permission denied gracefully with explanation
- **FR-E1-003**: QUERY_ALL_PACKAGES for listing installed apps

#### FR-E2: Notification Channel
- **FR-E2-001**: Create default notification channel on app start
- **FR-E2-002**: Channel name: "Test Notifications"
- **FR-E2-003**: Channel description: "Notifications sent from Notification Lab"

## Non-Functional Requirements

### NFR-1: Performance
- Notification sent within 100ms of button press
- App list loads within 500ms
- History scrolls smoothly with 1000+ entries

### NFR-2: Reliability
- Notifications always delivered (with proper error handling)
- History persists across app restarts
- Templates survive app updates

### NFR-3: Usability
- All actions reachable within 3 taps
- Clear visual hierarchy in composer
- Keyboard-friendly inputs

### NFR-4: Size
- APK size under 5MB
- Minimal dependencies

## Out of Scope

1. Scheduling notifications for future times (beyond simple delays)
2. Push notification simulation (FCM)
3. Cross-device sync
4. Cloud backup of templates
5. Automation/scripting of notification sequences
