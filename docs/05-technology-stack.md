# 05 — Technology Stack and Architecture Baseline

| Field | Value |
|---|---|
| Project | FitTrack |
| Document ID | FT-DOC-005 |
| Version | 0.1.1-draft |
| Date | 2026-12-14 |
| Status | Proposed baseline; verify compatibility at project creation |

## 1. Technology decision summary

FitTrack will be a native Android application written in Kotlin. Jetpack Compose will provide the UI. The app will use a layered architecture with MVVM, unidirectional data flow, repositories and a domain/use-case layer where that layer adds clear value. Room will persist structured records locally and DataStore will store small preferences.

The application will remain single-user and local-first for the MVP. No network backend is required.

## 2. Selected stack

| Concern | Selected technology | Reason / usage |
|---|---|---|
| Platform | Native Android | Direct access to Android UI, sensors and permission APIs. |
| Language | Kotlin | Primary implementation language; null-safety, coroutines and Android ecosystem support. |
| Coding agent | OpenAI Codex | Primary AI-assisted implementation partner; must follow repository instructions, work in small scopes and report executed checks. |
| Editor | VS Code or another preferred code editor (optional) | Used to inspect and edit Kotlin, Gradle and Markdown files. The project must not depend on IDE-specific project metadata. |
| Android tooling | Official Android CLI | Installs/manages the Android SDK, scaffolds projects, manages virtual devices, builds, installs, runs and inspects Android apps from the terminal. |
| Build execution | Gradle Wrapper (`gradlew.bat` on Windows) | Reproducible project builds and tests without an IDE. |
| UI toolkit | Jetpack Compose | Declarative, reusable Kotlin UI; supports Material 3. |
| Design system | Material 3 | Standard components, themes, typography, accessibility and dynamic color. |
| Navigation | Navigation 3 stable line | Compose-oriented navigation for a multi-screen app; use stable release only. |
| Architecture | Layered architecture + MVVM + UDF | Separates UI state, business rules and data access. |
| Local database | Room 2.x stable line (baseline candidate 2.8.5) | Structured relational storage, compile-time query checks and migrations. |
| Preferences | DataStore Preferences | Small settings such as units, goals and enabled preferences. |
| Async work | Kotlin Coroutines + Flow | Main-safe asynchronous work and observable data streams. |
| Lifecycle | AndroidX Lifecycle / ViewModel | Screen state holders and lifecycle-aware collection. |
| Dependency injection | Hilt, subject to compatible stable plugin/toolchain versions | Constructor injection and replaceable dependencies for tests. |
| Background work | WorkManager | Deferrable reconciliation/export/maintenance tasks; not exact-time alarms. |
| Step tracking | Google Play services Recording API on compatible devices; source adapter abstraction | Battery-efficient on-device step recording. Validate support and permissions on target phones. |
| Health interoperability | Health Connect stable SDK, planned as a later integration | Standardized access to compatible steps, weight, sleep, exercise and nutrition records. |
| Sleep estimate | Android UsageStatsManager / UsageEvents | Query screen-interactive and screen-non-interactive events after user grants Usage Access. |
| Unit testing | JUnit + kotlinx-coroutines-test | Test use cases, calculations, ViewModels and Flows. |
| UI testing | Compose UI Testing | Test important user workflows and navigation. |
| Database testing | Room in-memory database tests | Verify DAO, repository and migration behavior. |
| Static checks | Android Lint + ktlint (Detekt optional after baseline) | Catch Android issues and enforce consistent Kotlin style. |
| Build | Gradle Kotlin DSL + Version Catalog | Reproducible build configuration and centralized dependency versions. |
| Version control | Git + GitHub | Branches, commits, pull requests, issues and release tags. |
| CI | GitHub Actions | Run build, unit tests and lint on pull requests. |
| Charts | Compose Canvas or a small maintained chart library after evaluation | Avoid locking the MVP to a large visualization dependency. |

## 3. Version policy (verified 2026-12-14)

The following stable versions were visible in official release documentation at the preparation date. They are a starting baseline, not a reason to upgrade blindly. Before creating the project, verify that the Android Gradle Plugin, Gradle wrapper, Kotlin plugin, Compose compiler/plugin, JDK and all AndroidX libraries are mutually compatible.

