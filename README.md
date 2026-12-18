# Calendar Reflect (Android)

**See where your time actually goes.** Calendar Reflect syncs your Google Calendar and Google Tasks, sorts every event into categories, and turns your week and month into clear reflections and charts.

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white) ![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-4285F4?logo=jetpackcompose&logoColor=white) ![Hilt](https://img.shields.io/badge/Hilt-DI-34A853) ![Room](https://img.shields.io/badge/Room-SQLite-003B57) ![WorkManager](https://img.shields.io/badge/WorkManager-background_sync-3DDC84)

> Android companion to the web app [Next-Calendar-Reflect](https://github.com/Skyz03/Next-Calendar-Reflect).

## Features

- **Google sign-in** and sync of Calendar events and Tasks through the Google APIs
- **Automatic categorisation** of events (Focus, Meetings, Admin, Learning, Health, Family, Social)
- **Weekly and monthly views** with stat cards, a category breakdown and trend charts
- **Reflection engine** that scores each period and writes short reflections from your data
- **Background sync** with WorkManager, so the data is fresh when you open the app
- **Offline-first**: everything is cached locally in Room

## Architecture

Clean, layered MVVM:

```
ui/          Compose screens (Overview, Weekly, Monthly, Settings, Login) + ViewModels
domain/      Models and use cases (GetOverview, GetReflections, TriggerSync)
data/        Repositories, Room database + DAOs, Google Calendar/Tasks API clients
worker/      CalendarSyncWorker (WorkManager)
di/          Hilt modules
```

| Layer | Tech |
|---|---|
| UI | Jetpack Compose, Material 3, Navigation Compose |
| State | ViewModel + Kotlin Flows |
| DI | Hilt (including Hilt WorkManager integration) |
| Data | Room, Retrofit + Gson, Google Calendar & Tasks APIs |
| Background | WorkManager |

## Getting started

1. Clone the repo and open it in **Android Studio** (Ladybug or newer).
2. Create an OAuth client in Google Cloud with the Calendar and Tasks APIs enabled, and add your app's SHA-1.
3. Run on a device or emulator with **Android 8.0 (API 26)** or higher.

```bash
./gradlew assembleDebug
```
