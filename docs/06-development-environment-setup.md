# 06 — Development Environment Setup (No Android Studio)

| Field | Value |
|---|---|
| Project | FitTrack |
| Document ID | FT-DOC-006 |
| Version | 0.1.0-draft |
| Date | 2026-12-14 |
| Status | Proposed setup; verify on the project owner's Windows machine |

## 1. Decision

FitTrack will be developed without Android Studio. The intended workflow is Codex + terminal + the official Android CLI + Gradle Wrapper. VS Code is the suggested editor, but it is not a build tool and may be replaced with another editor.

This is a supported terminal-first approach: Android publishes an official CLI for scaffolding, SDK management, building, installing, running, managing virtual devices and inspecting Android apps. Android's agent-development guidance explicitly recommends integrating Android CLI into an existing coding-agent workflow for developers who prefer their current editor and terminal.

## 2. Required tools

| Tool | Required? | Purpose |
|---|---|---|
| Windows Terminal / PowerShell | Yes | Run setup, Gradle, Git and Android CLI commands. |
| Git | Yes | Version control and feature branches. |
| JDK | Yes | Runs Gradle and Android build plugins. Version must match the chosen Gradle/AGP compatibility requirements. |
| Android CLI | Yes | SDK, project scaffolding, emulator, build/run/install and inspection workflows. |
| Codex | Yes for the planned AI-assisted workflow | Reads/writes project files and executes commands with approval. |
| VS Code | Optional, recommended | Lightweight code and documentation editor. |
| Physical Android phone | Strongly recommended; required for final sensor validation | Tests real step collection, permissions and background behavior. |
| Android Emulator | Optional | Repeatable UI and API-level testing where hardware virtualization is available. |

## 3. Windows setup sequence

Complete these steps in order. Do not install every Android package until the project template and SDK baseline are selected.

### 3.1 Check existing tools

Open PowerShell and run:

```powershell
git --version
java -version
where.exe java
```

If Git is missing, install Git for Windows. If Java is missing or incompatible with the selected Android Gradle Plugin, install a compatible JDK. Do not install a JDK version based on guesswork; confirm the compatibility matrix when selecting the Android Gradle Plugin and Gradle wrapper.

### 3.2 Install Android CLI

The official Android CLI download page currently lists Windows installation using WinGet:

```powershell
winget install --id Google.AndroidCLI
```

Alternatively, use the Windows installer linked from the official Android CLI download page. After installation, open a new PowerShell window and verify:

```powershell
android --version
android --help
```

Official instructions: <https://developer.android.com/tools/agents/android-cli/download>

### 3.3 Initialize Android CLI

Run:

```powershell
android init
android info
```

`android init` initializes the CLI environment and installs its bundled agent skill into detected agent skill directories. Review the output and verify whether the Codex environment is detected. If not, configure the Android CLI skill for the Codex project manually using the official Android CLI/skills instructions.

### 3.4 Inspect and install SDK packages

Inspect available packages before selecting versions:

```powershell
android sdk list
```

The Android CLI SDK manager uses package paths such as `platforms/android-<API>` and `platform-tools`. Install only the platform, build tools, platform tools and emulator packages needed by the selected project template and Android Gradle Plugin. For example, the CLI's documented syntax is:

```powershell
android sdk install <package-path>
```

Do not copy an API or Build Tools version from an old tutorial without checking the selected AGP compatibility and current stable packages. Accept Android SDK licenses when prompted.

Official command reference: <https://developer.android.com/tools/agents/android-cli/commands/sdk>

### 3.5 Scaffold a minimal Compose project

Inspect available templates first:

```powershell
android create --list
```

After confirming the template name and package identifier, create a clean starter project. The official CLI supports options for app name, application ID, namespace, output directory and minimum SDK. Example shape (replace values with approved project values):

```powershell
android create --name="FitTrack" --application-id=com.fittrack.app --namespace=com.fittrack --output=FitTrack <confirmed-compose-template>
```

Do not use `--force` on a directory containing project work. Review generated files, Gradle plugin versions, wrapper version, SDK settings and Compose template before making the first commit.

Official command reference: <https://developer.android.com/tools/agents/android-cli/commands/create>

### 3.6 Open the repository in an editor and configure Git

Open the generated folder in VS Code if chosen. The editor is not responsible for Android builds. The Gradle Wrapper and Android CLI remain the source of truth.