| Component | Stable baseline visible on 2026-12-14 | Decision |
|---|---:|---|
| Kotlin | 2.5.0 | Use the latest stable Kotlin release compatible with the selected Android toolchain. |
| Android Gradle Plugin | 9.5.3 | Use the compatible Gradle wrapper and JDK; the project must build from the command line without an IDE. |
| Compose UI/Foundation | 1.13.1 | Prefer the Compose BOM to align Compose artifacts. |
| Material 3 | 1.5.0 | Use stable Material 3 components. |
| Navigation 3 | 1.2.2 | Use stable Navigation 3; avoid alpha artifacts for MVP. |
| AndroidX Lifecycle | 2.11.1 | Use ViewModel and lifecycle-aware APIs. |
| Room 2.x | 2.8.5 | Prefer the mature Android Room artifact for an Android-only app; evaluate Room 3 separately only if a multiplatform need appears. |
| DataStore Preferences | 1.3.0 | Use for small settings, not relational records. |
| Health Connect | 1.1.0 stable | Add only when Health Connect interoperability is implemented; do not adopt the alpha line for the MVP without a specific need. |

**Version-control rule:** Put all plugin and library versions in `gradle/libs.versions.toml`. Do not use dynamic versions such as `+`, and do not update major dependencies in an unrelated feature branch. Record intentional upgrades in a maintenance pull request and update the build/tests.

## 4. Android SDK baseline

- **Proposed `minSdk`: API 28 (Android 9).** Health Connect availability is documented for Android 9/API 28 or higher with Google Play services, and the screen-interactive/non-interactive UsageEvents used by the inactivity estimate were added in API 28. This is a practical MVP baseline, not a statement that every API 28 device supports all optional integrations.
- **`compileSdk`:** latest stable Android SDK installed and supported by the selected Android Gradle Plugin at project creation.
- **`targetSdk`:** current target required by Google Play at the time of release (or current stable target for private distribution). Re-check Play policy before publishing.
- **Device testing:** at minimum, test API 28 or the actual minimum supported device and a current Android version. Test automatic step integration and Usage Access on physical hardware, not only an emulator.

Devices without compatible Google Play services, Health Connect or step hardware must still be able to use workout logging and manual metric entry.

## 5. Architecture

### 5.1 Architectural style

Use the following dependency direction:

```mermaid
flowchart TD
    UI[Presentation: Compose Screens] --> VM[ViewModels / UI State]
    VM --> DOMAIN[Domain: Use Cases and Business Rules]
    DOMAIN --> REPO[Repository Interfaces]
    REPO --> DATA[Data Implementations]
    DATA --> ROOM[Room DAOs / Database]
    DATA --> PREF[DataStore]
    DATA --> PLATFORM[Android Platform Adapters]
    PLATFORM --> STEP[Step APIs / Health Connect]
    PLATFORM --> USAGE[UsageStatsManager]
```

Rules:

1. Compose screens render immutable UI state and forward user actions.
2. ViewModels coordinate screen behavior and expose state via `StateFlow` or an appropriate observable state holder.
3. ViewModels do not call Room DAOs, `UsageStatsManager` or step APIs directly.
4. Repositories provide the source of truth and hide whether data is local, imported or device-derived.
5. Use cases contain meaningful business operations such as `CreateWorkoutTemplate`, `CompleteWorkoutSession`, `GetDailyStepSummary` and `CalculateInactivityEstimate` when the logic is reused or substantial.
6. Platform APIs are wrapped in adapters so unit tests can use fakes.
7. The domain layer must not depend on Compose or Android UI classes.
8. Start with one Gradle app module and feature-oriented packages. Split into Gradle modules only when a stable boundary or build-time benefit justifies it.

### 5.2 Suggested source structure

