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
adb shell am start -W -n com.fittrack.app/.MainActivity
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
