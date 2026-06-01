# JobTracker Pro - Complete Project Summary

## 1. Project Overview
JobTracker Pro is an offline-first Android application acting as a command center for job hunting. It empowers users to track job applications, manage contacts, and schedule interviews. The project emphasizes modularity, testability, and responsiveness.

## 2. Architectural Concept: Clean Architecture
The application is built using a strict Clean Architecture pattern to separate concerns and ensure maintainability. The codebase is organized into three primary layers:

### A. Presentation Layer (UI & ViewModels)
- **UI Framework:** Jetpack Compose is used for building a declarative, reactive UI. 
- **State Management (UDF):** Unidirectional Data Flow (UDF) is strictly enforced. Each screen has a corresponding ViewModel (e.g., `ApplicationsViewModel`) and a single State object (e.g., `ApplicationsState`).
- **Events:** User actions (clicks, text input) are passed to the ViewModel as function calls (e.g., `onSearchQueryChange`). The ViewModel processes these events, executes necessary business logic (via UseCases), and updates a private `MutableStateFlow`. The UI observes this as an immutable `StateFlow` and recomposes automatically when the state changes.
- **Navigation:** Jetpack Navigation Compose is used, structured with a `NavGraph` and `BottomNavBar`.

### B. Domain Layer (Business Logic)
- **Use Cases (Interactors):** Represents individual business actions (e.g., `GetJobApplicationsUseCase`, `SearchJobApplicationsUseCase`, `ScheduleInterviewReminderUseCase`). They orchestrate data flow and keep ViewModels lean.
- **Models:** Core business objects (e.g., `JobApplication`, `Interview`, `Contact`, `ApplicationStatus`) reside here. They are completely independent of any Android framework or database implementation.
- **Repository Interfaces:** The Domain layer defines repository interfaces (e.g., `JobApplicationRepository`), leaving the implementation to the Data layer. This is an application of the Dependency Inversion Principle.

### C. Data Layer (Data Sources & Repositories)
- **Repositories:** Concrete implementations of Domain interfaces (e.g., `JobApplicationRepositoryImpl`). They act as the single source of truth for the application's data.
- **Local Storage:** Room Database is used for local persistence.
- **Search Optimization:** Room is configured with FTS4 (Full-Text Search) using `JobApplicationFtsEntity` to ensure highly efficient and fast search capabilities.
- **Mapping:** Data layer Entities (e.g., `JobApplicationEntity`) are mapped to Domain models using explicit Mappers (e.g., `JobApplicationMapper.kt`).
- **Background Tasks:** WorkManager is used (`InterviewReminderWorker`) to handle scheduled background notifications for upcoming interviews.

## 3. Data Flow
1. **Fetch/Observe Data:** The UI calls the ViewModel, which invokes a UseCase (e.g., `GetJobApplicationsUseCase`). The UseCase requests data from the Repository. The Repository queries the Room DAO, which returns a `Flow<List<Entity>>`. The Repository maps these Entities to Domain models and returns a `Flow<List<DomainModel>>`. The ViewModel collects this flow and updates the `StateFlow`, which in turn triggers a UI recomposition.
2. **Modify Data (Create/Update/Delete):** The user triggers an event (e.g., "Add Application"). The UI calls a ViewModel method. The ViewModel invokes an "Add" UseCase, which passes a Domain model to the Repository. The Repository maps it to an Entity and inserts it into the Room database via the DAO. Any active `Flow` observing that database table automatically emits the new data, creating a reactive cycle that automatically updates the UI.

## 4. Key Technologies
- **Language:** Kotlin
- **UI Toolkit:** Jetpack Compose
- **Architecture:** Clean Architecture + MVVM / MVI-like State Management
- **Dependency Injection:** Dagger Hilt
- **Asynchronous Programming:** Kotlin Coroutines & Flow
- **Local Database:** Room (with FTS4)
- **Background Work:** WorkManager