```text
app/src/main/java/com/fittrack/app/
├── app/                    # Application class and app-level setup
├── core/
│   ├── common/             # Shared result, dispatchers, date/time helpers
│   ├── designsystem/       # Theme, typography, shared UI components
│   ├── navigation/         # Navigation keys, destinations and setup
│   └── database/           # Room database configuration and migrations
├── data/
│   ├── local/              # Entities, DAOs, local data sources
│   ├── repository/         # Repository implementations
│   ├── preferences/        # DataStore implementation
│   └── platform/           # Step and UsageStats adapters
├── domain/
│   ├── model/              # Domain models
│   ├── repository/         # Repository interfaces
│   └── usecase/            # Reusable application/business operations
├── feature/
│   ├── dashboard/
│   ├── exercise/
│   ├── workout/
│   ├── schedule/
│   ├── activity/
│   ├── sleep/
│   ├── weight/
│   ├── nutrition/
│   ├── progress/
│   └── settings/
└── di/                     # Dependency injection modules
```

This structure is a logical starting point. Create packages when their first source files are introduced; do not create empty packages for every future feature.

## 6. Data and persistence strategy

### Room

Use Room for relational, historical and queryable data: exercises, workout templates, template exercises, weekly schedule, workout sessions, exercise logs, set logs, body-weight entries, food entries, daily step summaries and sleep estimates.

Use foreign keys and explicit deletion/archive policies. Prefer archiving master records that are referenced by historical sessions. Store database schema snapshots and add migration tests when schema versions change.

### DataStore

Use DataStore for small preferences: preferred display unit, step goal, calorie goal, sleep-window preference, theme and feature-enabled settings. Do not store workouts or logs in DataStore.

### Units and time

- Canonical weight storage: integer grams (`Long`) or another exact, documented base-unit representation.
- Calorie storage: integer kcal.
- Steps and repetitions: integer counts.
- Timestamps: use `Instant`/epoch-based instants; retain local date and relevant zone information for daily aggregation.
- Keep display formatting separate from stored values.

### Backup/export

MVP export should be user-initiated. Prefer versioned JSON for a full-fidelity backup and CSV for spreadsheet-friendly tables if time allows. Define schema version, units, timestamps, source labels and import rules before implementing import. Do not silently transmit data to a server.

## 7. Step tracking design

### Proposed strategy

Introduce a `StepDataSource` interface and implement one source at a time. The initial candidate is the Google Play services Recording API for battery-efficient, on-device step recording on compatible devices. The API requires `ACTIVITY_RECOGNITION`; its data is available only while a recording subscription is active and the documented accessible window is up to 10 days. Therefore, the app must retrieve/reconcile data regularly and persist daily summaries in Room.

Health Connect is the planned interoperability layer for a later release. If/when it is used to read cumulative steps, use Health Connect aggregation rather than summing raw records from multiple origins, because overlapping sources can otherwise double count.

### Source fallback

1. Automatic supported source available and permission granted: display the collected/aggregated total and its source.
2. Source unavailable or permission denied: offer manual daily step entry.
3. Source data missing: show unavailable/partial status, not a fabricated zero.
4. Never add Recording API and Health Connect totals together without a documented reconciliation strategy.

A short technical spike must confirm the Recording API behavior on the actual target phone before this source is committed as the MVP implementation.

## 8. Sleep-inactivity design

Use `UsageStatsManager`/`UsageEvents` to query only the screen-interactive and screen-non-interactive events needed to estimate an overnight phone-inactivity interval. Android requires the user to grant Usage Access through Settings; this is not an ordinary runtime permission dialog.

Privacy and correctness rules:

- Do not query or store package/application names for this feature.
- Do not claim screen-off time proves the user was asleep.
- Use the user's configurable overnight window and conservative interval rules.
- Keep the estimate editable and store `source = PHONE_INACTIVITY_ESTIMATE` and `isUserCorrected`.
- If events are missing, access is revoked or the device behaves unexpectedly, provide manual entry.
- Do not rely on exact-time WorkManager execution. Reconcile the previous night's range when the app next runs or when a user opens the feature.

The feature should remain behind a clear opt-in until tested on physical devices from the supported range. If reliability is not acceptable, ship manual sleep intervals first and defer automatic estimation.

## 9. Calories and weight design

- MVP calorie intake is manual. A food entry includes a name, kcal value and consumed date/time.
- The app must distinguish daily intake from any imported/estimated expenditure.
- Do not calculate calories burned from steps with an arbitrary multiplier.
- Body weight is manually entered in the MVP. Health Connect read/write is a later option and must include source and duplicate/conflict handling.
- Display averages and trends with units, date ranges and clear empty states.

