# Notification Lab - Design Specification

**Status:** FINAL
**Version:** 1.0

## Overview

Notification Lab is a developer tool app with a dark theme and orange accents. The design prioritizes functionality and quick access to all notification configuration options.

## Design System

### Colors

```kotlin
val Background = Color(0xFF1A1A1A)
val Surface = Color(0xFF2D2D2D)
val SurfaceVariant = Color(0xFF3D3D3D)
val Orange = Color(0xFFFF9800)
val OrangeLight = Color(0xFFFFB74D)
val OrangeDark = Color(0xFFF57C00)
val OnSurface = Color(0xFFE0E0E0)
val OnSurfaceVariant = Color(0xFF9E9E9E)
val Error = Color(0xFFCF6679)
val Success = Color(0xFF81C784)
val Info = Color(0xFF64B5F6)
```

### Typography
- Material 3 type scale
- Monospace for technical values (channel ID, package names)

### Spacing
- 8dp grid system
- Content padding: 16dp
- Section spacing: 24dp
- Item spacing: 12dp

### Components
- Rounded corners: 12dp for cards, 8dp for inputs
- Elevation: 0dp (flat design with color differentiation)

## Screen Architecture

### Main Screen

```
┌─────────────────────────────────────────┐
│ ← Notification Lab                    ⋮ │
├─────────────────────────────────────────┤
│  [Composer]  [Templates]  [History]     │
├─────────────────────────────────────────┤
│                                         │
│         (Tab Content Area)              │
│                                         │
└─────────────────────────────────────────┘
```

- TopAppBar with app title
- TabRow with 3 tabs
- HorizontalPager for swipeable tab content

### Composer Tab

```
┌─────────────────────────────────────────┐
│ ┌─────────────────────────────────────┐ │
│ │ 📱 WhatsApp                      ▼  │ │  ← App Selector Card
│ │    com.whatsapp                     │ │
│ └─────────────────────────────────────┘ │
│                                         │
│ BASIC PROPERTIES                        │
│ ┌─────────────────────────────────────┐ │
│ │ Title *                             │ │
│ │ ┌─────────────────────────────────┐ │ │
│ │ │ Meeting Reminder                │ │ │
│ │ └─────────────────────────────────┘ │ │
│ │                                     │ │
│ │ Text *                              │ │
│ │ ┌─────────────────────────────────┐ │ │
│ │ │ Your meeting starts in 15 min  │ │ │
│ │ │                                 │ │ │
│ │ └─────────────────────────────────┘ │ │
│ │                                     │ │
│ │ Priority        Category            │ │
│ │ [Default ▼]     [Message ▼]         │ │
│ │                                     │ │
│ │ Visibility      Channel ID          │ │
│ │ [Public ▼]      [auto-generated   ] │ │
│ │                                     │ │
│ │ ☑ Auto Cancel   ☐ Ongoing          │ │
│ │                                     │ │
│ │ Badge Count: [0    ]                │ │
│ └─────────────────────────────────────┘ │
│                                         │
│ ▶ RICH CONTENT                          │  ← Expandable
│ ▶ ACTIONS & BUTTONS                     │  ← Expandable
│ ▶ CONVERSATION STYLE                    │  ← Expandable
│ ▶ ADVANCED OPTIONS                      │  ← Expandable
│                                         │
│ ┌─────────────────────────────────────┐ │
│ │         🚀 SEND NOW                 │ │  ← Primary Button
│ └─────────────────────────────────────┘ │
│                                         │
│ [⏱ Delayed] [📤 Multiple] [💾 Save]    │  ← Secondary Actions
│                                         │
└─────────────────────────────────────────┘
```

### App Selector Bottom Sheet

