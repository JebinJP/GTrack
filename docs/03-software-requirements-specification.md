# 03 — Software Requirements Specification (SRS)

| Field | Value |
|---|---|
| Project | FitTrack |
| Document ID | FT-DOC-003 |
| Version | 0.1.0-draft |
| Date | 2026-12-14 |
| Status | Draft for approval |
| Standard basis | Lightweight IEEE-style SRS structure for a solo project |

## 1. Introduction

### 1.1 Purpose

This SRS defines the functional behavior, quality requirements, constraints and acceptance conditions for the FitTrack Android application. It is the baseline for design, implementation, test cases and change control.

### 1.2 Scope

FitTrack enables one user to manage a personal exercise library, create workout templates, schedule training, record completed gym sessions, track body weight and calorie intake, view daily step totals, estimate overnight phone inactivity, and review basic progress trends.

The application is local-first. The MVP does not require account registration or a remote backend. Automated tracking is conditional on supported Android capabilities and user permissions.

### 1.3 Definitions

| Term | Definition |
|---|---|
| Exercise | A named movement, such as Bench Press or Squat. |
| Workout template | A reusable ordered list of exercises and optional targets. |
| Workout session | A dated instance of training that the user actually performed. |
| Exercise log | The record of one exercise within a workout session. |
| Set log | One set's repetitions and load, or other supported set details. |
| Step source | The Android API or sensor source from which step data is obtained. |
| Phone-inactivity estimate | An interval inferred from screen non-interactive to interactive events; not a measurement of sleep. |
| Manual record | A value directly entered or corrected by the user. |
| Imported record | A value obtained from an Android health/activity source. |
| Kcal | Kilocalorie, the energy unit used for food-calorie logging. |

### 1.4 Intended audience

The document is intended for the project owner/developer, Codex or other coding assistants, reviewers, and anyone validating the application against its intended behavior.

## 2. Overall description

### 2.1 Product perspective

FitTrack is a standalone Android application. It uses Android platform capabilities for optional activity and phone-usage event access, and local application storage for its own records.

### 2.2 User class

The MVP has one user class: an individual who owns and operates the app. No administrator, trainer, coach or multi-user role exists.

### 2.3 Operating environment

- Android phone running Android 9 (API 28) or later as the proposed minimum platform.
- Google Play services and/or Health Connect may be required for some automatic health/activity integrations.
- The application must remain useful if optional integrations are missing or permission is denied.
- The application should support current Android versions and test at least the minimum supported API and a current API on physical devices or suitable emulators.

### 2.4 Design and implementation constraints

- Native Android implementation using Kotlin and Jetpack Compose.
- Local relational storage using Room.
- DataStore for small application preferences.
- UI must not access database DAOs or platform APIs directly; use ViewModels and repositories.
- Structured data must be retained without a network connection.
- The app must not claim medical accuracy for inactivity-based sleep or estimated energy expenditure.

### 2.5 Assumptions and dependencies

- The user supplies exercise names, workout plans, body-weight measurements and food-calorie amounts.
- The user can grant or revoke Android permissions at any time.
- The device may have a step sensor and compatible Google Play services, but this is not guaranteed.
- Android event retention, background scheduling and OEM battery policies can vary.
- The default display units are kg, cm where relevant, steps and kcal. Stored quantities must use a documented canonical unit.

## 3. Functional requirements

Requirement priority: **M** = Must for MVP; **S** = Should if feasible within MVP; **F** = Future/post-MVP.

### 3.1 Profile and settings

| ID | Priority | Requirement |
|---|---|---|
| FR-001 | M | The system shall allow the user to use the application without creating an account. |
| FR-002 | M | The system shall store the user's preferences locally, including preferred weight display unit, step goal, calorie goal and sleep-window preference where configured. |
| FR-003 | M | The system shall allow the user to change optional tracking preferences and view the permission status of each optional integration. |
| FR-004 | M | The system shall provide a way for the user to export personal records and a clearly explained way to delete local application data. |

### 3.2 Exercise library

| ID | Priority | Requirement |
|---|---|---|
| FR-005 | M | The system shall allow the user to create an exercise with a required name and optional muscle group, equipment, exercise type and notes. |
| FR-006 | M | The system shall display the user's active exercises and support searching or filtering them by name or muscle group. |
| FR-007 | M | The system shall allow the user to edit an exercise. |
| FR-008 | M | The system shall allow the user to archive an exercise so that it is not offered for new templates while historical records remain readable. |
| FR-009 | M | The system shall validate required exercise fields and reject invalid values with a useful message. |

### 3.3 Workout templates