## 10. Dependency injection and code quality

Use constructor injection. Hilt is the recommended DI candidate once the Gradle/Kotlin compatibility is verified. Prefer small, explicit interfaces at platform boundaries. Avoid service locators and global mutable state.

Adopt:

- Official Kotlin coding conventions.
- PascalCase types and composables; camelCase functions/properties; UPPER_SNAKE_CASE constants.
- `*Screen`, `*ViewModel`, `*UiState`, `*Repository`, `*UseCase`, `*Dao`, `*Entity` suffixes where appropriate.
- Immutable UI state and one-way event flow.
- No `!!` without a documented invariant; prefer safe types and validation.
- No business logic inside composables or database entities.
- No broad catch-all exception swallowing; map expected failures to explicit results and log actionable diagnostics without sensitive data.

## 11. Testing stack and quality gates

| Test level | Tools / method | What to verify |
|---|---|---|
| Unit | JUnit, kotlinx-coroutines-test, fakes | Use cases, calculations, validation, ViewModels and state transitions. |
| Repository/integration | Room in-memory DB, fake platform sources | DAO queries, transactions, repository mapping, deduplication and migrations. |
| UI | Compose UI Testing | Core screens, form validation, navigation, empty/permission states and primary user journeys. |
| Device/manual | Physical Android phone and emulator matrix | Sensor availability, Recording API, Usage Access, permission revocation, battery behavior and time changes. |
| Static analysis | Android Lint, ktlint; Detekt optional | Android correctness and consistent Kotlin style. |
| Performance | Android Macrobenchmark where useful | Startup and key screen rendering. |

Minimum pull-request checks:

1. Gradle build succeeds.
2. Unit tests pass.
3. Android Lint passes (or has reviewed, documented baseline exceptions).
4. Kotlin formatting/lint check passes.
5. Tests related to modified repositories/DAOs/ViewModels are included.
6. `git diff` is reviewed for unrelated edits, secrets, debug code and accidental data loss.

## 12. Git and CI strategy

- `main` contains verified, releasable code.
- Use short-lived branches such as `feature/FT-001-exercise-library`, `fix/FT-023-set-validation` and `docs/update-srs`.
- Use Conventional Commit messages: `feat(workout): add session logging`, `fix(steps): prevent duplicate daily totals`, `test(schedule): cover rest day assignment`.
- Open a pull request for each feature/bug fix; review the diff and test evidence before merge.
- Never commit secrets, signing keys, personal health exports or local configuration.
- Use GitHub Actions to run build, unit tests, lint and formatting checks on pull requests.
- Tag releases using Semantic Versioning (for example, `v0.1.0`, `v0.2.0`, `v1.0.0`).

## 13. Development environment (no Android Studio)

The project owner has explicitly chosen not to use Android Studio. The supported workflow is terminal-first and agent-assisted:

- **Coding agent:** OpenAI Codex, operating inside the project repository.
- **Editor:** VS Code is the suggested lightweight editor, but it is optional. Another editor may be used as long as it does not become a build dependency.
- **Android tooling:** Official Android CLI for SDK setup, project scaffolding, virtual-device management, builds, installation, run and inspection workflows.
- **Build system:** Gradle Wrapper committed to Git; use `gradlew.bat` from PowerShell on Windows.
- **JDK:** A JDK version compatible with the selected Android Gradle Plugin and Gradle versions. Verify with `java -version`; do not assume the JDK bundled with Android Studio exists.
- **Version control:** Git installed and configured; GitHub repository with Issues, Projects and pull requests.
- **Device testing:** At least one physical Android phone connected through USB debugging for sensor, step collection and Usage Access validation.
- **Emulator:** Optional; install and create an AVD through Android CLI if the computer supports hardware virtualization.

**Editor limitation:** VS Code is an editor, not a full Android IDE. Gradle's own documentation describes its VS Code Gradle extension as supporting Java Gradle projects but not Android projects. We will therefore run Android builds, tests, SDK management and device commands through Android CLI/Gradle in the terminal, rather than relying on VS Code Android project integration.