Initialize Git and create the first baseline commit only after confirming that the generated project builds. Add `.gitignore` before staging. Never commit local SDK paths, passwords, signing keys, personal health exports or generated build output.

### 3.7 Build and test from the terminal

Use the project's Gradle Wrapper in PowerShell:

```powershell
.\gradlew.bat tasks
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

Exact task names depend on generated modules and variants. For quick Android CLI builds, the official CLI also supports `android build` and Gradle task targets.

The Gradle Wrapper must be committed to Git so every developer and CI runner uses the project's pinned Gradle distribution.

### 3.8 Test on a physical Android phone

On the phone, enable Developer options and USB debugging, connect it with a data-capable cable, authorize the computer, then verify the connection with:

```powershell
adb devices
```

Use the generated debug install/run tasks or Android CLI to deploy the app. A real phone is important for validating step collection, Usage Access, permissions, manufacturer battery restrictions and background behavior.

### 3.9 Optional emulator setup

If the computer supports hardware virtualization and has sufficient memory, use Android CLI to install the appropriate emulator package, create an AVD and start it. Confirm the exact command syntax using `android emulator --help` and the official emulator command reference. An emulator is useful for UI and regression testing but does not replace physical-device sensor testing.

## 4. Important editor limitation

VS Code can edit Kotlin and Gradle files, and Codex can operate on the repository through the terminal. However, do not assume the VS Code Gradle for Java extension provides Android project support: Gradle's official documentation states that its VS Code integration is for Java Gradle projects, not Android. Run Android-specific tasks with Android CLI and the Gradle Wrapper.

If Kotlin language services in the selected editor are limited, rely on command-line compilation, Gradle tests, Android Lint, code review and Codex inspection. Treat successful builds and tests—not editor hints—as the authoritative verification.

## 5. Codex project instructions

The root `AGENTS.md` should eventually document the exact commands confirmed on the machine. At minimum, include:

- Android Studio is not used or required.
- Use Android CLI for SDK, device and emulator operations.
- Use the committed Gradle Wrapper for builds and tests.
- Do not alter toolchain versions without an approved change and compatibility check.
- Before implementation, read relevant SRS and architecture documents.
- After implementation, run relevant unit tests, Android Lint and a debug build.
- Report commands actually executed and their results; never claim unexecuted tests passed.
- Do not commit, push, merge or publish unless explicitly instructed.

## 6. Environment acceptance criteria

The environment is ready only when all of the following are true:

- [ ] Git is available in PowerShell.
- [ ] A compatible JDK is available and `java -version` succeeds.
- [ ] Android CLI is installed and `android --version` succeeds.
- [ ] Android SDK location is configured and visible through `android info`.
- [ ] Required SDK packages are installed and licenses accepted.
- [ ] A minimal Compose project can be generated without Android Studio.
- [ ] The Gradle Wrapper can list tasks and build a debug APK.
- [ ] Unit tests execute from the command line.
- [ ] The app can be installed and launched on a physical phone or configured emulator.
- [ ] Codex can read the project instructions, modify a test file in a controlled test branch, run Gradle tasks and report their output.

## 7. Official references

1. [Android CLI overview](https://developer.android.com/tools/agents/android-cli) — supported terminal-first Android development workflows.
2. [Android CLI installation](https://developer.android.com/tools/agents/android-cli/download) — Windows installation methods.
3. [Android CLI command reference](https://developer.android.com/tools/agents/android-cli/commands) — command index.
4. [Android CLI SDK management](https://developer.android.com/tools/agents/android-cli/commands/sdk) — package management.
5. [Android CLI project creation](https://developer.android.com/tools/agents/android-cli/commands/create) — project templates and options.
6. [Android CLI build](https://developer.android.com/tools/agents/android-cli/commands/build) — build references and Gradle tasks.
7. [Build apps from the command line](https://developer.android.com/build/building-cmdline) — Gradle Wrapper, debug APK and install tasks.
8. [Java versions in Android builds](https://developer.android.com/build/jdks) — JDK selection and Gradle runtime.
9. [Gradle in IDEs](https://docs.gradle.org/current/userguide/gradle_ides.html) — IDE integration notes, including VS Code limitations.
10. [Build Android apps with AI agents](https://developer.android.com/tools/agents) — project instructions, agent tooling and verification.
11. [Get started building Android apps with AI agents](https://developer.android.com/tools/agents/quickstart) — recommendations for developers using an existing CLI workflow.