| ID | Priority | Requirement |
|---|---|---|
| FR-010 | M | The system shall allow the user to create a named workout template. |
| FR-011 | M | The system shall allow the user to add, remove and reorder exercises in a workout template. |
| FR-012 | M | The system shall allow optional target set and repetition values to be stored for template exercises. |
| FR-013 | M | The system shall allow the user to edit, copy and archive workout templates. |
| FR-014 | M | Changes to a workout template shall not modify previously completed workout sessions. |

### 3.4 Workout sessions and history

| ID | Priority | Requirement |
|---|---|---|
| FR-015 | M | The system shall allow the user to start a workout session from a template. |
| FR-016 | M | The system shall allow the user to start a simple session without a template. |
| FR-017 | M | The system shall allow the user to record each set's repetitions and load for supported strength exercises. |
| FR-018 | M | The system shall allow the user to edit or remove a set while a session is in progress. |
| FR-019 | M | The system shall allow the user to add a session note and finish or abandon a session. |
| FR-020 | M | The system shall preserve an unfinished session so that the user can resume it or explicitly discard it later. |
| FR-021 | M | The system shall retain completed sessions with their exercise and set details, session date/time and duration when available. |
| FR-022 | M | The system shall show previous recorded performance for an exercise when the user logs that exercise again. |
| FR-023 | S | The system should calculate simple personal records such as heaviest recorded set and highest repetitions at a given load, using clearly documented rules. |

### 3.5 Weekly schedule

| ID | Priority | Requirement |
|---|---|---|
| FR-024 | M | The system shall allow the user to create one active weekly schedule. |
| FR-025 | M | The system shall allow one workout template or a rest-day designation to be assigned to each weekday. |
| FR-026 | M | The system shall allow the user to change or clear an assignment without deleting historical sessions. |
| FR-027 | M | The system shall show the planned workout for the current day and indicate whether a corresponding session was completed or skipped. |
| FR-028 | M | The system shall distinguish scheduled workouts from actual completed workout sessions. |

### 3.6 Body weight and calorie logging

| ID | Priority | Requirement |
|---|---|---|
| FR-029 | M | The system shall allow the user to create, edit and delete a dated body-weight entry. |
| FR-030 | M | The system shall display the latest body-weight value and a historical trend. |
| FR-031 | S | The system should allow the user to set an optional target body weight. |
| FR-032 | M | The system shall allow the user to manually add a food/meal entry with a name, date/time and kcal value. |
| FR-033 | M | The system shall calculate and display the total manually logged food-calorie intake for a selected local calendar day. |
| FR-034 | M | The system shall display calorie intake separately from any calories-burned value. |
| FR-035 | M | The system shall not invent or infer calories burned from step count unless a documented, validated estimation model is deliberately introduced in a later approved scope change. |
| FR-036 | F | The system may import compatible calorie-expenditure or nutrition records through Health Connect in a later release, with source attribution and duplicate handling. |

### 3.7 Steps and daily activity

| ID | Priority | Requirement |
|---|---|---|
| FR-037 | M | The system shall request activity-recognition permission only when the user enables a step-tracking source that requires it. |
| FR-038 | M | The system shall display the daily step count obtained from a supported automatic source when available. |
| FR-039 | M | The system shall provide manual step entry when automatic collection is unavailable or permission is denied. |
| FR-040 | M | The system shall allow the user to set a daily step goal and display progress against it. |
| FR-041 | M | The system shall retain daily step summaries locally and identify whether each summary is automatic or manual. |
| FR-042 | M | The system shall prevent the same source data from being added more than once to a daily total. |
| FR-043 | S | The system should show step history for a week and month. |

### 3.8 Sleep-routine estimate

| ID | Priority | Requirement |
|---|---|---|
| FR-044 | M | The system shall explain that phone inactivity is only an estimate and is not equivalent to measured sleep before enabling the feature. |
| FR-045 | M | The system shall request the required Usage Access permission through the appropriate Android settings flow only when the user enables the feature. |
| FR-046 | M | Where supported, the system shall use screen-interactive and screen-non-interactive events to identify a candidate overnight phone-inactivity interval. |
| FR-047 | M | The system shall allow the user to manually correct the estimated start and end times or enter a sleep interval manually. |
| FR-048 | M | The system shall label the result as an estimated phone-inactivity interval and retain its source and correction status. |
| FR-049 | M | The system shall not claim to detect sleep stages, diagnose a sleep condition or measure actual sleep. |
| FR-050 | M | If Usage Access is unavailable, revoked or no reliable interval can be derived, the system shall show an unavailable state and allow manual entry. |

### 3.9 Dashboard, history and data portability

