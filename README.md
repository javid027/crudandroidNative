# TaskFlow (`crudandroidNative`)

A native Android application built with **Kotlin** and **Jetpack Compose (Material 3)** featuring a task management CRUD workflow, a smart counter, a live dashboard, and customizable profile & theme settings.

---

## Screenshots

| Dashboard | Task Manager | Create / Edit Task |
| :---: | :---: | :---: |
| <img src="docs/screenshots/01-home.png" alt="Dashboard" width="240" /> | <img src="docs/screenshots/02-tasks.png" alt="Task Manager" width="240" /> | <img src="docs/screenshots/03-create-task.png" alt="Create Task Sheet" width="240" /> |

| Smart Counter | Profile & Settings | Dark Mode |
| :---: | :---: | :---: |
| <img src="docs/screenshots/04-counter.png" alt="Smart Counter" width="240" /> | <img src="docs/screenshots/05-profile.png" alt="Profile & Settings" width="240" /> | <img src="docs/screenshots/06-tasks-dark.png" alt="Dark Mode Tasks" width="240" /> |

---

## Features

- **Dashboard (`Home`)**
  - Personalized welcome banner and quick-action buttons (`New Task`, `All Tasks`).
  - Live summary cards for **Pending Tasks**, **Completed Tasks**, and **Counter** value.
  - Animated overall task completion progress bar.
  - **Priority Focus** list highlighting top pending tasks with inline completion toggle, edit, and delete actions.

- **Task Manager (`Tasks` — Full CRUD)**
  - **Create & Update:** Material 3 `ModalBottomSheet` editor with required title validation, optional description, priority selector (`High`, `Medium`, `Low`), and category chips (`Work`, `Personal`, `Study`, `Health`, `Other`).
  - **Read, Search & Organize:** Real-time search across title, description, and category; filter chips (`All`, `Active`, `Completed`) with live counts; sorting (`Newest`, `Priority`, `Title`); and smooth list item animations.
  - **Delete & Bulk Clear with Undo:** Single-task delete and `"Clear completed"` TopAppBar action with Snackbar **Undo** recovery.
  - **Local Persistence:** Tasks are persisted locally across app restarts via `SharedPreferencesTaskStorage` (`org.json`), with first-launch sample tasks seeded automatically.

- **Smart Counter (`Counter`)**
  - Unidirectional Data Flow (UDF) backed by `CounterViewModel` and `StateFlow`.
  - Animated counter transitions, selectable step increments (`±1`, `±5`, `±10`), session adjustment count, zero-floor validation banner, and reset.

- **Profile & Appearance (`Profile`)**
  - Monogram avatar generated from the user's initials.
  - Editable display name and role/bio with validation and Snackbar feedback.
  - Live theme switcher (`System`, `Light`, `Dark`), also accessible from the TopAppBar quick-toggle icon.

- **Navigation & Bottom Bar**
  - Rounded, elevated Material 3 `NavigationBar` with filled/outlined active/inactive icons, state preservation across tabs, and a live pending-task count badge on the **Tasks** tab.
  - Contextual `ExtendedFloatingActionButton` (`New Task`) on the **Tasks** tab.

---

## Tech Stack

- **Language:** Kotlin `2.2.10`
- **UI:** Jetpack Compose (BOM `2026.02.01`), Material 3, Material Icons Extended
- **Navigation:** `androidx.navigation:navigation-compose` (`2.10.2`)
- **Architecture & State:** MVVM / UDF with `ViewModel`, `StateFlow`, and `collectAsStateWithLifecycle` (`lifecycle-viewmodel-compose` `2.10.0`)
- **Build & SDK:**
  - Gradle `9.6.0` / Android Gradle Plugin `9.4.1`
  - `minSdk = 26`, `compileSdk = 37`, `targetSdk = 37`
  - Java `11` compatibility

---

## Project Structure

```text
app/src/
├── main/
│   ├── java/com/app/crudandroidNative/
│   │   ├── MainActivity.kt
│   │   ├── data/
│   │   │   ├── Task.kt
│   │   │   └── TaskStorage.kt
│   │   └── ui/
│   │       ├── MainAppScreen.kt
│   │       ├── navigation/Screen.kt
│   │       ├── home/HomeScreen.kt
│   │       ├── tasks/
│   │       │   ├── TasksScreen.kt
│   │       │   └── TasksViewModel.kt
│   │       ├── counter/
│   │       │   ├── CounterScreen.kt
│   │       │   └── CounterViewModel.kt
│   │       ├── profile/
│   │       │   ├── ProfileScreen.kt
│   │       │   └── ProfileViewModel.kt
│   │       └── theme/
│   │           ├── Color.kt
│   │           ├── Theme.kt
│   │           └── Type.kt
│   └── res/values/strings.xml
├── test/java/com/app/crudandroidNative/
│   ├── TasksViewModelTest.kt
│   ├── CounterAndProfileViewModelTest.kt
│   └── ExampleUnitTest.kt
└── androidTest/java/com/app/crudandroidNative/
    └── ExampleInstrumentedTest.kt
```

---

## Getting Started

1. Open `d:\AndroidWorkspace\crudandroidNative` in **Android Studio** (or ensure `local.properties` points to your local Android SDK).
2. Sync Gradle and run the `app` configuration on an emulator or physical device (Android 8.0 / API 26+).

### Useful Gradle Commands (Windows PowerShell)

```powershell
# Run local unit tests
.\gradlew.bat testDebugUnitTest

# Build debug APK
.\gradlew.bat assembleDebug
```
