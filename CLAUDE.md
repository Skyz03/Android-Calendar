# CLAUDE.md — Calendar Reflect Android

This file provides guidance to Claude Code when working with the Calendar Reflect Android app in Android Studio.

---

## Project Overview

Calendar Reflect is a native Android app that syncs with Google Calendar, auto-categorises events, and generates weekly/monthly reflections with productivity insights. It communicates with the existing Calendar Reflect Next.js backend via REST API.

The Android app is **not** a standalone app — it relies on the backend (`/api/sync`, `/api/auth`, reflection endpoints) for all heavy logic. The app handles: auth, triggering syncs, and rendering the data returned.

---

## Tech Stack

| Concern | Library |
|---|---|
| Language | **Kotlin** only — no Java |
| UI | **Jetpack Compose** (no XML layouts) |
| Navigation | **Compose Navigation** (`androidx.navigation:navigation-compose`) |
| Auth | **Google Sign-In** via Credential Manager API |
| HTTP | **Retrofit 2** + **OkHttp 3** + **Gson** converter |
| Local DB | **Room** (cache only — source of truth is backend) |
| Async | **Kotlin Coroutines** + **Flow** |
| Background sync | **WorkManager** |
| DI | **Hilt** |
| Charts | **MPAndroidChart** or **Vico** (prefer Vico for Compose) |
| Image loading | **Coil** |
| Date/time | `java.time` (API 26+) |
| Build | **Gradle (Kotlin DSL)** — `build.gradle.kts` only |
| Min SDK | 26 (Android 8.0) |
| Target SDK | 35 |

---

## Project Structure

```
app/
├── src/main/
│   ├── AndroidManifest.xml
│   ├── java/com/calendarreflect/
│   │   ├── CalendarReflectApp.kt          # Application class (@HiltAndroidApp)
│   │   ├── MainActivity.kt                # Single activity, hosts NavHost
│   │   │
│   │   ├── data/
│   │   │   ├── api/
│   │   │   │   ├── ApiService.kt          # Retrofit interface
│   │   │   │   ├── ApiClient.kt           # OkHttp + Retrofit setup
│   │   │   │   └── models/               # Request/response data classes
│   │   │   │       ├── SyncResponse.kt
│   │   │   │       ├── ReflectionDto.kt
│   │   │   │       ├── EventDto.kt
│   │   │   │       └── StatsDto.kt
│   │   │   │
│   │   │   ├── local/
│   │   │   │   ├── AppDatabase.kt         # Room database
│   │   │   │   ├── dao/
│   │   │   │   │   ├── ReflectionDao.kt
│   │   │   │   │   └── EventDao.kt
│   │   │   │   └── entities/
│   │   │   │       ├── ReflectionEntity.kt
│   │   │   │       └── EventEntity.kt
│   │   │   │
│   │   │   └── repository/
│   │   │       ├── AuthRepository.kt
│   │   │       ├── SyncRepository.kt
│   │   │       └── ReflectionRepository.kt
│   │   │
│   │   ├── domain/
│   │   │   ├── model/                     # Pure Kotlin models (UI layer uses these)
│   │   │   │   ├── Reflection.kt
│   │   │   │   ├── Event.kt
│   │   │   │   └── Stats.kt
│   │   │   └── usecase/
│   │   │       ├── TriggerSyncUseCase.kt
│   │   │       ├── GetReflectionsUseCase.kt
│   │   │       └── GetOverviewUseCase.kt
│   │   │
│   │   ├── ui/
│   │   │   ├── theme/
│   │   │   │   ├── Color.kt               # Design tokens (see below)
│   │   │   │   ├── Type.kt
│   │   │   │   └── Theme.kt
│   │   │   │
│   │   │   ├── navigation/
│   │   │   │   ├── NavGraph.kt
│   │   │   │   └── Screen.kt              # Sealed class of routes
│   │   │   │
│   │   │   ├── screens/
│   │   │   │   ├── login/
│   │   │   │   │   ├── LoginScreen.kt
│   │   │   │   │   └── LoginViewModel.kt
│   │   │   │   ├── overview/
│   │   │   │   │   ├── OverviewScreen.kt
│   │   │   │   │   └── OverviewViewModel.kt
│   │   │   │   ├── weekly/
│   │   │   │   │   ├── WeeklyScreen.kt
│   │   │   │   │   └── WeeklyViewModel.kt
│   │   │   │   ├── monthly/
│   │   │   │   │   ├── MonthlyScreen.kt
│   │   │   │   │   └── MonthlyViewModel.kt
│   │   │   │   └── settings/
│   │   │   │       ├── SettingsScreen.kt
│   │   │   │       └── SettingsViewModel.kt
│   │   │   │
│   │   │   └── components/
│   │   │       ├── StatCard.kt
│   │   │       ├── ReflectionCard.kt
│   │   │       ├── SyncButton.kt
│   │   │       ├── PeriodToggle.kt
│   │   │       ├── CategoryAccordion.kt
│   │   │       └── charts/
│   │   │           ├── TimeBreakdownChart.kt   # Pie chart
│   │   │           ├── DayActivityChart.kt     # Bar chart
│   │   │           ├── HoursTrendChart.kt      # Line chart
│   │   │           ├── ScoreTrendChart.kt      # Line chart
│   │   │           └── MonthlyHoursChart.kt    # Bar chart
│   │   │
│   │   └── worker/
│   │       └── CalendarSyncWorker.kt      # WorkManager background sync
│   │
│   └── res/
│       └── values/
│           └── strings.xml
│
├── build.gradle.kts
└── proguard-rules.pro
```

