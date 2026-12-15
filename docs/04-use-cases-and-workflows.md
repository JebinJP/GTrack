# 04 — Use Cases and User Workflows

| Field | Value |
|---|---|
| Project | FitTrack |
| Document ID | FT-DOC-004 |
| Version | 0.1.0-draft |
| Date | 2026-12-14 |
| Status | Draft for approval |

## 1. Actors

| Actor | Description |
|---|---|
| Primary user | The individual who manages workouts and personal fitness records. |
| Android OS | Provides local storage environment, permission controls, activity-recognition/sensor access, usage events and file selection. |
| Step data provider | A supported Android service/API that supplies step data (for example, the Recording API or Health Connect, depending on the selected design). |

There is no remote administrator, trainer or cloud service actor in the MVP.

## 2. Main navigation model

```mermaid
flowchart TD
    A[Launch FitTrack] --> B[Home / Dashboard]
    B --> C[Workouts]
    B --> D[Schedule]
    B --> E[Progress]
    B --> F[Settings]
    C --> G[Exercise Library]
    C --> H[Workout Templates]
    C --> I[Active Workout]
    C --> J[Workout History]
    E --> K[Steps]
    E --> L[Sleep Estimate]
    E --> M[Body Weight]
    E --> N[Calorie Intake]
    F --> O[Goals and Units]
    F --> P[Permissions]
    F --> Q[Export / Delete Data]
```

The exact bottom-navigation arrangement is a UI design decision. The capabilities and entry points must remain clear and accessible.

## 3. Use case catalogue

| ID | Use case | Primary actor | Related requirements |
|---|---|---|---|
| UC-01 | Start the app and configure preferences | Primary user | FR-001–004 |
| UC-02 | Create and manage an exercise | Primary user | FR-005–009 |
| UC-03 | Create and manage a workout template | Primary user | FR-010–014 |
| UC-04 | Build a weekly workout schedule | Primary user | FR-024–028 |
| UC-05 | Record a workout session | Primary user | FR-015–022 |
| UC-06 | Review workout history and strength progress | Primary user | FR-022–023, FR-053 |
| UC-07 | Record body weight | Primary user | FR-029–031 |
| UC-08 | Log food calories | Primary user | FR-032–036 |
| UC-09 | Enable and review step tracking | Primary user, Android OS, Step data provider | FR-037–043 |
| UC-10 | Enable and correct phone-inactivity estimate | Primary user, Android OS | FR-044–050 |
| UC-11 | Review dashboard and trends | Primary user | FR-051–054 |
| UC-12 | Export or delete personal data | Primary user, Android OS | FR-004, FR-055 |

## 4. Detailed use cases

### UC-01 — Start the app and configure preferences

**Goal:** Start using FitTrack without creating an account and configure basic preferences.

**Preconditions:** The application is installed and launched for the first time.

**Main flow:**
1. The app opens the welcome/setup screen.
2. The app explains that records are stored locally in the MVP and that no account is required.
3. The user selects a preferred weight display unit and daily goals (or accepts defaults).
4. The app saves preferences locally.
5. The app opens the dashboard with empty states and prompts to create a first workout.

**Alternative flows:**
- A1: The user skips optional goals. The app uses safe defaults and allows changes later.
- A2: The user declines activity or Usage Access permissions. The app remains usable; optional tracking shows as not enabled.

**Postconditions:** A local settings record exists. No permission is requested before the related feature is enabled.

### UC-02 — Create and manage an exercise

**Goal:** Add a movement to the exercise library.

**Preconditions:** The user is in the Exercise Library.

**Main flow:**
1. The user taps **Add Exercise**.
2. The user enters a name and optionally selects a muscle group, equipment and exercise type.
3. The user adds optional notes.
4. The user saves the exercise.
5. The system validates the required name and saves the record.
6. The exercise appears in the active exercise list.