**Windows-first setup sequence:**

1. Verify Git and Java with `git --version` and `java -version`.
2. Install the official Android CLI using the current Windows instructions in the Android CLI download guide. The official guide lists `winget install --id Google.AndroidCLI` as an installation option.
3. Run `android --version` and `android init`; inspect `android --help` and `android info`.
4. Use `android sdk list` and `android sdk install` to install the SDK platform, platform tools, build tools and emulator packages required by the chosen project template/toolchain. Accept the required Android SDK licenses.
5. Create the starter Compose project with `android create` after reviewing available templates. Do not guess template names or SDK package versions; inspect the installed CLI help and available packages first.
6. Open the generated project folder in VS Code (or the selected editor) and initialize Git.
7. Build and test using the project's Gradle Wrapper. Install/run on a connected physical device; configure an emulator through Android CLI if needed.
8. Add the Android CLI and build/test commands to `AGENTS.md` so Codex uses the same repeatable workflow.

The Android CLI is a relatively new toolchain entry point, so pin/record its version for the setup session and confirm commands against its current official reference. Do not make the IDE a prerequisite for builds or CI.

Do not start with Firebase, a backend, an account service or analytics SDK. Add a remote service only after a documented requirement justifies the complexity and privacy implications.

## 14. Official references

The following official sources were checked on 2026-12-14. Re-check release versions and policy before implementation/release because Android tooling and platform requirements change.

1. [Android architecture recommendations](https://developer.android.com/topic/architecture/recommendations) — layered architecture, repositories, Compose, UDF and testing guidance.
2. [Compose UI architecture](https://developer.android.com/develop/ui/compose/architecture) — events, ViewModels and immutable UI state.
3. [Room persistence library](https://developer.android.com/training/data-storage/room) — local relational storage and database components.
4. [DataStore](https://developer.android.com/topic/libraries/architecture/datastore) — preferences and small typed data.
5. [Recording API](https://developer.android.com/health-and-fitness/recording-api) — battery-efficient on-device step recording, permission and retention behavior.
6. [Health Connect getting started](https://developer.android.com/health-and-fitness/health-connect/get-started) — Android-version differences and SDK integration.
7. [Health Connect read data](https://developer.android.com/health-and-fitness/health-connect/read-data) — reading data and aggregating cumulative steps to avoid double counting.
8. [Health Connect data types](https://developer.android.com/health-and-fitness/health-connect/data-types) — supported record types and permissions.
9. [UsageStatsManager API reference](https://developer.android.com/reference/android/app/usage/UsageStatsManager) — querying usage events and required Usage Access.
10. [UsageEvents.Event API reference](https://developer.android.com/reference/android/app/usage/UsageEvents.Event) — screen-interactive/non-interactive event definitions.
11. [Kotlin release process](https://kotlinlang.org/docs/releases.html) — stable language releases.
12. [Android Gradle Plugin API reference](https://developer.android.com/reference/tools/gradle-api) — current AGP release line.
13. [Compose release notes](https://developer.android.com/jetpack/androidx/releases/compose) — stable Compose and Material 3 releases.
14. [Navigation 3 release notes](https://developer.android.com/jetpack/androidx/releases/navigation3) — stable Navigation 3 line.
15. [Room release notes](https://developer.android.com/jetpack/androidx/releases/room) — stable Room 2.x line.
16. [Health Connect release notes](https://developer.android.com/jetpack/androidx/releases/health-connect) — stable Health Connect SDK line.
17. [Android CLI overview](https://developer.android.com/tools/agents/android-cli) — terminal-first Android development and agent workflows.
18. [Android CLI installation](https://developer.android.com/tools/agents/android-cli/download) — Windows installation options.
19. [Android CLI command reference](https://developer.android.com/tools/agents/android-cli/commands) — SDK, project, build, emulator and device commands.
20. [Build Android apps from the command line](https://developer.android.com/build/building-cmdline) — Gradle Wrapper build/install workflow.
21. [Gradle in IDEs](https://docs.gradle.org/current/userguide/gradle_ides.html) — VS Code Gradle integration limitations for Android projects.
22. [Java versions in Android builds](https://developer.android.com/build/jdks) — JDK selection for Android builds.
