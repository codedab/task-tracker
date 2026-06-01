# Offline-First Task & Habit Tracker

An Android application built with Java that works fully offline using Room database, supports reminders via WorkManager and AlarmManager, and displays task completion statistics.

## Architecture

The app follows a clean layered architecture:

```
UI Layer (Activities + Adapters)
        ↓
ViewModel Layer (AndroidViewModel + LiveData)
        ↓
Repository Layer (TaskRepository)
        ↓
Database Layer (Room + DAOs)
```

- **Room Database**: `AppDatabase` with a single `tasks` table managed by `TaskDao`
- **Repository**: `TaskRepository` wraps all DAO calls and runs them on a background executor
- **ViewModel**: `TaskViewModel` exposes `LiveData` streams to the UI
- **Notifications**: `NotificationHelper` schedules exact alarms; `ReminderReceiver` fires the notification; `BootReceiver` reschedules on device restart

## How to Build

```bash
./gradlew assembleDebug --no-daemon
```

The APK is output to `app/build/outputs/apk/debug/app-debug.apk`.

## How to Install

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

## How to Run Tests

```bash
./gradlew test --no-daemon
```

## Environment Variables / Configuration

No external environment variables are required. The app is fully self-contained with local Room storage.

## Features

- **Task Management**: Create, edit, delete tasks with title, description, and optional due date
- **Completion Tracking**: Mark tasks complete/incomplete with immediate UI update and strikethrough
- **Offline First**: All data is stored locally in Room (SQLite). The app works with no network connection
- **Reminders**: Schedule exact-time notifications for individual tasks. Reminders survive device reboots
- **Statistics Screen**: View total, completed, and pending task counts with a completion rate percentage and pie chart
- **Navigation**: FAB to add tasks, tap task to edit, options menu to open Statistics

## Screens

| Screen | Description |
|---|---|
| MainActivity | List of all tasks with checkboxes and delete buttons |
| AddEditTaskActivity | Form to create or edit a task with date/reminder pickers |
| StatisticsActivity | Completion counts, rate, and pie chart |

## Dependencies

- AndroidX Room 2.6.1 — local database
- AndroidX Lifecycle 2.7.0 — ViewModel, LiveData
- AndroidX WorkManager 2.9.0 — background work
- MPAndroidChart 3.1.0 — statistics chart
- Material Components — UI components