| ID | Priority | Requirement |
|---|---|---|
| FR-051 | M | The system shall provide a dashboard showing the current day's workout/schedule status and available step, inactivity, calorie-intake and body-weight summaries. |
| FR-052 | M | The system shall provide empty states when data is unavailable rather than displaying misleading zeros or fabricated values. |
| FR-053 | M | The system shall provide basic weekly/monthly views for workout completion, steps, body weight and calorie intake. |
| FR-054 | M | The system shall make the source and type of health/activity values identifiable (manual, automatic or imported). |
| FR-055 | M | The system shall export user records in a documented machine-readable or spreadsheet-friendly format selected by the project. |
| FR-056 | M | The system shall support core local records and manual logging without internet access. |
| FR-057 | F | The system may import a prior FitTrack export in a later release after validation and duplicate/conflict rules are defined. |

## 4. Non-functional requirements

| ID | Category | Requirement / acceptance condition |
|---|---|---|
| NFR-001 | Performance | On the agreed reference device, common local screens should render within 2 seconds under normal conditions; measure with repeatable tests. |
| NFR-002 | Responsiveness | Database and file operations must not block the main/UI thread. |
| NFR-003 | Reliability | Completed workout, weight and food records must remain available after app process termination and device restart. |
| NFR-004 | Data integrity | Database relations and migrations must preserve workout history; destructive migration must not be used for released user data. |
| NFR-005 | Offline | Core workout, schedule and manual-entry workflows must operate without network access. |
| NFR-006 | Privacy | Collect only data required for the enabled feature; do not collect app names or app-specific usage history for sleep estimation. |
| NFR-007 | Permission | Optional permission denial or revocation must not prevent use of unrelated core features. |
| NFR-008 | Security | Store records in the Android app's private storage; do not transmit personal health data in the MVP. |
| NFR-009 | Portability | Exported data must use documented field names, units, date/time conventions and source labels. |
| NFR-010 | Maintainability | Follow layered architecture, consistent Kotlin naming, small cohesive classes and documented dependencies. |
| NFR-011 | Testability | Business calculations and domain rules must be unit-testable without Android UI or physical device dependencies. |
| NFR-012 | Compatibility | Support Android API 28+ as a proposed baseline; test minimum and current supported API levels and at least one physical device. |
| NFR-013 | Accessibility | Interactive controls must have accessible labels, sufficient contrast, scalable text and touch targets appropriate for Android. |
| NFR-014 | Battery | Do not run an always-on polling loop solely for step or sleep dashboards; use supported recording/aggregation and opportunistic processing. |
| NFR-015 | Transparency | Distinguish manual, device-derived, imported and estimated metrics in the UI and exported data. |
| NFR-016 | Observability | Provide useful non-sensitive diagnostic logging in debug builds; do not log health values or personal notes unnecessarily. |

## 5. External interface requirements

### 5.1 User interface

The MVP should provide the following principal destinations:

1. **Home/Dashboard** — today's overview and shortcuts.
2. **Workouts** — exercise library, templates, active session and history.
3. **Schedule** — weekly plan and completion status.
4. **Progress** — weight, steps, sleep estimate, calorie intake and workout trends.
5. **Settings/Profile** — goals, units, sleep window, permission status, export and data deletion.

A navigation design may combine or rearrange destinations, but all listed user capabilities must remain discoverable.

### 5.2 Android platform interfaces

- Activity Recognition permission and compatible step-count collection mechanism for automatic steps.
- Usage Access (special app access) for querying appropriate screen-interactive/non-interactive usage events.
- Android file picker or Storage Access Framework for user-initiated export.
- Health Connect may be used for later interoperability; only the required record-type permissions should be requested.

### 5.3 Network interface

No network interface is required for the MVP. The application should not send the user's fitness records to a remote service.

## 6. Data requirements

### 6.1 Core logical entities

| Entity | Key attributes (illustrative) |
|---|---|
| Exercise | id, name, muscleGroup, equipment, exerciseType, notes, archivedAt |
| WorkoutTemplate | id, name, description, createdAt, updatedAt, archivedAt |
| TemplateExercise | id, templateId, exerciseId, position, targetSets, targetReps |
| WeeklySchedule | id, name, activeFrom, isActive |
| WeeklyScheduleDay | id, scheduleId, weekday, templateId or restDay |
| WorkoutSession | id, templateId (nullable), startedAt, endedAt, status, notes |
| ExerciseLog | id, sessionId, exerciseId, position, exerciseNameSnapshot |
| SetLog | id, exerciseLogId, setNumber, reps, loadGrams, durationSeconds, notes |
| BodyWeightEntry | id, measuredAt, weightGrams, source, notes |
| FoodEntry | id, consumedAt, name, caloriesKcal, notes |
| DailyStepSummary | id, localDate, stepCount, source, sourceRecordKey, lastSyncedAt |
| SleepEstimate | id, localDate, startAt, endAt, source, isUserCorrected |
| UserSettings | stepGoal, calorieGoal, weightDisplayUnit, sleepWindow, preferences |

