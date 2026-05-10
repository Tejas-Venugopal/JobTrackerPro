# JobTracker Pro — Project Summary

> A production-ready, offline-first Android application for managing a job-hunting pipeline, built with Clean Architecture, Jetpack Compose, and modern Android libraries.

---

## Table of Contents

1. [Architecture Overview](#architecture-overview)
2. [Module / Package Structure](#module--package-structure)
3. [Data Layer](#data-layer)
4. [Domain Layer](#domain-layer)
5. [Presentation Layer](#presentation-layer)
6. [Dependency Injection](#dependency-injection)
7. [Data Flow](#data-flow)
8. [Navigation](#navigation)
9. [Background Work & Notifications](#background-work--notifications)
10. [UI / Design System](#ui--design-system)
11. [Tools & Libraries](#tools--libraries)
12. [Key Concepts Covered](#key-concepts-covered)

---

## Architecture Overview

The app is organized into three strict, decoupled layers following **Clean Architecture**:

```
┌──────────────────────────────────────┐
│        Presentation Layer            │  ← Compose UI, ViewModels, State
├──────────────────────────────────────┤
│         Domain Layer                 │  ← Business rules, Use Cases, Interfaces
├──────────────────────────────────────┤
│          Data Layer                  │  ← Room, DAOs, Mappers, WorkManager
└──────────────────────────────────────┘
```

**Dependency rule:** Inner layers never import outer layers. The domain layer is pure Kotlin — it has zero Android dependencies.

---

## Module / Package Structure

```
com.jobtracker.pro
│
├── JobTrackerApplication.kt     ← Hilt @HiltAndroidApp entry point
├── MainActivity.kt              ← Single Activity hosting NavGraph + BottomNavBar
│
├── data/
│   ├── local/
│   │   ├── JobTrackerDatabase.kt        ← Room database (v1)
│   │   ├── dao/
│   │   │   ├── JobApplicationDao.kt     ← CRUD + FTS4 search queries
│   │   │   ├── InterviewDao.kt          ← Upcoming/past interview queries
│   │   │   └── ContactDao.kt
│   │   ├── entity/
│   │   │   ├── JobApplicationEntity.kt  ← Room entity (@Entity)
│   │   │   ├── JobApplicationFtsEntity.kt ← FTS4 virtual table
│   │   │   ├── InterviewEntity.kt
│   │   │   └── ContactEntity.kt
│   │   └── converter/
│   │       └── Converters.kt            ← TypeConverters (e.g. enums ↔ String)
│   ├── mapper/
│   │   ├── JobApplicationMapper.kt      ← Entity ↔ Domain model
│   │   ├── InterviewMapper.kt
│   │   └── ContactMapper.kt
│   ├── repository/
│   │   ├── JobApplicationRepositoryImpl.kt
│   │   ├── InterviewRepositoryImpl.kt
│   │   └── ContactRepositoryImpl.kt
│   └── worker/
│       └── InterviewReminderWorker.kt   ← WorkManager CoroutineWorker
│
├── domain/
│   ├── model/
│   │   ├── JobApplication.kt            ← Core domain data class
│   │   ├── ApplicationStatus.kt         ← Enum (BOOKMARKED → ACCEPTED/REJECTED)
│   │   ├── Interview.kt
│   │   └── Contact.kt
│   ├── repository/                      ← Interfaces only (no Android imports)
│   │   ├── JobApplicationRepository.kt
│   │   ├── InterviewRepository.kt
│   │   └── ContactRepository.kt
│   └── usecase/
│       ├── job/
│       │   ├── GetJobApplicationsUseCase.kt
│       │   ├── GetJobApplicationByIdUseCase.kt
│       │   ├── SearchJobApplicationsUseCase.kt
│       │   ├── AddJobApplicationUseCase.kt
│       │   ├── UpdateJobApplicationUseCase.kt
│       │   ├── DeleteJobApplicationUseCase.kt
│       │   └── GetApplicationStatsUseCase.kt
│       ├── interview/
│       │   ├── GetUpcomingInterviewsUseCase.kt
│       │   ├── AddInterviewUseCase.kt
│       │   ├── DeleteInterviewUseCase.kt
│       │   └── ScheduleInterviewReminderUseCase.kt
│       └── contact/
│           ├── GetContactsForApplicationUseCase.kt
│           ├── AddContactUseCase.kt
│           └── DeleteContactUseCase.kt
│
├── di/
│   ├── AppModule.kt          ← WorkManager singleton
│   ├── DatabaseModule.kt     ← Room DB + DAO providers (@Singleton)
│   └── RepositoryModule.kt   ← @Binds impl → interface
│
└── presentation/
    ├── theme/
    │   ├── Color.kt          ← Full M3 color palette (light + dark + status colors)
    │   ├── Type.kt           ← Inter font via Google Fonts, stark contrast weights
    │   ├── Shape.kt          ← M3 shape tokens
    │   └── Theme.kt          ← JobTrackerTheme (dynamic color support)
    ├── navigation/
    │   ├── Screen.kt         ← Sealed class of route definitions
    │   ├── NavGraph.kt       ← NavHost with 6 destinations
    │   └── BottomNavBar.kt   ← M3 NavigationBar with 4 tabs
    ├── components/
    │   ├── JobApplicationCard.kt  ← OutlinedCard with bounceClick + animateContentSize
    │   ├── InterviewCard.kt       ← Same crisp border style
    │   ├── StatusChip.kt          ← Color-coded status badge
    │   ├── SearchTopBar.kt        ← Animated search toggle top bar
    │   ├── EmptyStateView.kt      ← Centered icon + message placeholder
    │   └── Modifiers.kt           ← bounceClick() extension modifier
    └── screen/
        ├── dashboard/             ← Stats grid + upcoming interviews + recent apps
        ├── applications/          ← Full list + FTS search + status filter chips
        ├── detail/                ← Full application detail, contacts, interviews
        ├── addedit/               ← Add / edit form with status FilterChips
        ├── interviews/            ← Upcoming & past interviews split view
        └── contacts/              ← Contacts list with delete
```

---

## Data Layer

### Room Database — `JobTrackerDatabase`

- **Version:** 1
- **Tables:** `job_applications`, `job_applications_fts` (FTS4), `interviews`, `contacts`
- **TypeConverter:** `ApplicationStatus` enum is stored as a `String` in the DB.

### Entities

| Entity | Table | Notable Fields |
|---|---|---|
| `JobApplicationEntity` | `job_applications` | `status: String`, `appliedDateMillis`, timestamps |
| `JobApplicationFtsEntity` | `job_applications_fts` | `@Fts4(contentEntity)` virtual table on companyName, roleTitle, notes |
| `InterviewEntity` | `interviews` | `applicationId: Long` (FK), `dateTimeMillis`, `isCompleted` |
| `ContactEntity` | `contacts` | `applicationId: Long` (FK) |

### DAOs

- **`JobApplicationDao`**: CRUD + `Flow<List<>>` queries + FTS4 MATCH search JOIN
- **`InterviewDao`**: Upcoming filter (`dateTimeMillis > now AND isCompleted = 0`), per-application queries
- **`ContactDao`**: Per-application contact queries

All read queries return **`Flow<T>`** so Room automatically emits new values on data changes.

### Mappers

Each mapper converts between the `Entity` (data layer) and the domain `Model`:

```
JobApplicationEntity  ←→  JobApplication (domain)
InterviewEntity       ←→  Interview (domain)
ContactEntity         ←→  Contact (domain)
```

This keeps the domain layer free of `@Entity`, `@ColumnInfo`, and Room annotations.

---

## Domain Layer

### Models

```kotlin
// Core job tracker model
data class JobApplication(
    val id: Long,
    val companyName: String,
    val roleTitle: String,
    val status: ApplicationStatus,
    val location: String,
    val salaryRange: String,
    val jobUrl: String,
    val notes: String,
    val appliedDateMillis: Long?,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

enum class ApplicationStatus(val displayName: String) {
    BOOKMARKED, APPLIED, PHONE_SCREEN, INTERVIEW,
    OFFER, ACCEPTED, REJECTED, WITHDRAWN
}
```

### Repository Interfaces

Pure Kotlin interfaces that abstract data operations. The `data` layer provides concrete implementations. This inversion of control is what makes the domain layer testable without Android.

### Use Cases

Each use case is a **single-responsibility class** that encapsulates one business operation. ViewModels call use cases, never repositories directly.

| Use Case | What it does |
|---|---|
| `GetJobApplicationsUseCase` | Returns `Flow<List<JobApplication>>` |
| `SearchJobApplicationsUseCase` | Wraps FTS4 MATCH query |
| `GetApplicationStatsUseCase` | Combines multiple count flows into `ApplicationStats` |
| `ScheduleInterviewReminderUseCase` | Enqueues a WorkManager `OneTimeWorkRequest` |

---

## Presentation Layer

### Pattern: UDF (Unidirectional Data Flow)

```
UI Event ──→ ViewModel ──→ Use Case ──→ Repository ──→ Room
                ↑                                         |
                └─── StateFlow<ScreenState> ←─────────────┘
```

Each screen has three files:

| File | Role |
|---|---|
| `*State.kt` | Immutable data class holding all UI state |
| `*ViewModel.kt` | `HiltViewModel` — collects flows, maps to state, handles events |
| `*Screen.kt` | Composable — observes state via `collectAsStateWithLifecycle`, dispatches events |

### ViewModels → State example (Dashboard)

```kotlin
// DashboardState
data class DashboardState(
    val stats: ApplicationStats = ...,
    val upcomingInterviews: List<Interview> = emptyList(),
    val recentApplications: List<JobApplication> = emptyList(),
    val isLoading: Boolean = true
)

// ViewModel combines multiple flows
combine(statsFlow, interviewsFlow, appsFlow) { stats, interviews, apps ->
    DashboardState(stats, interviews, apps, isLoading = false)
}.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardState())
```

---

## Dependency Injection

**Hilt** manages all dependency lifecycles via three modules:

| Module | Provides |
|---|---|
| `DatabaseModule` | `JobTrackerDatabase` (Singleton), `JobApplicationDao`, `InterviewDao`, `ContactDao` |
| `RepositoryModule` | `@Binds` Impl → Interface for all 3 repositories (Singleton) |
| `AppModule` | `WorkManager` instance |

`@HiltAndroidApp` on `JobTrackerApplication` starts the Hilt component tree.  
`@HiltViewModel` on each ViewModel enables Hilt-aware ViewModel injection.  
`@HiltWorker` + `@AssistedInject` on `InterviewReminderWorker` enables Hilt injection inside WorkManager.

---

## Data Flow

Complete end-to-end flow for loading the dashboard:

```
MainActivity
  └─ NavGraph → DashboardScreen (Composable)
        └─ hiltViewModel() → DashboardViewModel
              ├─ GetApplicationStatsUseCase
              │     └─ JobApplicationRepository (interface)
              │           └─ JobApplicationRepositoryImpl
              │                 └─ JobApplicationDao.getCountByStatus()
              │                       └─ Room → SQLite → Flow<Int>
              ├─ GetUpcomingInterviewsUseCase
              │     └─ InterviewRepository → InterviewDao.getUpcomingInterviews()
              └─ GetJobApplicationsUseCase (recent 5)
                    └─ JobApplicationRepository → getAllApplications()

All 3 flows → combine() → StateFlow<DashboardState>
                                ↓
DashboardScreen collects via collectAsStateWithLifecycle()
                                ↓
Recomposition → StatCard grid + InterviewCard list + JobApplicationCard list
```

---

## Navigation

Navigation uses **Jetpack Navigation Compose** with a `NavHost` + `BottomNavBar`.

```
Screen.Dashboard        → /dashboard
Screen.Applications     → /applications
Screen.Interviews       → /interviews
Screen.Contacts         → /contacts
Screen.ApplicationDetail → /detail/{applicationId}        (Long arg)
Screen.AddEditApplication → /add-edit?applicationId={id}  (nullable String arg)
```

Start destination: `Screen.Dashboard`.

The `NavGraph` is mounted inside `MainActivity` with a `Scaffold` that hosts the `BottomNavBar`. The bottom bar shows on all 4 tab destinations and is hidden on detail/edit screens.

---

## Background Work & Notifications

`InterviewReminderWorker` is a `CoroutineWorker` scheduled by `ScheduleInterviewReminderUseCase` using:

```kotlin
OneTimeWorkRequestBuilder<InterviewReminderWorker>()
    .setInitialDelay(delay, TimeUnit.MILLISECONDS)
    .setInputData(workDataOf(
        KEY_COMPANY_NAME to ...,
        KEY_INTERVIEW_TYPE to ...,
        KEY_INTERVIEW_TIME to ...
    ))
    .addTag(TAG)
    .build()
```

The worker fires a **local notification** (via `NotificationCompat`) with a `BigTextStyle` message, creating the notification channel on Android 8.0+ automatically.

---

## UI / Design System

### Typography — Inter (Google Fonts)

Loaded via `androidx.compose.ui:ui-text-google-fonts`. Heavy/bold headers, Normal/Light body text for stark contrast.

```
Display/Headline  → ExtraBold / Bold
Title             → SemiBold / Medium
Body              → Normal / Light
Label             → Normal
```

### Color Palette (M3)

| Role | Light | Dark |
|---|---|---|
| Primary | Indigo `#6366F1` | Same |
| Secondary | Teal `#14B8A6` | Same |
| Tertiary | Amber `#F59E0B` | Same |
| Background | `#F8FAFC` | `#0F172A` (Slate) |
| Surface | `#FFFFFF` | `#1E293B` |

Status colors: `StatusBookmarked` (gray) → `StatusApplied` (blue) → `StatusInterview` (amber) → `StatusOffer`/`StatusAccepted` (green) → `StatusRejected` (red).

### Component Patterns

- **Cards**: `OutlinedCard` with `BorderStroke(1.dp, outlineVariant.copy(alpha=0.5f))`, zero elevation, transparent background.
- **Micro-animations**: `bounceClick()` Modifier (95% scale on press via `animateFloatAsState`), `animateContentSize()` on cards.
- **List entrance**: `AnimatedVisibility(fadeIn + slideInVertically)` on `LazyColumn`.
- **Empty states**: `EmptyStateView` with icon + title + subtitle.
- **Search**: `SearchTopBar` with animated collapse/expand behavior.

---

## Tools & Libraries

| Library | Version | Purpose |
|---|---|---|
| **Kotlin** | 1.9.22 | Language |
| **AGP** | 8.4.1 | Android Gradle Plugin |
| **Jetpack Compose BOM** | 2024.09.00 (Compose 1.7.x) | UI framework |
| **Material3** | via BOM | M3 components |
| **Hilt** | 2.50 | Dependency Injection |
| **Hilt Navigation Compose** | 1.1.0 | `hiltViewModel()` in Compose |
| **Navigation Compose** | 2.7.7 | Screen navigation |
| **Room** | 2.6.1 | SQLite ORM + FTS4 |
| **WorkManager** | 2.9.0 | Background interview reminders |
| **Coroutines + Flow** | 1.7.3 | Async + reactive streams |
| **Lifecycle (ViewModel + Compose)** | 2.8.6 | `collectAsStateWithLifecycle` |
| **Activity Compose** | 1.9.2 | `setContent {}` |
| **ui-text-google-fonts** | 1.7.6 | Inter font download |

---

## Key Concepts Covered

| Concept | Where it's implemented |
|---|---|
| **Clean Architecture** | 3 strict layers: `data` / `domain` / `presentation` |
| **Repository Pattern** | `domain/repository/` interfaces + `data/repository/` implementations |
| **Use Cases / Interactors** | `domain/usecase/` — one class per operation |
| **Dependency Inversion** | `RepositoryModule` binds `Impl` → `Interface` via Hilt `@Binds` |
| **UDF (Unidirectional Data Flow)** | `StateFlow<State>` in every ViewModel |
| **Reactive UI** | `Flow<T>` from Room → `StateFlow` → `collectAsStateWithLifecycle` |
| **FTS4 Full-Text Search** | `JobApplicationFtsEntity` + MATCH JOIN in `JobApplicationDao` |
| **Offline-First** | All data lives in Room; no network dependency |
| **WorkManager** | `InterviewReminderWorker` — background one-time scheduled task |
| **Local Notifications** | `NotificationCompat` with `BigTextStyle`, channel setup |
| **Hilt DI** | `@HiltAndroidApp`, `@HiltViewModel`, `@HiltWorker` |
| **Compose Navigation** | `NavHost`, typed routes, back stack management |
| **M3 Design System** | Color tokens, typography scale, shape tokens |
| **Custom Modifier** | `bounceClick()` — scale animation on press |
| **Google Fonts in Compose** | `GoogleFont` + `FontFamily` with multiple weights |
| **Room TypeConverters** | Enum ↔ String conversion for `ApplicationStatus` |
| **Mapper Pattern** | Separate mapper classes for Entity ↔ Domain conversions |
| **State Hoisting** | Screen Composables receive state + lambdas, never call VM directly |
| **`combine()` flows** | `DashboardViewModel` merges 3 independent flows into one state |
