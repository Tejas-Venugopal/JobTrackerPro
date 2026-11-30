# JobTracker Pro

An offline-first Android app for tracking job applications, interviews, and recruiter contacts — built with **Kotlin**, **Jetpack Compose**, and **Clean Architecture**.

## Features

- **Dashboard:** Gradient hero header, custom Canvas pipeline health ring, live stat counters, and company quick-pills.
- **Applications:** 4-stage progress cards (`Applied → In review → Interview → Offer`), status filter pills, and instant **Room FTS4** full-text search.
- **Interviews:** Next-interview countdown card (`days | hours | min`), Upcoming/Past tabs, and **WorkManager** reminder notifications.
- **Contacts & Details:** Linked recruiter/interviewer contacts, notes, salary/location metadata, and add/edit forms.
- **Modern Material 3 UI:** Light & dark themes, floating pill bottom navigation, and spring press animations.

## Architecture

Strict 3-layer **Clean Architecture** with **UDF (`Flow` → `StateFlow`)**:

- **`domain/`** — Pure Kotlin models, repository interfaces, and single-responsibility use cases (zero Android imports).
- **`data/`** — Room database (`job_applications`, `job_applications_fts` FTS4, `interviews`, `contacts`), mappers, repository implementations, and `InterviewReminderWorker`.
- **`presentation/`** — Jetpack Compose screens, `@HiltViewModel` state holders, Material 3 theme, and Navigation Compose.

## Tech Stack

- **Language & Async:** Kotlin, Coroutines & Flow
- **UI:** Jetpack Compose (Material 3), Navigation Compose, Inter (Google Fonts)
- **DI:** Dagger Hilt (`@HiltAndroidApp`, `@HiltViewModel`, `@HiltWorker`)
- **Storage & Background:** Room + FTS4, WorkManager
- **SDK:** `minSdk 26` · `compileSdk 34` · `targetSdk 34`

## Build & Run

```bash
./gradlew assembleDebug
```

Requires **JDK 17** and **Android SDK 34**.

<img width="748" height="1610" alt="image" src="https://github.com/user-attachments/assets/5574ceca-6de0-4ab2-9003-4e39393bcfab" />

<img width="748" height="1610" alt="image" src="https://github.com/user-attachments/assets/86ad614c-dcdf-4a03-a7cd-1844c2132e1f" />