**Alternative flows:**
- A1: The name is blank. The system displays a validation message and does not save.
- A2: The user edits an existing exercise. The system updates the master record while preserving historical exercise-name snapshots in completed sessions.
- A3: The user archives an exercise. It is hidden from default selection for new templates but remains visible in history.

**Postconditions:** The exercise is stored locally and available for templates unless archived.

### UC-03 — Create and manage a workout template

**Goal:** Create a reusable workout such as Push Day.

**Preconditions:** At least one active exercise exists.

**Main flow:**
1. The user opens Workout Templates and taps **Create Workout**.
2. The user enters a template name and optional description.
3. The user selects exercises from the library.
4. The user orders the exercises and optionally enters target sets/repetitions.
5. The user saves the template.
6. The template is shown in the template list.

**Alternative flows:**
- A1: No exercises exist. The app offers a route to create an exercise.
- A2: The user removes or reorders an exercise before saving.
- A3: The user copies an existing template and edits the copy.
- A4: The user archives a template; previous sessions remain unchanged.

**Postconditions:** A reusable workout template is stored locally.

### UC-04 — Build a weekly workout schedule

**Goal:** Assign workout templates and rest days to weekdays.

**Preconditions:** At least one workout template exists.

**Main flow:**
1. The user opens Schedule.
2. The user chooses a weekday.
3. The user selects a workout template or marks that day as Rest.
4. The user repeats for other weekdays.
5. The user saves the weekly schedule.
6. The dashboard shows the scheduled workout for the current day.

**Alternative flows:**
- A1: The user changes a day assignment. Only the schedule changes; past sessions are preserved.
- A2: The user clears a day. It becomes Unscheduled, not automatically Rest.
- A3: The scheduled workout is not performed. The user may mark it Skipped; this does not create a workout session.
- A4: The user completes a different workout. The actual session is stored independently of the planned template.

**Postconditions:** One active weekly schedule is stored. Planned and performed activity remain distinguishable.

### UC-05 — Record a workout session

**Goal:** Record the actual exercises, sets, repetitions and loads performed during a gym session.

**Preconditions:** The app has at least one exercise or workout template. The user may be offline.

**Main flow:**
1. The user opens Workouts and selects a template or starts a free workout.
2. The app creates a new in-progress session and copies the template's exercise order/details into the session context.
3. The user selects an exercise and enters repetitions and load for each set.
4. The user adds, edits or removes sets as needed.
5. The app saves changes locally as the session progresses.
6. The user optionally enters a session note.
7. The user taps **Finish Workout**.
8. The app records the end time and marks the session Completed.
9. The app displays a summary and makes the session available in history.

**Alternative flows:**
- A1: The user leaves the app before finishing. The in-progress session is preserved and can be resumed.
- A2: The user abandons the session. The app asks whether to keep it as unfinished or discard it; discard requires confirmation.
- A3: The user records a bodyweight exercise. Repetitions are stored; external load may be zero/absent according to the exercise model.
- A4: The user is offline. The session remains fully usable because records are local.

**Postconditions:** Completed or in-progress session data is persisted and historical records are not overwritten by template changes.

### UC-06 — Review workout history and strength progress

**Goal:** Compare current performance with previous sessions.

**Preconditions:** At least one workout session contains a log for the selected exercise.

**Main flow:**
1. The user opens Workout History or an exercise detail.
2. The user selects an exercise or session.
3. The app shows dates, sets, repetitions and recorded loads.
4. The app highlights previous performance when the user logs the same exercise again.
5. The app shows a basic trend or personal record when enough data exists.

**Alternative flows:**
- A1: No history exists. The app displays a clear empty state.
- A2: An exercise was archived or renamed. Historical snapshots remain readable.

**Postconditions:** No data is modified by viewing history.

### UC-07 — Record body weight

**Goal:** Save a dated body-weight measurement.

**Preconditions:** The user opens Progress or Body Weight.

**Main flow:**
1. The user taps **Add Weight**.
2. The user enters a value and measurement date/time.
3. The app validates the value and converts it to the canonical stored unit.
4. The app saves the entry.
5. The current value and trend are updated.