---

## Architecture

**MVVM + Repository pattern** strictly enforced:

```
UI (Compose Screens)
        ↓ observes StateFlow
ViewModels (Hilt @HiltViewModel)
        ↓ calls
UseCases (optional thin layer)
        ↓ calls
Repositories
        ↓              ↓
  ApiService       Room DAOs
 (Retrofit)       (local cache)
```

- ViewModels hold `StateFlow<UiState>` — never expose mutable state to UI
- Repositories merge remote + local: fetch from API, write to Room, expose Room Flow to ViewModel
- Never call Retrofit directly from a ViewModel
- Never do DB operations on the main thread

---

## Backend API Integration

The app talks to the existing Next.js backend. Base URL is configurable via `BuildConfig`.

### Key endpoints

| Endpoint | Method | Purpose |
|---|---|---|
| `/api/auth/session` | GET | Validate session / get user info |
| `/api/sync` | POST | Trigger calendar sync (30s cooldown enforced server-side) |
| `/api/reflections?period=weekly` | GET | Fetch reflection history |
| `/api/reflections?period=monthly` | GET | Fetch monthly reflections |
| `/api/overview` | GET | Week/month stats + latest reflection |

> **Note:** The Next.js backend uses NextAuth v5 session cookies. The Android app must pass the session token as a cookie or Authorization header on every request. Store the session token in `EncryptedSharedPreferences`, never in plain SharedPreferences.

### Retrofit setup (`ApiClient.kt`)

```kotlin
val okHttpClient = OkHttpClient.Builder()
    .addInterceptor { chain ->
        val token = tokenProvider.getSessionToken() // from EncryptedSharedPreferences
        val request = chain.request().newBuilder()
            .addHeader("Cookie", "next-auth.session-token=$token")
            .addHeader("Content-Type", "application/json")
            .build()
        chain.proceed(request)
    }
    .connectTimeout(30, TimeUnit.SECONDS)
    .readTimeout(30, TimeUnit.SECONDS)
    .build()
```

---

## Authentication

Use **Google Sign-In via Credential Manager** (the modern replacement for the deprecated `GoogleSignInClient`):

```kotlin
// build.gradle.kts
implementation("androidx.credentials:credentials:1.3.0")
implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
```

Flow:
1. User taps "Sign in with Google" on `LoginScreen`
2. `LoginViewModel` calls `AuthRepository.signInWithGoogle()`
3. Credential Manager shows the Google account picker
4. On success, send the Google ID token to your backend (`/api/auth/callback/google` or a dedicated mobile auth endpoint) to create a NextAuth session
5. Receive the session cookie, store in `EncryptedSharedPreferences`
6. Navigate to Overview

**Required OAuth scopes** (same as web):
- `email`
- `profile`
- `https://www.googleapis.com/auth/calendar.readonly`

Configure the same Google OAuth Client ID used by the web app in Google Cloud Console. Add an **Android OAuth Client ID** (SHA-1 fingerprint of your keystore required).

---

## Local Storage (Room)

Room is a **cache only** — the backend is the source of truth. On every app open, fetch fresh data from API and update Room.

### Entities

