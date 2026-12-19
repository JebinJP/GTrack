# Foundation review

## Architecture decision

Begin with one Gradle module, `:app`. Separate packages by responsibility. A Compose screen sends actions to a ViewModel and collects immutable StateFlow state with lifecycle awareness. The ViewModel invokes domain logic through constructor parameters. Domain owns models, validation and repository contracts. Data implements those contracts and maps persisted or platform values to domain types. Core holds shared navigation, theme and focused utilities. Domain must compile without Android, Room or Compose.

Start with explicit constructor wiring. An application container can own shared repository instances and supply ViewModel factories. Pass only required dependencies to each consumer. This keeps tests able to supply fakes. Defer the Hilt proposal in document 05 until repeated factories or lifetime management justify it. Document the cost and dependency boundaries before adding modules.

## Selected build baseline, 2026-12-14

The owner brief and this review refine the drafts in documents 02–06. No original document was edited. The official matrices support these choices. Local verification results appear below.

| Component | Selection and verification source |
|---|---|
| Build | [AGP 9.3.1](https://developer.android.com/build/releases/agp-9-3-0-release-notes), Gradle 9.6.0, JDK 17 and Build Tools 36.0.0. The [Gradle JVM matrix](https://docs.gradle.org/current/userguide/compatibility.html) requires Gradle 9.8+ for the installed JDK 27. |
| Kotlin | [Kotlin 2.4.21](https://kotlinlang.org/docs/gradle-configure-project.html) supports AGP through 9.3.1 and Gradle through 9.7.0. The draft AGP 9.5.3 exceeds even the documented Kotlin 2.5.0 range. [Android Kotlin support](https://developer.android.com/build/kotlin-support) lists 2.4. |
| Plugins | Use [built-in Kotlin](https://developer.android.com/build/migrate-to-built-in-kotlin), the [root KGP classpath override](https://developer.android.com/build/releases/agp-9-0-0-release-notes) and the [matching Compose compiler](https://developer.android.com/develop/ui/compose/compiler). No Kotlin Android plugin. |
| SDK | [Android 17](https://developer.android.com/about/versions/17/setup-sdk) compile 37.1, target 37, minimum 28. Device testing remains pending. |
| UI | [Compose BOM 2026.12.00](https://developer.android.com/develop/ui/compose/bom) aligns UI, Foundation, Material 3 (1.5.0) and UI tests. [Activity Compose 1.13.0](https://developer.android.com/jetpack/androidx/releases/activity) hosts the UI. |
| Navigation | [Navigation Compose 2.9.8](https://developer.android.com/jetpack/androidx/releases/navigation) supplies NavHost, Back and restored state for five fixed tabs. Chosen over the draft Navigation 3 proposal to use a controller-managed stack. No second copy of the selected route. |
| Tests | [JUnit 4.13.2](https://github.com/junit-team/junit4/releases/tag/r4.13.2) for JVM tests, [coroutines-test 1.11.0](https://github.com/Kotlin/kotlinx.coroutines/releases) for future async tests, [AndroidX runner 1.7.0](https://developer.android.com/jetpack/androidx/releases/test) and [Compose testing](https://developer.android.com/develop/ui/compose/testing) for the real activity. |

## Windows setup

Commands below are for an approved setup. For a local JDK, download the Windows x64 JDK 17 ZIP from [Temurin](https://adoptium.net/temurin/releases/?version=17), verify its published SHA-256, and save it as temurin17.zip under Downloads. These PowerShell assignments affect the current process and its children.

```powershell
$archive = "$HOME\Downloads\temurin17.zip"
Get-FileHash $archive -Algorithm SHA256
# Continue only after comparing the hash.
Expand-Archive -LiteralPath $archive -DestinationPath .tools\jdk17
$env:JAVA_HOME = (Get-ChildItem .tools\jdk17 -Directory | Select-Object -First 1).FullName
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version
javac -version
```

Use the [official Android CLI Windows user installer](https://developer.android.com/tools/agents/android-cli/download) only after approving user installation. Inspect the downloaded script before running. If a new shell is needed, repeat the JDK assignments.

```powershell
curl.exe -fsSL https://dl.google.com/android/cli/latest/windows_x86_64/install.cmd -o "$env:TEMP\fittrack-android.cmd"
Get-Content "$env:TEMP\fittrack-android.cmd"
& "$env:TEMP\fittrack-android.cmd"
android --help
android --version
android info
android sdk --help
android sdk install --help
android sdk list --all
```

Confirm package names against the installed command's output. The [CLI package installer](https://developer.android.com/tools/agents/android-cli/commands/sdk_install) uses slash paths. Review licenses interactively. No agent skill installation or project generation is required.

```powershell
android sdk install platform-tools platforms/android-37.1 build-tools/36.0.0
android info
$env:ANDROID_HOME = Read-Host 'Enter the SDK root reported by android info'
$env:Path = "$env:ANDROID_HOME\platform-tools;$env:ANDROID_HOME\cmdline-tools\latest\bin;$env:Path"
adb version
```

Alternatively, with the official [command-line tools and sdkmanager](https://developer.android.com/tools/sdkmanager) extracted under the chosen SDK root at cmdline-tools/latest, use the same SDK path assignments followed by these commands. SDK Manager uses semicolons in quoted identifiers.

```powershell
sdkmanager --version
sdkmanager --licenses
sdkmanager "platform-tools" "platforms;android-37.1" "build-tools;36.0.0"
```

## Build and run from the repository root

```powershell
.\gradlew.bat --version
.\gradlew.bat :app:tasks --all
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:lintDebug
.\gradlew.bat :app:assembleDebug :app:assembleDebugAndroidTest
```

Inspect app/build/reports/tests/testDebugUnitTest/index.html and app/build/reports/lint-results-debug.html. A skipped test task provides no evidence. For a physical phone, enable USB debugging, connect by USB and approve the computer on the phone. Verify one authorized device shows as device. A configured running emulator also works. [ADB reference](https://developer.android.com/tools/adb).

```powershell
adb devices -l
adb install -r .\app\build\outputs\apk\debug\app-debug.apk
adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n com.fittrack.app/.MainActivity
.\gradlew.bat :app:connectedDebugAndroidTest
```

Confirm the three placeholders, tab selection, rotation, Back to Home, readable labels at large font sizes and absence of permission prompts. Check the merged manifest before approving privacy behavior. The CI job builds instrumentation tests without running them.

## Initial audit before local setup (2026-12-14)

Windows NT 10.0.26300, Git 2.56.0.windows.1. OpenJDK 27 and javac 27 worked by absolute path only. JAVA_HOME, ANDROID_HOME and ANDROID_SDK_ROOT were unset. Global Gradle, Android CLI, SDK Manager, ADB, emulator and AVD Manager were absent from PATH. No SDK was located. Global Gradle is unnecessary.

The [wrapper JAR checksum](https://services.gradle.org/distributions/gradle-9.6.0-wrapper.jar.sha256) matched. The [distribution checksum](https://services.gradle.org/distributions/gradle-9.6.0-bin.zip.sha256) is pinned for first download. Two Windows launcher failure paths were adjusted to exit immediately when Java is missing. The original wrapper checks exited 1 before Gradle startup due to missing Java discovery. No device or CI run occurred.

## FT-002 local verification on 2026-12-15

Compose 1.13.1 animation, foundation, foundation-layout and UI require compile API 37.1. Installed stable Platform 37.1 revision 1 alongside 37.0. The [minor API syntax](https://developer.android.com/build) uses release(37) with minorApiLevel = 1. The CI package is platforms;android-37.1. No dependency or runtime SDK levels changed.

For this checkout, use these process-only settings from the repository root. Skip installation when the tools already exist.

```powershell
$env:JAVA_HOME = "$PWD\.tools\jdk-17"
$env:ANDROID_HOME = "$PWD\.sdk"
$env:ANDROID_USER_HOME = "$PWD\.android"
$env:GRADLE_USER_HOME = "$PWD\.tools\gradle-home"
$env:Path = "$env:JAVA_HOME\bin;$env:ANDROID_HOME\cmdline-tools\latest\bin;$env:ANDROID_HOME\platform-tools;$env:Path"
```

For an existing 37.0 checkout needing only the approved platform addition, inspect `android sdk install --help` and run `android --no-metrics --sdk="$env:ANDROID_HOME" sdk install platforms/android-37.1`.

Each row represents a separate Gradle Wrapper invocation with `--console=plain --max-workers=3`. All returned exit code 0.

| Task | Result |
|---|---|
| :app:checkDebugAarMetadata | Passed in 6s, resolving the 37.0 failure |
| :app:compileDebugKotlin | Passed in 10s |
| :app:testDebugUnitTest | Passed in 24s, DestinationTest ran 2 tests with no failures or skips |
| :app:lintDebug | Passed in 31s with 0 errors and 6 warnings |
| :app:assembleDebug | Passed in 8s, apksigner verified app/build/outputs/apk/debug/app-debug.apk |

Lint flagged available updates to Gradle, AGP, Navigation Compose and the Compose compiler plugin, plus backup rules and the missing app icon. No fixes applied. Device tests and GitHub Actions were not run.

## FT-003 physical device verification

Host ADB initially showed no device, then unauthorized, then one authorized API 36 phone. The first replacement install failed with INSTALL_FAILED_USER_RESTRICTED (Install canceled by user). USB debugging authorization and APK installation approval are separate. Keep the phone unlocked and check for an install confirmation or a device policy restricting USB installs.

The install retry succeeded on Android 16 (API 36). MainActivity cold-launched in 1,343 ms. The existing FitTrackAppTest cases dashboardShowsOnlyPlaceholderSummaries and tabsOpenTheirDestinationsAndReturnHome passed. The connectedDebugAndroidTest task exited 0 in 1m 24s. The report at app/build/reports/androidTests/connected/debug/index.html showed 2 tests, 0 failures and 0 skipped.

After runner cleanup the package was absent. Reinstalling the same debug APK succeeded and MainActivity cold-launched in 1,485 ms. Both launches returned status ok and a live PID after four seconds. Launch-window logcat checks found no matching FitTrack crash or fatal exception. Keep the phone unlocked for app and test APK confirmation prompts on later runs.

### Manual checks after launch

- [ ] Home displays FitTrack, welcome text and three labeled placeholders without fabricated values.
- [ ] Select Home, Workout, Schedule, Progress and Profile. Check that each selected label matches the visible content.
- [ ] From each non-Home tab, press system Back and verify Home appears. Switch between two non-Home tabs and repeat.
- [ ] Rotate on a non-Home tab and rotate back. Verify the tab and content stay selected.
- [ ] Complete M10 for all five tabs following the FT-005 procedure below.

### FT-005 — M10 process-death protocol

1. Start from an empty FitTrack task before each trial. Use only the MAIN/LAUNCHER command above. Avoid mixing a component-only start with an icon launch. Never clear the task during a trial.
2. Run `adb shell dumpsys activity activities | Select-String 'Hist .*com.fittrack.app/.MainActivity'`. Require exactly one record. Note its activity token, task ID and the PID from `adb shell pidof com.fittrack.app`.
3. Repeat separately for Home, Workout, Schedule, Progress and Profile. Confirm the selected label and screen content before pressing system Home. Leave FitTrack in Recents. Open two other apps so Android can cache FitTrack.
4. Check the activity is STOPPED with saved state in dumpsys. Run `adb shell am kill com.fittrack.app`, never force-stop. Check that pidof returns no PID and the task remains in Recents. A surviving PID invalidates the trial even if the kill command returns zero.
5. Reopen only from Recents. Record the new PID, resumed activity token and task ID. Verify the selected tab and content before any taps. A fresh task or unchanged PID cannot establish restoration. For Home, the default screen alone cannot prove state recovery.

The automated activityRecreationRestoresSelectedProgressTab test uses ActivityScenario.recreate() in the same process. Run M10 separately to exercise process death.

#### FT-005 observations on API 36

The original M10 returned Home instead of Progress. A controlled retry restored Progress. Both had two activity records. For the comparison below, the operator selected Progress and reported the result after reopening task 4159 from Recents. ADB supplied activity and process identities. Task reset flags were used only during setup. An initial attempt with a surviving PID was excluded.

| Launch path | PID before → after | Activity restored | Reported screen |
|---|---|---|---|
| A. Component-only am start -n followed by launcher icon | 23971 → 29652 | Top launcher record 44887946 resumed. Lower ADB record 169445461 remained destroyed. | Progress, pass |
| B. MAIN with LAUNCHER only | 29652 → 30327 | Sole record 130509527 resumed. | Home, fail |

The mixed launch reproduced duplication without reproducing the loss. The single-instance run reproduced the loss. Duplication alone does not explain the result. Saved bundles were present in both runs, but their contents were not inspected. Root cause remains open. Only Progress was exercised in this comparison.

FT-005 verification passed lintDebug (0 errors, 6 warnings), testDebugUnitTest (2/2 forced rerun) and connectedDebugAndroidTest (3/3, including activity recreation). The debug APK was reinstalled after runner cleanup. These checks do not resolve trial B.

#### FT-005 follow-up — 2026-12-16

Both temporary diagnostic trials restored Progress. The controller initially had no route, so the old selection helper highlighted Home briefly. The helper now returns null during initialization. All tabs remain visible with no selection until a route arrives. Unknown non-null routes still fall back to Home. The earlier persistent Home result remains unexplained.

On the updated APK, a component-only launch followed by the launcher icon created two records in task 4238. After am kill and a Recents reopen, PID 16177 changed to 20534. The launcher record 90680891 resumed with Progress visible. The original component record 114839964 remained destroyed.

Use [Test-ProcessDeath.ps1](../scripts/Test-ProcessDeath.ps1) from the repository root with the local environment above. Repeat for Home, Workout, Schedule, Progress and Profile. Start resets the FitTrack task. Never run Start between Kill and Verify.

```powershell
$tab = 'Progress'
.\scripts\Test-ProcessDeath.ps1 -Phase Start -Tab $tab
# Confirm the tab content and background the app as described above.
.\scripts\Test-ProcessDeath.ps1 -Phase Kill -Tab $tab
# After confirmed death, reopen via Recents and enter the visible tab.
.\scripts\Test-ProcessDeath.ps1 -Phase Verify -Tab $tab -Observed (Read-Host 'Visible tab')
```

| Tab | Passing check method | Evidence |
|---|---|---|
| Home | Scripted, owner confirmed screen | Same record 142366176, PID 20534 to 21186. Home is also the default. |
| Workout | Scripted with manual ADB verification | Same record 260603349, PID 21186 to 23830, owner confirmed Workout. ADB confirmed delayed exit after the first script check. |
| Schedule | Manually confirmed | Script launched one activity. No confirmed PID change captured. |
| Progress | Manually confirmed | No single-instance PID trace captured for this run. |
| Profile | Manually confirmed | No PID trace captured. |

The updated APK passed debug assembly, lintDebug (0 errors, 6 warnings), testDebugUnitTest (3/3 including noTabIsSelectedWhileNavigationInitializes) and connectedDebugAndroidTest (3/3 on API 36). The debug APK was restored after cleanup.

**FT-005 closed on 2026-12-16.** Initialization fallback fixed and verified. The original intermittent failure was not reproduced during final checks. Its cause remains unconfirmed. Reopen on any new reproduction.

### FT-004 lint review

| Warning | Recommendation |
|---|---|
| Gradle update | Defer until the Kotlin compatibility range is rechecked. |
| AGP update | Defer to a coordinated build tooling upgrade with CI coverage. |
| Navigation Compose update | Defer until navigation and restoration have a verified baseline. |
| Compose compiler update | Defer until the matching Kotlin upgrade is planned. |
| DataExtractionRules | Resolved by [ADR-006](adr/006-backup-and-health-data.md) and legacy and modern storage exclusions. |
| MissingApplicationIcon | Resolved with a vector adaptive FT icon and monochrome layer. |

The 2026-12-16 debug APK contains both backup rules and an adaptive launcher icon. Lint reports 0 errors and 4 version warnings. Verify actual transfer behavior with synthetic data before introducing sensitive storage.

## FT-006 Room verification

Historical checkpoint only. FT-104A replaces the unreleased schema and the five deferred tests below. Use the FT-104A procedure for the current checkout.

[ADR-007](adr/007-room-persistence.md) records the storage boundary. On 2026-12-16, buildEnvironment confirmed KSP 2.3.15, Room plugin 2.8.5, AGP 9.3.1 and Kotlin 2.4.21. Room runtime and compiler resolved to 2.8.5. The existing Gradle 9.6.0 wrapper and JDK 17 remain in use.

With the local PowerShell environment above, verify the build from the repository root.

```powershell
.\gradlew.bat buildEnvironment :app:tasks --all
.\gradlew.bat :app:kspDebugKotlin :app:compileDebugKotlin :app:checkDebugAarMetadata
.\gradlew.bat :app:dependencyInsight --configuration debugRuntimeClasspath --dependency androidx.room:room-runtime
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
```

All listed checks passed across separate invocations. KSP generated FitTrackDatabase_Impl and ExerciseDao_Impl. Review [schema v1](../app/schemas/com.fittrack.app.data.local.FitTrackDatabase/1.json) with every schema change. The generated insert aborts on conflicts. Both APKs built. DestinationTest passed 3/3. Lint reported 0 errors and 3 version warnings. No new APK permissions were requested. Room's invalidation service is unexported.

Device checks were deferred by the owner. With one authorized device run `.\gradlew.bat :app:connectedDebugAndroidTest` and verify all three FitTrackAppTest cases and the following RoomExerciseRepositoryTest cases. Inspect app/build/reports/androidTests/connected/debug/index.html for current results.

| ID | Test | Evidence required |
|---|---|---|
| FT006-T01 | insertAndRetrieveExercise | All fields survive repository round trip with generated ID. |
| FT006-T02 | missingExerciseReturnsNull | An absent ID returns null. |
| FT006-T03 | insertGeneratesDistinctIds | Both records remain independently retrievable. |
| FT006-T04 | nullableFieldsSurviveRoundTrip | Optional values remain null. |
| FT006-T05 | exerciseSurvivesDatabaseReopen | Close and reopen an isolated file, then verify the record. |

The first four cases use fresh in-memory databases. T05 uses a unique temporary database and cleans it up in a finally block. No test uses the production database.

## FT-104A Workout logging

### Verification on 2026-12-16

- KSP and Kotlin compilation passed. Schema v1 contains workouts, exercises and workout_sets. The merged debug manifest adds no permissions.
- First instrumented compilation failed because RoomDatabase does not support Kotlin Closeable.use. Replaced it with explicit finally cleanup. Corrected a plural lint warning. Final combined offline build passed with both APKs, 27/27 JVM tests (3 navigation, 14 validation, 10 ViewModel) and lint at 0 errors, 4 version warnings (AGP, Navigation, Coroutines Android and Compose compiler). Both Compose test classes use the deprecated rule. Migrate together after checking dispatcher behavior on a device. Android metrics initialization failed in the sandbox without blocking the build.
- Supplemental SDK sqlite3 in-memory check used exported CREATE statements and DAO queries. Empty and partially populated sessions failed the completion predicate. A populated session passed. Active history was empty, normalized suggestions returned the latest spelling, completed history counted two exercises and three sets, and integrity and foreign key checks passed.
- Host ADB listed no devices. The single connected invocation failed with DeviceException (No connected devices!). Zero device tests ran. All 17 repository tests, four Compose tests and manual recovery remain pending. Owner review required.

See [ADR-008](adr/008-workout-logging.md). The revised [schema v1](../app/schemas/com.fittrack.app.data.local.FitTrackDatabase/1.json) is incompatible with an existing FT-006 database. Use an isolated, clean development profile. Do not clear existing records. Confirm the device is disposable before instrumentation because Gradle can remove the debug app during cleanup.

The Workout graph shares one WorkoutViewModel between landing and active screens. HistoryViewModel and DetailViewModel observe completed sessions. Lifecycle Compose 2.10.0 and Coroutines Android 1.11.0 are declared explicitly for ViewModel creation, lifecycle-aware collection and main-thread dispatch. No build tool versions changed.

### Verification on 2026-12-19

The first API 36 run failed all 21 tests with NoSuchMethodError in coroutine test setup. Aligned Coroutines Android 1.9.0 with Test using their shared 1.11.0 catalog entry. The offline local command below for JVM tests, lint and both APKs passed with 27/27 JVM tests and one Compose compiler version warning. The first aligned connectedDebugAndroidTest invocation stopped at INSTALL_FAILED_USER_RESTRICTED for the test APK. The approved retry passed all 17 Room and four Compose tests with zero skips. Restored the debug APK after cleanup. Owner review remains pending.

#### FT-104A manual verification on Android 16 (API 36), 2026-12-19

The owner confirmed all 13 checks on the phone. ADB supplied the process and task evidence below.

| Check | Result |
|---|---|
| M01–M04 | Passed. Dashboard, start, blank and whitespace rejection, two ordered exercises. |
| M05 | Passed after retest. The initially saved values were within limits. Exact inputs of 20.1234 kg and 2001 kg were rejected. |
| M06–M08 | Passed. Six sets including zero kg, independent numbering, case-insensitive suggestions and resume after switching tabs. Explicit Add allowed a repeated name. The extra empty exercise was removed. |
| M09 | Passed. After saved state and am kill, task 305 resumed with PID 5223 replacing 18586. The unfinished workout restored with all six sets. |
| M10–M11 | Passed. Finish opened read-only details. History showed one workout, two exercises and six sets with the expected values and timestamp. |
| M12 | Passed. Swiping away task 305 ended its process. A cold launcher start created task 311 with PID 6507. History and details persisted. |
| M13 | Passed. Android recorded LOW_MEMORY for PID 6507 before am kill was needed. Task 311 retained saved state. Recents restored completed details with PID 8984, all six sets and the original timestamp. |

From the repository root with the local environment above, run the following.

```powershell
.\gradlew.bat --offline --max-workers=3 :app:kspDebugKotlin :app:compileDebugKotlin
.\gradlew.bat --offline --max-workers=3 :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:assembleDebug :app:lintDebug --continue
adb devices -l
.\gradlew.bat --offline --max-workers=3 :app:connectedDebugAndroidTest
```

| Coverage | Tests and expectations |
|---|---|
| U01–14 | WorkoutInputTest validates cleaned names of 1–100 characters, reps 1–1000, kg 0–2000 including bodyweight, up to three fractional digits, locale separator or dot, malformed and overflowing values. |
| U15–24 | WorkoutViewModelTest checks start, resume, duplicate taps, suggestions, accepted and rejected writes, retry, finish and history/detail loading. DestinationTest additionally checks nested route selection. |
| D01–05 | RoomWorkoutRepositoryTest covers missing records, repeated and concurrent start, active exclusion and orphan rejection. |
| D06–10 | Repeated names, exercise and set ordering, exact grams, deduplication, literal matching, five most recent suggestions and empty removal. |
| D11–15 | Invalid inputs, atomic finish, history order and totals, completed immutability and missing parents. |
| D16–17 | activeReopens and completedReopens compare full records after closing and reopening unique temporary files. |
| UI | WorkoutFlowTest.completeWorkoutAndReviewSavedHistory logs two synthetic sets, finishes, opens history and checks detail. FitTrackAppTest retains the three shell regressions. |

For a manual recovery check, start a workout, add Test row and log 10 reps at 20.5 kg. Wait for the set to appear. Background and follow the FT-005 process-death procedure above. Verify the same set after reopening or resuming from Workout. Finish once. Restart and check one completed item, one exercise, one set, correct date and detail. Check a second workout suggests the saved name. Blank, zero reps, negative and malformed values must not write. Zero kg is valid. Unsubmitted fields are drafts and may be lost. Database reopen tests alone cannot establish process-death recovery.