**Alternative flows:**
- A1: The user edits an existing entry; the app updates that record and recalculates the trend.
- A2: The user changes display units; historical values are converted for display, not rewritten as text.
- A3: The value is invalid; the app shows validation feedback and does not save it.

**Postconditions:** The dated measurement is stored locally.

### UC-08 — Log food calories

**Goal:** Record calories consumed during a day.

**Preconditions:** The user opens the Nutrition/Calories section.

**Main flow:**
1. The user taps **Add Food Entry**.
2. The user enters a food/meal name and kcal value.
3. The user confirms the consumed date/time.
4. The app validates and stores the entry.
5. The app updates that day's intake total.

**Alternative flows:**
- A1: The user corrects or deletes an entry; the daily total is recalculated.
- A2: No entries exist. The dashboard shows no logged intake rather than implying a verified zero intake.
- A3: A calories-burned value is available from an external source. It is shown separately and never added to intake.

**Postconditions:** Food entry and daily intake total are available offline.

### UC-09 — Enable and review step tracking

**Goal:** View daily steps with an automatic source when supported.

**Preconditions:** The user opens Activity/Steps and the device is running a supported Android version.

**Main flow:**
1. The app explains the step-tracking feature and the data source it intends to use.
2. The user enables automatic tracking.
3. The app checks source availability and requests the required permission.
4. The supported step source begins recording or the app reads available step totals.
5. The app retrieves/aggregates the relevant time interval, stores daily summaries and displays the source status.
6. The user views daily and weekly totals against a configurable goal.

**Alternative flows:**
- A1: Permission is denied. The app offers manual step entry and does not repeatedly prompt without a user action.
- A2: The sensor/service is missing or incompatible. The app explains that automatic steps are unavailable and offers manual entry.
- A3: Data is not available for the day. The app displays unavailable/empty rather than a fabricated total.
- A4: A source is re-read. The app reconciles/upserts the interval rather than adding duplicate counts.

**Postconditions:** The daily total is persisted with source/provenance information.

### UC-10 — Enable and correct phone-inactivity estimate

**Goal:** Review an estimated overnight period when the phone was not interactive.

**Preconditions:** The user opens Sleep and has been informed of the estimate's limitations.

**Main flow:**
1. The user reads the explanation that phone inactivity is not the same as sleep.
2. The user enables the feature and follows the Android Usage Access settings flow.
3. The app checks whether Usage Access is granted.
4. On a later app run, the app queries relevant screen-interactive/non-interactive events for the configured overnight window.
5. The app derives a candidate inactivity interval using documented gap/window rules.
6. The user reviews the candidate interval and corrects start/end times if necessary.
7. The app saves the result as an estimated phone-inactivity interval and marks whether the user corrected it.

**Alternative flows:**
- A1: Usage Access is denied or later revoked. The app offers manual sleep interval entry.
- A2: No suitable event pair exists. The app shows no estimate for that day.
- A3: The phone was used during the night. The app must not assume that all gaps represent sleep; it applies the configured window and conservative interval rules and lets the user correct it.
- A4: The app was not opened the next morning. It may calculate the prior window when next opened, provided Android still exposes the relevant events; it does not promise exact-time background processing.

**Postconditions:** A transparent estimate or manual interval is stored, with source metadata.

### UC-11 — Review dashboard and trends

**Goal:** Review a concise daily and historical fitness summary.

**Preconditions:** The app has opened successfully. Some metrics may have no data.

**Main flow:**
1. The user opens Home/Dashboard.
2. The app loads local records and available source summaries.
3. The app shows today's workout plan/status, steps, estimated inactivity, calorie intake and latest body weight.
4. The user navigates to Progress to inspect weekly/monthly trends.
5. The app clearly labels estimated, manual and imported information.

**Alternative flows:**
- A1: A metric has no permission or data. The app displays an unavailable state and relevant action.
- A2: There is no history. The app provides a helpful empty state and route to add the first record.

