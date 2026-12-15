# 01 — Project Vision and Objectives

| Field | Value |
|---|---|
| Project | FitTrack (working title) |
| Document ID | FT-DOC-001 |
| Version | 0.1.0-draft |
| Date | 2026-12-14 |
| Status | Draft for approval |
| Product owner | Solo project owner |
| Platform | Android |

## 1. Executive summary

FitTrack is a personal Android fitness companion that brings workout planning, workout history, strength progression, daily activity, sleep-routine estimates, body-weight records and calorie logging into one practical application.

The product is intended to be useful during everyday gym use. It should make workout logging quick, retain historical records, show trends over time and continue to work without an internet connection. The first release is designed for one person using one Android phone; account registration and cloud services are not prerequisites.

## 2. Problem statement

A person who tracks fitness using separate notes, spreadsheets, activity apps and memory can end up with fragmented information. Workout plans may be separated from completed sessions, previous weights and repetitions may be difficult to find, and habit data may not be available beside training history. Manual records can also be lost or become inconsistent.

FitTrack addresses this by providing one organized record of planned training, completed training and selected daily fitness metrics. It must distinguish measured/imported information from estimates and manual entries so that the dashboard does not imply more accuracy than the device can provide.

## 3. Product vision

> Build a dependable, private and easy-to-use Android fitness journal that helps an individual plan training, record what they actually do, and understand changes in strength and everyday fitness habits over time.

## 4. Mission

Make consistent fitness tracking easy enough to use every day, while keeping the user's records understandable, portable and under the user's control.

## 5. Target users and primary persona

### Primary user

An individual who goes to the gym, creates or follows a weekly workout routine, wants to record sets/repetitions/weights, and also wants a simple view of steps, sleep routine, body weight and calorie intake.

### Initial usage context

- One primary user profile on one Android phone.
- The user may be offline in the gym.
- The user is willing to enter workout sets, body weight and food calories manually.
- The user may grant activity or usage-access permissions to enable optional automatic tracking.
- The user wants useful history and trends without needing a social network or subscription.

## 6. Product principles

1. **Workout logging comes first.** Recording a set during a gym session must be quick and dependable.
2. **Local-first by default.** Core features must not require a network connection or account.
3. **History is valuable.** Editing a reusable template must not rewrite completed workout history.
4. **Honest measurements.** The app must label information as manual, imported, sensor-derived or estimated.
5. **Permission transparency.** Request sensitive permissions only when the user enables the related feature, explain why, and provide a manual fallback.
6. **Maintainable engineering.** Use clear architecture boundaries, naming standards, automated tests and traceable changes.
7. **Incremental delivery.** Deliver a small, tested vertical slice before expanding into advanced integrations.

## 7. Product objectives

| ID | Objective | Expected outcome / measure |
|---|---|---|
| OBJ-01 | Enable personalized workout planning. | A user can create, edit, archive and reuse exercise and workout templates. |
| OBJ-02 | Make completed training traceable. | A completed session retains exercise, set, repetition, load and timestamp history after app restart. |
| OBJ-03 | Show strength progression. | A user can compare current exercise performance with previous sessions and review basic trends. |
| OBJ-04 | Support weekly consistency. | A user can assign workouts and rest days to a weekly schedule and compare planned with completed sessions. |
| OBJ-05 | Track daily movement. | The app can show a daily step total when a supported source and required permission are available; manual entry remains possible. |
| OBJ-06 | Support sleep-routine awareness. | The app can show a clearly labelled phone-inactivity estimate, permit correction, and never present it as clinically measured sleep. |
| OBJ-07 | Track body weight and food calories. | A user can record dated body-weight measurements and manual food-calorie entries and review trends/totals. |
| OBJ-08 | Summarize progress. | A dashboard combines workout adherence, steps, sleep estimate, body-weight trend and calorie intake without mixing metric types. |
| OBJ-09 | Protect user ownership of records. | Core data is stored locally and can be exported by the user. |
| OBJ-10 | Maintain professional engineering quality. | Requirements are traceable to implementation and tests; the repository uses reviewed Git changes and repeatable builds. |

## 8. Product success criteria

The project will be considered successful when all of the following are demonstrated on at least one supported physical Android device:

- The user can create an exercise, build a workout template, schedule it and complete a session.
- A completed session and its sets remain available after process termination and device restart.
- The user can record and review body weight and manual food-calorie entries.
- The app can display steps from a supported source or clearly offer a manual fallback when automatic collection is unavailable.
- The app can produce a phone-inactivity sleep estimate only after permission is granted and allows the user to correct the estimate.
- Core workout, schedule and manual logging workflows operate in airplane mode.
- All critical acceptance criteria have corresponding tests or documented manual test procedures.
- No known critical data-loss, duplicate-counting or permission-bypass defect remains at the MVP release gate.
- User data can be exported in a documented format.

### Proposed usability and quality targets

These targets are provisional and should be measured during testing rather than assumed:

- A returning user should be able to log a typical set without navigating away from the active workout screen.
- Common local screens should render within 2 seconds on the agreed reference device under normal test conditions.
- The app should not require a background service running continuously solely to display saved history.
- The dashboard should show empty states rather than fail when a metric has no data.

## 9. Business and product value

FitTrack is initially a personal productivity and learning project, not a commercial service. Its value is:

- A single personal record of training and fitness habits.
- Better visibility into exercise progression and weekly adherence.
- Less reliance on memory or scattered notes.
- A practical project through which the developer can demonstrate requirements analysis, Android development, architecture, database design, testing, Git discipline and release management.

## 10. Constraints and assumptions

### Constraints

- Android is the only target platform for the initial project.
- Development is performed part-time as a side project.
- Automatic activity data depends on device hardware, Android version, Google Play services/Health Connect availability and user-granted permissions.
- Phone inactivity is not a reliable measurement of sleep.
- No backend or multi-device synchronization is included in the initial release.

### Assumptions

- The user is comfortable entering gym sets and food calories manually.
- Metric units (kg and kcal) are the initial defaults; display-unit preferences may be added without changing the canonical stored values.
- The user can grant Android permissions voluntarily and can continue using manual tracking if they decline.
- The app is for personal fitness organization and is not a medical device or source of medical advice.

## 11. High-level risks

| Risk | Impact | Mitigation |
|---|---|---|
| Device-specific step behavior | Missing or inconsistent step totals | Isolate the source behind an interface, test physical devices, expose source status and manual entry. |
| Usage Access variability | Sleep estimate unavailable or misleading | Label it as inactivity, allow manual correction, test across Android versions and keep the feature optional. |
| Scope grows too quickly | Project stalls before a usable release | Freeze MVP boundaries and prioritize workout logging before advanced integrations. |
| Data model changes | Migration defects or lost history | Version the Room database, write migration tests and export data before major changes. |
| AI-generated code is accepted without review | Hidden defects and architectural drift | Require plans, code review, test execution and inspection of every material diff. |

## 12. Vision approval

Approval should confirm that the product is a local-first personal tracker, that workout planning/logging is the primary value, and that step/sleep metrics are best-effort and transparently labelled. Any change to those fundamentals should be recorded as a scope or architecture decision.