```
┌─────────────────────────────────────────┐
│ Select Source App                     ✕ │
├─────────────────────────────────────────┤
│ ┌─────────────────────────────────────┐ │
│ │ 🔍 Search apps...                   │ │
│ └─────────────────────────────────────┘ │
│                                         │
│ ┌─────────────────────────────────────┐ │
│ │ 📱 Self (Notification Lab)        ✓ │ │
│ └─────────────────────────────────────┘ │
│                                         │
│ PRESETS                                 │
│ ┌─────────┐ ┌─────────┐ ┌─────────┐    │
│ │WhatsApp │ │ Gmail   │ │ Slack   │    │
│ └─────────┘ └─────────┘ └─────────┘    │
│ ┌─────────┐ ┌─────────┐ ┌─────────┐    │
│ │Telegram │ │Instagram│ │Twitter/X│    │
│ └─────────┘ └─────────┘ └─────────┘    │
│ ┌─────────┐ ┌─────────┐ ┌─────────┐    │
│ │Messenger│ │ Discord │ │ Teams   │    │
│ └─────────┘ └─────────┘ └─────────┘    │
│ ┌─────────┐                             │
│ │ Outlook │                             │
│ └─────────┘                             │
│                                         │
│ ALL APPS                                │
│ ┌─────────────────────────────────────┐ │
│ │ 📱 1Password                        │ │
│ │ 📱 Adobe Reader                     │ │
│ │ 📱 Amazon                           │ │
│ │ ...                                 │ │
│ └─────────────────────────────────────┘ │
└─────────────────────────────────────────┘
```

### Rich Content Section (Expanded)

```
┌─────────────────────────────────────────┐
│ ▼ RICH CONTENT                          │
├─────────────────────────────────────────┤
│                                         │
│ Style:  ○ None                          │
│         ○ Big Text                      │
│         ○ Big Picture                   │
│         ○ Inbox (multiple lines)        │
│         ○ Media                         │
│         ○ Messaging                     │
│                                         │
│ ─────────────────────────────────────── │
│                                         │
│ Large Icon URL                          │
│ ┌─────────────────────────────────────┐ │
│ │ https://example.com/avatar.png      │ │
│ └─────────────────────────────────────┘ │
│                                         │
│ Accent Color                            │
│ ┌──────┐                                │
│ │ 🟠   │  #FF9800                       │
│ └──────┘                                │
│                                         │
│ Progress Bar                            │
│ ☐ Enable Progress                       │
│                                         │
└─────────────────────────────────────────┘
```

### Actions Section (Expanded)

```
┌─────────────────────────────────────────┐
│ ▼ ACTIONS & BUTTONS                     │
├─────────────────────────────────────────┤
│                                         │
│ Action Buttons (max 3)                  │
│                                         │
│ ┌─────────────────────────────────────┐ │
│ │ 1. [✓] Label: [Reply    ]           │ │
│ │       Type:  [Open App ▼]           │ │
│ │                              [🗑️]   │ │
│ └─────────────────────────────────────┘ │
│                                         │
│ [+ Add Action]                          │
│                                         │
│ ─────────────────────────────────────── │
│                                         │
│ Quick Add:                              │
│ [Mark Read] [Share] [Delete]            │
│                                         │
│ ─────────────────────────────────────── │
│                                         │
│ ☐ Enable Inline Reply                   │
│                                         │
└─────────────────────────────────────────┘
```

### Conversation Section (Expanded)

```
┌─────────────────────────────────────────┐
│ ▼ CONVERSATION STYLE                    │
├─────────────────────────────────────────┤
│                                         │
│ ☑ Enable MessagingStyle                 │
│                                         │
│ Conversation Title                      │
│ ┌─────────────────────────────────────┐ │
│ │ Team Chat                           │ │
│ └─────────────────────────────────────┘ │
│                                         │
│ ☐ Group Conversation                    │
│ ☐ Show Typing Indicator                 │
│                                         │
│ Messages:                               │
│ ┌─────────────────────────────────────┐ │
│ │ 👤 John: Hey, are you coming?       │ │
│ │    2 min ago                    [🗑️]│ │
│ └─────────────────────────────────────┘ │
│ ┌─────────────────────────────────────┐ │
│ │ 👤 You: Yes, on my way!             │ │
│ │    1 min ago                    [🗑️]│ │
│ └─────────────────────────────────────┘ │
│                                         │
│ [+ Add Message]                         │
│                                         │
└─────────────────────────────────────────┘
```

### Templates Tab

