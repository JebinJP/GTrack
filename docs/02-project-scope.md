# 02 — Project Scope

| Field | Value |
|---|---|
| Project | FitTrack |
| Document ID | FT-DOC-002 |
| Version | 0.1.0-draft |
| Date | 2026-12-14 |
| Status | Draft for approval |

## 1. Purpose

This document defines what FitTrack will and will not deliver. It protects the project from uncontrolled feature growth and gives the developer a basis for prioritizing work during Agile iterations.

## 2. Product boundary

FitTrack is a single-user Android application for personal fitness planning and tracking. The MVP stores its own records locally. It may read supported device activity data when the user grants permission, but it does not require a remote account or server.

## 3. MVP definition

The MVP is the smallest release that delivers the original product promise: plan and log workouts, track basic progress, and record selected daily fitness metrics. It includes the basic functionality below, not advanced integrations or automated nutrition intelligence.

### 3.1 In scope — MVP

| ID | Capability | MVP behavior | Priority |
|---|---|---|---|
| SCOPE-001 | Local profile and settings | One local profile; default units, weekly goals, step goal, sleep window and preferences. No login. | Must |
| SCOPE-002 | Exercise library | Create, view, edit and archive custom exercises with name, muscle group, equipment, exercise type and notes. | Must |
| SCOPE-003 | Workout templates | Create, edit, copy and archive named templates; add, remove and reorder exercises; optionally set target sets/reps. | Must |
| SCOPE-004 | Workout sessions | Start a session from a template or as a simple free workout; record sets, reps, load, notes and completion time. | Must |
| SCOPE-005 | Workout history | Browse prior sessions and previous performance for an exercise. Template edits must not rewrite completed sessions. | Must |
| SCOPE-006 | Weekly schedule | Maintain one active weekly plan; assign one workout template or rest day to each weekday; edit assignments; mark sessions completed or skipped. | Must |
| SCOPE-007 | Body weight | Manually add, edit and review dated body-weight entries; optionally set a target weight. | Must |
| SCOPE-008 | Food calorie log | Manually add food/meal name and kcal value; show daily intake total and history. | Must |
| SCOPE-009 | Step tracking | Read daily steps from a supported Android collection source. Show permission/source state. If unavailable or declined, permit manual step entry. | Must |
| SCOPE-010 | Sleep-routine estimate | Estimate an overnight phone-inactivity interval using screen-interactive/non-interactive events where supported and explicitly permissioned; allow manual correction. | Must, subject to device validation |
| SCOPE-011 | Dashboard and basic progress | Show today's workout/schedule status, steps, inactivity estimate, food-calorie intake, latest weight and simple history/trends. | Must |
| SCOPE-012 | Offline operation | Workout, schedule, body weight and manual calorie records work without internet. | Must |
| SCOPE-013 | Data export | Export user-entered data in a documented format (CSV and/or JSON) through Android's file-sharing/storage flow. | Must |
| SCOPE-014 | Permissions and privacy | Request permissions in context; allow optional tracking to be disabled; explain manual alternatives. | Must |

### 3.2 MVP limitations

- Step collection is best-effort. Automatic tracking is not guaranteed on every Android phone. The UI must show when a source is unavailable and provide manual entry.
- The sleep feature measures an inactivity interval inferred from phone screen events. It does not detect sleep stages, awakenings while the phone remains unused, or time spent asleep away from the phone. It must be labelled **Estimated phone inactivity**, not measured sleep.
- Calorie intake is manual in the MVP. No food catalogue, barcode scanner, recipe parser or automatic macro calculation is included.
- Calories burned must not be inferred from step count using an invented formula. If a trusted compatible source is added, it must be displayed separately with its source and as an estimate/imported value.
- The MVP includes basic charts and averages only. Advanced coaching or statistical analysis is not required.
- One active weekly schedule is supported initially. Multiple named training plans and calendar-style periodization can be considered later.
- Initial workout logging focuses on strength and bodyweight exercises with sets/repetitions/load. Dedicated cardio route tracking and complex interval protocols are deferred.

## 4. Post-MVP scope

