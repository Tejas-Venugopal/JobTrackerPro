# JobTracker Pro — AI Copilot Instructions

This file provides grounding instructions for any AI assistant (GitHub Copilot, Cursor, Gemini, etc.) working on this codebase. Read this before writing any code.

---

## Project at a Glance

**JobTracker Pro** is a single-module Android app written entirely in **Kotlin + Jetpack Compose**. It tracks a user's job application pipeline. There is **no backend**, no API — all data lives in a local **Room SQLite** database.

---

## Non-Negotiable Architecture Rules

### 1. Three Layers — Do NOT cross them

| Layer | Package | What goes here |
|---|---|---|
| **Data** | `data/` | Room entities, DAOs, repository implementations, mappers, workers |
| **Domain** | `domain/` | Models, repository interfaces, use cases — **zero Android imports** |
| **Presentation** | `presentation/` | Composables, ViewModels, State classes |

- `domain/` must **never** import from `data/` or `presentation/`
- `presentation/` talks to `domain/` only — never touches `data/` directly
- A ViewModel calls **use cases**, never repositories or DAOs directly

### 2. One ViewModel per Screen

Every screen has exactly 3 files:
```
*Screen.kt    ← Composable UI only
*State.kt     ← Immutable data class (all UI state in one place)
*ViewModel.kt ← @HiltViewModel, collects flows, produces StateFlow<State>
```

### 3. UDF — Unidirectional Data Flow

```
User Action → ViewModel.onXxx() → Use Case → Repository → Room
                  ↑                                           |
                  └──── StateFlow<State> updated via copy() ←┘
```

- State is **always immutable** — use `.copy()` to update it
- Composables **only read state and dispatch events** — they never hold mutable state tied to business logic
- Use `collectAsStateWithLifecycle()` (NOT `collectAsState()`) for lifecycle safety

### 4. Use Cases are mandatory

Every action (read or write) goes through a use case:
- Add a field → add it to the domain model, entity, mapper, and use case
- New operation → create a new use case class in `domain/usecase/`
- Do NOT put business logic in ViewModels or Repositories

### 5. All DB queries return `Flow<T>`

DAOs always use `Flow` for reads. This allows Room to automatically push updates to the UI. One-shot writes (`insert`, `update`, `delete`) are `suspend fun`.

---

## Adding New Features — Checklist

When asked to add a new feature, follow this order:

```
1. [ ] Add/update domain model in domain/model/
2. [ ] Add/update Room entity in data/local/entity/
3. [ ] Add/update DAO query in data/local/dao/
4. [ ] Update mapper in data/mapper/
5. [ ] Add method to repository interface in domain/repository/
6. [ ] Implement it in data/repository/
7. [ ] Create use case in domain/usecase/
8. [ ] Inject use case into the relevant ViewModel
9. [ ] Update *State.kt and ViewModel logic
10.[ ] Update the Composable screen
```

---

## Dependency Injection Rules (Hilt)

- All modules live in `di/`
- `DatabaseModule` → provides Room DB and DAOs as `@Singleton`
- `RepositoryModule` → `@Binds` abstract class, maps interfaces to implementations
- `AppModule` → provides `WorkManager`
- New singletons go in the appropriate existing module — **don't create new DI modules** unless a new component category is introduced
- Background workers use `@HiltWorker` + `@AssistedInject`

```kotlin
// Correct ViewModel injection
@HiltViewModel
class MyViewModel @Inject constructor(
    private val myUseCase: MyUseCase
) : ViewModel()
```

---

## Compose UI Rules

### Component patterns to follow

```kotlin
// Cards: always OutlinedCard with crisp border, no elevation, transparent background
OutlinedCard(
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
    colors = CardDefaults.outlinedCardColors(containerColor = Color.Transparent),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
)

// Clickable cards: use bounceClick() from Modifiers.kt — never raw .clickable() on cards
modifier = Modifier.bounceClick(onClick = onClick).animateContentSize()

// Top bars: use TopAppBar (compact), NOT LargeTopAppBar
TopAppBar(title = { Text("Screen Name") })

// List appearance: AnimatedVisibility with fadeIn + slideInVertically
AnimatedVisibility(
    visible = true,
    enter = fadeIn(tween(600)) + slideInVertically(initialOffsetY = { it / 4 }, tween(600))
)
```