```kotlin
@Entity(tableName = "reflections")
data class ReflectionEntity(
    @PrimaryKey val id: String,           // "{userId}_{period}_{periodStart}"
    val period: String,                   // "weekly" | "monthly"
    val periodStart: String,              // ISO date string
    val periodEnd: String,
    val summary: String,
    val totalHours: Float,
    val meetingHours: Float,
    val focusHours: Float,
    val score: Int,
    val categoryBreakdownJson: String,    // JSON string of Map<String, Float>
    val insightsJson: String,             // JSON string of insights object
    val cachedAt: Long                    // System.currentTimeMillis()
)

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey val externalId: String,
    val userId: String,
    val title: String,
    val startAt: Long,                    // epoch millis
    val endAt: Long,
    val category: String,
    val calendarName: String?,
    val isAllDay: Boolean,
    val isRecurring: Boolean,
    val source: String                    // "google" | "apple"
)
```

---

## UI Design System

Mirror the web app's Apple Health–inspired design. **Light mode only** for v1.

### Color tokens (`ui/theme/Color.kt`)

```kotlin
val Background = Color(0xFFF2F2F7)       // matches web #F2F2F7
val Surface = Color(0xFFFFFFFF)
val Accent = Color(0xFF5856D6)           // indigo
val TextPrimary = Color(0xFF1C1C1E)
val TextSecondary = Color(0xFF8E8E93)
val TextTertiary = Color(0xFFC7C7CC)
val ColorPositive = Color(0xFF34C759)    // green
val ColorWarning = Color(0xFFFF9500)     // orange
val ColorAlert = Color(0xFFFF3B30)       // red

// Category colors (match web exactly)
val CategoryHealth = Color(0xFF34D399)
val CategoryMeeting = Color(0xFF818CF8)
val CategoryWork = Color(0xFF60A5FA)
val CategoryLearning = Color(0xFFFBBF24)
val CategorySocial = Color(0xFFF472B6)
val CategoryFamily = Color(0xFFFB923C)
val CategoryAdmin = Color(0xFFA78BFA)
val CategoryOther = Color(0xFF94A3B8)
```

### Card style

```kotlin
Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),   // matches rounded-2xl
    colors = CardDefaults.cardColors(containerColor = Surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
)
```

No glassmorphism, no glow, no gradients.

### Typography

Use `Inter` or system default (`FontFamily.Default`). Keep the same hierarchy as web:
- Title: 28sp Bold
- Section header: 17sp SemiBold
- Body: 15sp Regular
- Caption: 13sp Regular, `TextSecondary`

---

## Screen Specifications

### LoginScreen
- Full-screen, `Background` fill
- App logo/name centred
- "Sign in with Google" button using Credential Manager
- No email/password fields

### OverviewScreen
- Top bar: app name left, `SyncButton` right
- `PeriodToggle` (Week / Month tabs)
- `LazyColumn` with:
    - Row of 3 `StatCard`s (Total Hours, Meeting Hours, Focus Hours)
    - `TimeBreakdownChart` (pie)
    - `DayActivityChart` (bar, Mon–Sun)
    - `CategoryAccordion`
    - `ReflectionCard` (latest)

### WeeklyScreen
- `HoursTrendChart` (line, only renders if 2+ data points)
- `ScoreTrendChart` (line, reference lines at score 70 and 40)
- `LazyColumn` of `ReflectionCard`s (history, newest first)

### MonthlyScreen
- `MonthlyHoursChart` (bar, highlights peak month)
- `LazyColumn` of `ReflectionCard`s

### SettingsScreen
- User avatar (`Coil` async image from Google profile URL) + email
- Google Calendar: connected status + disconnect option
- Apple Calendar: connect form (username + password) or disconnect
- Sign out button

---

## Navigation

```kotlin
sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Overview : Screen("overview")
    object Weekly : Screen("weekly")
    object Monthly : Screen("monthly")
    object Settings : Screen("settings")
}
```

- Start destination: `Login` if no session token in `EncryptedSharedPreferences`, else `Overview`
- Bottom navigation bar on all dashboard screens (Overview, Weekly, Monthly, Settings)
- No top-level back stack on main tabs

---

## Background Sync (WorkManager)

```kotlin
// CalendarSyncWorker.kt
class CalendarSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val syncRepository: SyncRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            syncRepository.triggerSync()
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }
}
```

Schedule: once daily, requires network, `ExistingPeriodicWorkPolicy.KEEP`:

```kotlin
val request = PeriodicWorkRequestBuilder<CalendarSyncWorker>(1, TimeUnit.DAYS)
    .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
    .build()

WorkManager.getInstance(context).enqueueUniquePeriodicWork(
    "calendar_sync",
    ExistingPeriodicWorkPolicy.KEEP,
    request
)
```

