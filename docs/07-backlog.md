# FitTrack delivery backlog

Proposed order for review. No feature is approved. The [SRS](03-software-requirements-specification.md) controls priority and the [workflows](04-use-cases-and-workflows.md) describe user journeys. Split each group into small tasks before selecting it. Defer Should items until the Must scenarios work.

## Iteration 0

| Task | State | Acceptance evidence |
|---|---|---|
| FT-001 Review foundation | In review | Check document links, unique requirement coverage and Git exclusions. Record unresolved decisions. |
| FT-002 Prepare Windows CLI | Local build verified | JDK 17 and Platform 37.1 verified on 2026-12-15. See document 08 for results. Device discovery pending. |
| FT-003 Bootstrap Compose shell | API 36 smoke tests passed | Install retry and cold launch succeeded. No matching launch crash. Dashboard and tab tests passed. Manual checks in document 08 pending. |
| FT-004 Establish quality checks | Local and API 36 checks passed | DestinationTest 3/3 and FitTrackAppTest 3/3 passed after ADR-006 and icon changes. Lint had 0 errors and 4 version warnings. API 28/37 checks and CI remain pending. |
| FT-005 Navigation restoration | Closed 2026-12-16 | Initialization fallback fixed and verified. Original intermittent failure not reproduced during final checks. Reopen on any new reproduction. Home scripted, Workout scripted with manual ADB follow-up, Schedule/Progress/Profile manually confirmed. See document 08. |
| FT-006 Room persistence | Superseded in part by FT-104A | Original v1 compiled. Five placeholder tests were deferred and replaced by the workout repository suite before device execution. |

## Iteration 1

| Task | State | Acceptance evidence |
|---|---|---|
| FT-104A Free workout logging | Automated checks and 13/13 manual checks passed. Owner review pending | UC-05/06, FR-016/017 and parts of FR-019–021. Resume, validate sets, finish once and inspect history. JVM 27/27, lint 0 errors, both APKs built. API 36 connected tests 21/21 passed. See [checks](08-foundation.md#ft-104a-workout-logging). Set edits, notes, discard and exercise library remain separate. |

FT-003 covers the shell only (NFR-005 through NFR-008, NFR-010 through NFR-013, FR-052 presentation). It does not close the product requirements. The owner's foundation brief defers Room from document 02, labels the document 04 Settings destination Profile and limits initial static checks to Android Lint. No storage or account behavior is implied.

FT-006 supports UC-02, FR-005, FR-008 and NFR-004/005/008/010/011. Exercise management, validation and archive behavior remain in FT-102.

## Product groups

Each row names a planned verification scenario. Add actual test names and results as work proceeds.

| Task | Requirements | Workflow | Acceptance example and test |
|---|---|---|---|
| FT-101 Preferences | FR-001–003 | UC-01 | Compose test opens offline without login, changes units and verifies persistence after restart. |
| FT-102 Exercises | FR-005–009 | UC-02 | Unit test rejects blank names. Room test archives an exercise while preserving history. |
| FT-103 Templates | FR-010–014 | UC-03 | Repository test reloads reordered exercises and verifies edits leave completed sessions unchanged. |
| FT-104 Sessions | FR-015–023 | UC-05, UC-06 | Restore an interrupted session, finish it once and verify saved sets in history. |
| FT-105 Schedule | FR-024–028 | UC-04 | UI test distinguishes a rest day from a missed workout across a week boundary. |
| FT-106 Weight | FR-029–031 | UC-07 | Insert out-of-order measurements and verify latest value and trend order. |
| FT-107 Intake | FR-032–035 | UC-08 | Unit test sums meals by local date and leaves unavailable expenditure unknown. |
| FT-108 Steps | FR-037–043 | UC-09 | Simulate denied access and overlapping sources. Verify manual fallback and no double counting on device. |
| FT-109 Inactivity | FR-044–050 | UC-10 | Test overnight events, revoked access and manual correction. Verify the estimate is clearly labeled. |
| FT-110 Dashboard | FR-051–054 | UC-11 | UI test distinguishes missing data from zero and shows provenance in summaries. |
| FT-111 Data controls | FR-004, FR-055 | UC-12 | Compare synthetic export to stored records. Cancel deletion and verify records survive. |
| FT-112 Offline operation | FR-056 | All core flows | Repeat each manual journey in airplane mode and reopen saved records. |
| FT-113 Future imports | FR-036, FR-057 | Deferred | Define conflict rules first. Test malformed input and repeated import without duplication. |
| FT-114 Quality | NFR-001–016 | Every iteration | Apply relevant SRS thresholds to each task. Record device, accessibility, privacy, performance and recovery evidence before release. |

## Working agreement

For each selected task record the requirement and workflow IDs, Given/When/Then examples, design, affected files and tests. After plan approval implement the smallest complete scenario. Link test results and the review diff to the task. Record reviewer approval before merge. Revisit priorities and defects after each iteration.

For a release, rerun regression and migration tests on minimum and current APIs, check permissions and exported data, document known issues and recovery steps, then request release approval. Track regressions against the originating requirement and add a failing test before fixing them.