```
┌─────────────────────────────────────────┐
│ 🔍 Search templates...                  │
├─────────────────────────────────────────┤
│                                         │
│ ▼ MY TEMPLATES (2)                      │
│ ┌─────────────────────────────────────┐ │
│ │ 📱 Custom Alert                     │ │
│ │ My custom notification template     │ │
│ │ [BigText] [Actions]                 │ │
│ └─────────────────────────────────────┘ │
│                                         │
│ ▼ MESSAGING (5)                         │
│ ┌─────────────────────────────────────┐ │
│ │ 💬 WhatsApp Message                 │ │
│ │ Single message with reply action    │ │
│ │ [Messaging] [Reply]                 │ │
│ └─────────────────────────────────────┘ │
│ ┌─────────────────────────────────────┐ │
│ │ 💬 WhatsApp Group                   │ │
│ │ Group chat with multiple senders    │ │
│ │ [Messaging] [Group]                 │ │
│ └─────────────────────────────────────┘ │
│ ...                                     │
│                                         │
│ ▶ EMAIL (3)                             │
│ ▶ SOCIAL (4)                            │
│ ▶ SYSTEM (4)                            │
│ ▶ MEDIA (3)                             │
│ ▶ PRODUCTIVITY (4)                      │
│ ▶ ALERTS (3)                            │
│                                         │
└─────────────────────────────────────────┘
```

### History Tab

```
┌─────────────────────────────────────────┐
│ 🔍 Search history...              [🗑️] │  ← Clear All
├─────────────────────────────────────────┤
│                                         │
│ TODAY                                   │
│ ┌─────────────────────────────────────┐ │
│ │ 💬 WhatsApp                         │ │
│ │ Meeting Reminder                    │ │
│ │ Your meeting starts in 15 min...    │ │
│ │ 2 min ago              [Messaging]  │ │
│ └─────────────────────────────────────┘ │
│ ┌─────────────────────────────────────┐ │
│ │ 📧 Gmail                            │ │
│ │ New Email from John                 │ │
│ │ Hey, just wanted to follow up...    │ │
│ │ 15 min ago               [BigText]  │ │
│ └─────────────────────────────────────┘ │
│                                         │
│ YESTERDAY                               │
│ ┌─────────────────────────────────────┐ │
│ │ 🔔 Self                             │ │
│ │ Test Notification                   │ │
│ │ This is a test notification         │ │
│ │ Yesterday 3:45 PM        [Default]  │ │
│ └─────────────────────────────────────┘ │
│                                         │
└─────────────────────────────────────────┘
```

### History Detail Bottom Sheet

```
┌─────────────────────────────────────────┐
│ Notification Details                  ✕ │
├─────────────────────────────────────────┤
│                                         │
│ 💬 WhatsApp                             │
│ com.whatsapp                            │
│                                         │
│ ─────────────────────────────────────── │
│                                         │
│ Title: Meeting Reminder                 │
│ Text: Your meeting starts in 15 min     │
│ Priority: High                          │
│ Category: Message                       │
│ Style: MessagingStyle                   │
│ Actions: Reply, Mark Read               │
│ Sent: Today 2:30 PM                     │
│                                         │
│ ─────────────────────────────────────── │
│                                         │
│ ┌─────────────────┐ ┌─────────────────┐ │
│ │   🔄 Resend     │ │ ✏️ Edit & Send  │ │
│ └─────────────────┘ └─────────────────┘ │
│                                         │
└─────────────────────────────────────────┘
```

## Interaction Patterns

### Expandable Sections
- Tap header to expand/collapse
- Chevron rotates on expand
- Smooth animation (200ms)
- Only one section expanded at a time (optional)

### Bottom Sheets
- Modal bottom sheet for app selector
- Modal bottom sheet for history details
- Drag to dismiss
- Scrim overlay

### Dropdowns
- ExposedDropdownMenu for selections
- Search support for long lists

### Send Feedback
- Success: Green snackbar "Notification sent"
- Error: Red snackbar with error message
- Loading: Button shows progress indicator

### Template Actions
- Single tap: Load into composer
- Long press: Show context menu
  - Send Now
  - Edit (load to composer)
  - Duplicate
  - Delete (user templates only)

## Accessibility

- All interactive elements have content descriptions
- Minimum touch target: 48dp
- Color contrast ratio: 4.5:1 minimum
- Screen reader support for all inputs