This is a logical starting model, not a final physical schema. The database design document and migrations must define indexes, foreign-key behavior, uniqueness and nullability before implementation.

### 6.2 Data conventions

- Store instants consistently (UTC/epoch or `Instant`) and retain the relevant local date/time zone where daily grouping matters.
- Store load and body weight in a canonical base unit such as grams (`Long`) and convert for display; do not store rounded display strings.
- Store calories as integer kcal and repetitions/steps as integer counts.
- Store data source/provenance (`MANUAL`, `RECORDING_API`, `HEALTH_CONNECT`, `PHONE_INACTIVITY_ESTIMATE`, etc.) where appropriate.
- Keep user-entered corrected times distinguishable from raw estimates.
- Define how local days are calculated across timezone changes and daylight-saving transitions.

## 7. Business rules

| ID | Rule |
|---|---|
| BR-001 | A workout template describes a plan; a workout session describes what was actually performed. They are separate records. |
| BR-002 | Editing or archiving a template/exercise must not silently rewrite completed session history. |
| BR-003 | An archived exercise is not available for new templates by default, but historical logs remain readable. |
| BR-004 | A scheduled session is not automatically marked complete; completion requires a recorded workout session or explicit user action. |
| BR-005 | A step total must use one reconciled source strategy per time range; overlapping sources must not be blindly summed. |
| BR-006 | Manual step corrections must be identifiable and must not be overwritten silently by a later synchronization. |
| BR-007 | Phone inactivity duration must never be displayed as confirmed sleep duration. |
| BR-008 | Food calories (intake) and calories burned (expenditure) must remain separate values. |
| BR-009 | No calorie expenditure value may be generated from steps without an approved, documented estimation model. |
| BR-010 | Missing data is displayed as unavailable/empty, not as a misleading measured zero. |
| BR-011 | Deleting local data requires a deliberate user action and clear confirmation. |

## 8. Validation and error handling

- Required names must not be blank after trimming whitespace.
- Repetitions, set count, step count and calories must not be negative.
- Load and body weight must be non-negative and within configurable sensible input limits.
- Dates and time intervals must be valid; end time must be after start time.
- Permission denial, missing sensor/service, revoked access, unavailable historical events and database/export failures must produce actionable messages and preserve existing data.
- A duplicate import must be detected using a stable source key or deduplication strategy where the source supports it.

## 9. Acceptance criteria and verification approach

| Requirement group | Minimum verification |
|---|---|
| FR-001–004 | UI tests for no-login startup, settings, permission status and export/delete confirmation. |
| FR-005–014 | ViewModel and Room tests for exercise/template validation, ordering, archiving and history isolation. |
| FR-015–023 | Unit/integration tests for session lifecycle, set validation, unfinished-session recovery and previous performance. |
| FR-024–028 | Unit/UI tests for weekly assignment, rest days, skip/completion and separation of schedule from sessions. |
| FR-029–036 | Unit/Room tests for weight history, daily food totals and strict separation of intake from expenditure. |
| FR-037–043 | Adapter tests with fakes, permission-state tests, manual fallback tests and physical-device step validation. |
| FR-044–050 | Pure calculation tests for inactivity windows, manual correction tests, permission revocation tests and device-level validation. |
| FR-051–057 | UI/functional tests for empty states, weekly/monthly summaries, provenance and export integrity. |
| NFR-001–016 | Build/lint/test pipeline, performance benchmark, offline test, privacy review, compatibility matrix and manual accessibility review. |

## 10. Traceability

Each functional requirement ID should be referenced in at least one of:

- GitHub Issue or project task.
- Implementation pull request description.
- Unit, integration or UI test name/comment.
- Manual test case where automation is not practical (for example, permission settings or physical step sensor behavior).

A requirement must not be marked complete solely because code exists. Evidence must show that its acceptance condition has been verified.

## 11. Open decisions for design phase

These decisions must be resolved and recorded before or during the relevant design task:

1. Select the exact step source strategy after testing the target physical device(s): Recording API, Health Connect, SensorManager or a supported combination with deduplication.
2. Confirm whether the MVP sleep-inactivity feature is reliable enough on target devices; otherwise ship manual sleep entry first and keep automatic estimation behind a feature flag.
3. Decide the exact export format (recommended: versioned JSON for full fidelity plus CSV for key tables).
4. Define whether a workout session can contain the same exercise more than once and how exercise snapshots preserve renamed exercises.
5. Confirm final package/application ID and exact stable dependency versions when creating the Android project.
