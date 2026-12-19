# FitTrack

FitTrack is a planned Android phone app for workout logs, activity, sleep estimates, weight, calorie intake and progress. Core records should work offline.

Use Workout to start or resume a session, add exercises and log sets in kilograms. Finish opens read-only details. Workout History lists completed sessions. Accepted records stay on the phone in [Room](docs/adr/008-workout-logging.md). Dashboard summaries remain placeholders. API 36 automated tests and all 13 manual workout checks passed. See the [backlog](docs/07-backlog.md) and [verification guide](docs/08-foundation.md#ft-104a-workout-logging) before testing on a phone with an earlier development database.

Run the read-only environment check from PowerShell at the repository root.

```powershell
powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File .\scripts\Check-Environment.ps1
```

The check exits with code 1 when tools are missing. Use the [current Windows commands](docs/08-foundation.md) for this checkout. The [original setup proposal](docs/06-development-environment-setup.md) includes scaffolding for a new project. Skip scaffolding here. VS Code is optional.

With JDK 17 and SDK 37 configured, use PowerShell at the repository root.

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

## Project documents

- [Vision](docs/01-project-vision.md) and [scope](docs/02-project-scope.md)
- [Requirements](docs/03-software-requirements-specification.md) and [workflows](docs/04-use-cases-and-workflows.md)
- [Proposed stack](docs/05-technology-stack.md) and [architecture decisions](docs/08-foundation.md)
- [Contribution and testing](CONTRIBUTING.md), [Codex instructions](AGENTS.md) and [changelog](CHANGELOG.md)
- Architecture records for [layers](docs/adr/001-architecture.md), [injection](docs/adr/002-injection.md), [modules](docs/adr/003-modules.md), [persistence](docs/adr/004-persistence.md), [privacy](docs/adr/005-local-first.md) and [backup exclusions](docs/adr/006-backup-and-health-data.md)