### Spacing standards

| Context | Value |
|---|---|
| Screen horizontal padding | `24.dp` |
| List item spacing | `20.dp` |
| Card internal padding | `20.dp` |
| Section spacing | `12.dp` minimum |

### Color usage

- Use **semantic M3 colors** (`MaterialTheme.colorScheme.primary`, `.surface`, etc.) — never hardcode hex values in Composables
- Status-specific colors (`StatusApplied`, `StatusOffer`, etc.) are defined in `theme/Color.kt`
- For dark/light mode: rely on the M3 `colorScheme` tokens — never check `isSystemInDarkTheme()` directly in components

### Typography

- Font family: **Inter** (loaded from Google Fonts)
- Headers: `titleLarge`, `titleMedium` → SemiBold/Bold weights
- Body: `bodyMedium`, `bodySmall` → Normal/Light weights
- Labels: `labelMedium`, `labelSmall`

---

## Navigation Rules

Routes are defined as a **sealed class** in `navigation/Screen.kt`. Do not hardcode route strings:

```kotlin
// Adding a new screen
object MyNewScreen : Screen("my_new_screen")

// With arguments
object MyDetailScreen : Screen("detail/{itemId}") {
    fun createRoute(id: Long) = "detail/$id"
}
```

Register new destinations in `NavGraph.kt`. The bottom nav bar shows only for the 4 main tabs — detail and form screens do NOT appear in the bottom nav.

---

## Database Rules

- **Do NOT** change the `DATABASE_NAME` or version without adding a `Migration`
- Room database version is currently `1`
- `ApplicationStatus` is stored as its `name` String in the DB — the `Converters.kt` TypeConverter handles this
- FTS4 search uses `job_applications_fts` virtual table — add new searchable fields there if needed

---

## WorkManager Rules

- Only use `OneTimeWorkRequest` (no periodic work needed currently)
- Always tag work with a consistent string (e.g., `InterviewReminderWorker.TAG`)
- Pass data via `workDataOf()` — keep payloads small (IDs, timestamps, strings only)
- Cancel existing work before rescheduling using the tag

---

## What NOT To Do

| ❌ Don't | ✅ Do instead |
|---|---|
| Import Room in `domain/` | Use repository interfaces |
| Call DAO from ViewModel | Call a use case |
| Use `MutableState` for data from DB | Use `StateFlow` + `collectAsStateWithLifecycle` |
| Use `ElevatedCard` or `elevation` on cards | Use `OutlinedCard` with `1.dp` border |
| Use `LargeTopAppBar` | Use compact `TopAppBar` |
| Hardcode colors in Composables | Use `MaterialTheme.colorScheme.*` |
| Add Android imports to `domain/` | Keep domain pure Kotlin |
| Use `LaunchedEffect` for business logic | Use `ViewModel` + use cases |
| Share ViewModel across screens | Each screen has its own VM |

---

## File Naming Conventions

| Type | Convention | Example |
|---|---|---|
| Screen | `*Screen.kt` | `DashboardScreen.kt` |
| State | `*State.kt` | `DashboardState.kt` |
| ViewModel | `*ViewModel.kt` | `DashboardViewModel.kt` |
| Use Case | `*UseCase.kt` | `GetJobApplicationsUseCase.kt` |
| Entity | `*Entity.kt` | `JobApplicationEntity.kt` |
| Mapper | `*Mapper.kt` | `JobApplicationMapper.kt` |
| Repository impl | `*RepositoryImpl.kt` | `JobApplicationRepositoryImpl.kt` |
| Worker | `*Worker.kt` | `InterviewReminderWorker.kt` |
