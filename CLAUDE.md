# Notification Lab - Claude Instructions

## Project Overview

Notification Lab is a standalone Android developer tool for sending fully configurable test notifications. It's designed to test notification handling in other apps like Nix.

## CRITICAL RULES

> **NEVER COMMIT CHANGES UNLESS THE USER EXPLICITLY SAYS "commit"**

> **ALWAYS RUN PRE-PUSH HOOKS - NEVER BYPASS THEM**

---

## Build Commands

```bash
./gradlew assembleDebug          # Build debug
./gradlew assembleRelease        # Build release
./gradlew test                   # Run tests
```

---

## Architecture

Single-module Android app following MVVM pattern:
- **UI Layer**: Jetpack Compose + ViewModels with StateFlow
- **Data Layer**: Room database, DataStore
- **DI**: Hilt

---

## Tech Stack

- Kotlin 2.0+
- Jetpack Compose (Material 3)
- Hilt for dependency injection
- Room for history/templates database
- DataStore for preferences
- Coroutines + Flow
- Min SDK: 26, Target SDK: 35

---

## Package Structure

```
com.notificationlab/
├── MainActivity.kt
├── NotificationLabApp.kt
├── ui/
│   ├── theme/
│   ├── main/           # Main screen with tabs
│   ├── composer/       # Notification composer
│   ├── templates/      # Template library
│   └── history/        # Send history
├── data/
│   ├── repository/
│   ├── database/
│   └── model/
└── notification/
    └── NotificationSender.kt
```

---

## Specs Location

All specifications are in `internal-documentation/temp/`:
- `prd/app/` - Requirements, acceptance criteria, traceability
- `design/app/` - Design spec, user flows
- `analytics/app/` - Event spec, dashboard spec