---

## Sync Flow (matches web)

`SyncRepository.triggerSync()`:
1. POST `/api/sync` — backend runs Google + Apple sync, recategorises, generates reflections
2. On success (200), invalidate Room cache (delete all rows, re-fetch)
3. Fetch fresh overview data from `/api/overview`
4. Update Room
5. Emit success state via Flow

30-second cooldown is enforced server-side; show a toast/snackbar if the API returns 429.

---

## State Management Pattern

Every screen ViewModel follows this pattern:

```kotlin
@HiltViewModel
class OverviewViewModel @Inject constructor(
    private val getOverviewUseCase: GetOverviewUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<OverviewUiState>(OverviewUiState.Loading)
    val uiState: StateFlow<OverviewUiState> = _uiState.asStateFlow()

    init { loadOverview() }

    fun loadOverview() {
        viewModelScope.launch {
            _uiState.value = OverviewUiState.Loading
            getOverviewUseCase()
                .catch { _uiState.value = OverviewUiState.Error(it.message ?: "Unknown error") }
                .collect { _uiState.value = OverviewUiState.Success(it) }
        }
    }
}

sealed class OverviewUiState {
    object Loading : OverviewUiState()
    data class Success(val data: OverviewData) : OverviewUiState()
    data class Error(val message: String) : OverviewUiState()
}
```

Screens observe with `collectAsStateWithLifecycle()`.

---

## Dependencies (`build.gradle.kts`)

```kotlin
dependencies {
    // Compose BOM
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.activity:activity-compose:1.9.2")

    // Navigation
    implementation("androidx.navigation:navigation-compose:2.8.0")

    // Hilt
    implementation("com.google.dagger:hilt-android:2.52")
    kapt("com.google.dagger:hilt-compiler:2.52")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")
    implementation("androidx.hilt:hilt-work:1.2.0")

    // Retrofit + OkHttp
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Room
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // WorkManager
    implementation("androidx.work:work-runtime-ktx:2.9.1")

    // Credential Manager (Google Sign-In)
    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")

    // Charts (Vico — Compose-native)
    implementation("com.patrykandpatrick.vico:compose-m3:2.0.0-alpha.28")

    // Coil (image loading)
    implementation("io.coil-kt:coil-compose:2.7.0")

    // Security (EncryptedSharedPreferences)
    implementation("androidx.security:security-crypto:1.1.0-alpha06")

    // Lifecycle
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.5")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.5")
}
```

---

## AndroidManifest.xml Permissions

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
```

No calendar READ_CALENDAR permission needed — all calendar access is handled server-side via Google OAuth.

---

## Security Rules

- **Never** store session tokens in plain `SharedPreferences` — always use `EncryptedSharedPreferences`
- **Never** log tokens, passwords, or session cookies (disable `HttpLoggingInterceptor` in release builds)
- Apple CalDAV password must be stored in `EncryptedSharedPreferences` if cached locally
- Use `BuildConfig.DEBUG` to gate logging interceptors
- Obfuscate with ProGuard/R8 in release builds — add keep rules for Retrofit models and Room entities

```
# proguard-rules.pro
-keep class com.calendarreflect.data.api.models.** { *; }
-keep class com.calendarreflect.data.local.entities.** { *; }
-keepattributes Signature
-keepattributes *Annotation*
```

---

## Environment / Build Config

In `build.gradle.kts` (app level):

```kotlin
buildTypes {
    debug {
        buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:3000\"") // Android emulator → localhost
    }
    release {
        buildConfigField("String", "BASE_URL", "\"https://your-production-domain.com\"")
        isMinifyEnabled = true
        proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
}
```

`10.0.2.2` is the Android emulator's alias for the host machine's `localhost`.

---

## Key Invariants

- **Kotlin only** — no Java files
- **Jetpack Compose only** — no XML layouts, no Views except where unavoidable (e.g. Vico internals)
- All async work via **Coroutines + Flow** — no RxJava, no Callbacks
- All DI via **Hilt** — no manual `new` for dependencies
- Room is a **cache** — never treat it as source of truth; always re-fetch on app open
- Session token lives in **EncryptedSharedPreferences** only
- Category colours **must** match the web app exactly (see Color.kt above)
- `BaseUrl` comes from **BuildConfig**, never hardcoded strings
- No dark mode in v1 — light mode only, matching the web design system