**Postconditions:** Viewing the dashboard does not modify data.

### UC-12 — Export or delete personal data

**Goal:** Give the user control over locally stored records.

**Preconditions:** The user opens Settings and chooses Export or Delete Data.

**Export main flow:**
1. The user selects Export.
2. The app explains the included data and file format.
3. The user chooses a destination through Android's file picker.
4. The app exports records and metadata.
5. The app confirms completion and the file location/provider result.

**Delete main flow:**
1. The user selects Delete Local Data.
2. The app explains that deletion removes local records and may not be recoverable without an export/backup.
3. The user confirms explicitly.
4. The app deletes application records and returns to the initial setup state.

**Alternative flows:**
- A1: Export is cancelled or fails. No source records are deleted or changed.
- A2: Delete is cancelled. All records remain intact.

**Postconditions:** Export produces a user-controlled file; deletion only occurs after explicit confirmation.

## 5. Key end-to-end workflows

### 5.1 First use to first completed workout

```mermaid
flowchart TD
    A[Install and launch] --> B[Review local storage explanation]
    B --> C[Set preferences and goals]
    C --> D[Open Exercise Library]
    D --> E[Create exercises]
    E --> F[Create workout template]
    F --> G[Assign template to a weekday]
    G --> H[Start workout]
    H --> I[Record sets, reps and load]
    I --> J[Finish workout]
    J --> K[Review summary and history]
```

### 5.2 Daily tracking workflow

```mermaid
flowchart TD
    A[Open dashboard] --> B{Step source available and permitted?}
    B -->|Yes| C[Read/reconcile step total]
    B -->|No| D[Show unavailable state or manual entry]
    C --> E[Save daily step summary]
    D --> E
    E --> F{Usage Access enabled?}
    F -->|Yes| G[Calculate candidate inactivity interval]
    F -->|No| H[Offer manual sleep interval]
    G --> I[User reviews/corrects estimate]
    H --> I
    I --> J[Review daily summary]
```

### 5.3 Weekly planning workflow

1. Create workout templates for the user's training split.
2. Open Schedule and assign one template to each planned training day.
3. Mark rest days explicitly.
4. At the gym, start the planned workout or choose a different workout.
5. Complete the session and review the weekly completion summary.
6. If the plan changes next week, edit the schedule without rewriting completed sessions.

## 6. Screen inventory (MVP)

| Screen | Key elements/actions |
|---|---|
| Welcome / Setup | Local-first explanation, units, basic goals, continue without account. |
| Dashboard | Today's plan, steps, inactivity estimate, calorie intake, weight and quick actions. |
| Exercise Library | Search/filter, add, edit, archive, detail. |
| Exercise Form | Name, muscle group, equipment, type and notes with validation. |
| Workout Templates | List, create, edit, copy, archive. |
| Workout Builder | Add/reorder/remove exercises and set target values. |
| Active Workout | Exercise list, previous performance, add/edit/remove sets, notes, finish/resume. |
| Workout Summary | Session overview and recorded sets. |
| Workout History | Date-filtered session list and session details. |
| Weekly Schedule | Weekday assignments, rest/unassigned state, completion status. |
| Body Weight | Add/edit entry, current value, target and trend. |
| Calories | Add/edit/delete food entry, selected-day intake total and history. |
| Steps | Step total, goal progress, source/permission state, manual fallback and history. |
| Sleep Estimate | Explanation, Usage Access state, candidate interval, correction/manual entry and history. |
| Progress | Basic weekly/monthly graphs and summaries. |
| Settings | Units, goals, permissions, sleep window, export and delete data. |

## 7. Workflow invariants

- A workout template is not a workout session.
- A scheduled workout is not a completed workout.
- Historical workout logs must survive template edits and exercise archiving.
- Manual and automatic step data must not be silently double-counted.
- A phone-inactivity interval must never be represented as a confirmed sleep measurement.
- Calories consumed and calories burned must be separate metrics.
- Permission denial must not block workout logging or manual health-data entry.