| ID | Capability | Candidate release |
|---|---|---|
| FUT-001 | Broader Health Connect read/write integration for steps, sleep, weight, exercise and nutrition records | v1.x |
| FUT-002 | Import and reconciliation of data from compatible wearables and health applications | v1.x |
| FUT-003 | Food catalogue, search, barcode scanning, macros and saved meals | v1.x |
| FUT-004 | More advanced strength analytics, estimated one-rep max, personal records and volume trends | v1.x |
| FUT-005 | Multiple workout plans, training cycles, supersets, circuits and advanced exercise types | v1.x |
| FUT-006 | Reminder notifications and home-screen widgets | v1.x |
| FUT-007 | Richer sleep trends and integration with device/wearable sleep records | v1.x |
| FUT-008 | Optional encrypted cloud backup and multi-device synchronization | v2.x |
| FUT-009 | Account system and remote backend, only if a real multi-device requirement emerges | v2.x |
| FUT-010 | Wear OS companion application | Future evaluation |

Every post-MVP feature requires a new issue, acceptance criteria, effort estimate and scope approval before implementation.

## 5. Explicit exclusions

The following are not part of the MVP and should not be implemented unless the scope is formally changed:

- iOS, web, desktop or Wear OS applications.
- Social feeds, friends, leaderboards, public profiles or messaging.
- Paid subscriptions, advertisements, purchases or payment processing.
- AI workout coaching, generated training prescriptions or automatic medical recommendations.
- Medical diagnosis, sleep-disorder detection, rehabilitation advice or clinical claims.
- Clinical-grade sleep staging or a claim that phone inactivity equals sleep.
- GPS route recording, live location tracking or map-based workout tracking.
- Live trainer/video streaming or exercise video hosting.
- Automatic food recognition from photos.
- Mandatory sign-in, remote database, social login or cloud synchronization.
- Multi-user household or gym management features.

## 6. Release plan and increments

The MVP can be delivered through small increments. These are engineering milestones, not fixed calendar deadlines.

| Increment | Scope | Exit condition |
|---|---|---|
| I0 — Foundation | Project skeleton, Git, build, navigation, design system, Room setup, CI baseline. | Clean checkout builds; baseline tests and lint run. |
| I1 — Exercise and templates | Exercise library and reusable workout templates. | User can create and persist an exercise and template. |
| I2 — Workout logging | Sessions, exercise logs, set logs, history and previous performance. | User can complete a workout and review it after restart. |
| I3 — Weekly schedule | Weekly assignments, rest days, completion status. | User can configure and update a weekly schedule without altering historical sessions. |
| I4 — Manual body metrics | Weight records, food-calorie entries, goals and simple totals. | Records persist and basic history calculations pass tests. |
| I5 — Activity integrations | Step collection and sleep-inactivity estimate, permissions and fallbacks. | Physical-device validation demonstrates supported behavior; failures degrade gracefully. |
| I6 — Dashboard and export | Combined dashboard, trend views and data export. | Core user journeys pass regression testing; export can be opened and verified. |
| I7 — MVP release | Accessibility, performance, compatibility, privacy and release checks. | MVP Definition of Done and release checklist pass. |

## 7. Scope dependencies

- Step collection depends on compatible device hardware/services and permission state. Google Play services availability may affect the Recording API.
- Health Connect availability varies by Android version; it is not assumed to exist on every device or be available in every profile.
- Sleep-inactivity estimation requires the user to enable Usage Access in Android Settings. OEM behavior must be validated on actual devices.
- Android background execution is not guaranteed to occur at an exact clock time. The app must calculate/reconcile a time window when it next runs rather than promise exact scheduled processing.
- Export requires safe handling of user-selected file destinations and must not silently upload health data.

## 8. Scope control rules

1. Every feature request must be classified as MVP, post-MVP or excluded.
2. MVP `Must` requirements cannot be dropped silently. A change requires a recorded decision and updated SRS.
3. Do not add a backend to solve a problem that can be handled by local persistence in the MVP.
4. Do not add a library without documenting the need and checking compatibility, maintenance and license.
5. A feature that relies on an unreliable platform capability must include a fallback or be moved behind a feature flag.
6. Avoid refactoring unrelated modules in a feature branch unless the refactor is required and separately tested.

## 9. MVP acceptance gate

The MVP is eligible for release when:

- All `Must` requirements in the SRS are implemented or have an approved documented exception.
- Workout, schedule, weight and calorie records work offline and survive restarts.
- Step tracking has a validated source path plus a manual fallback.
- Sleep estimate is clearly labelled, optional, correctable and not represented as actual sleep.
- Duplicate step counts and mixing of intake/expenditure values have tests.
- Export is verified with a sample dataset.
- No open critical or high-severity defects remain.
- The release build, tests, lint and documented manual test plan pass.
