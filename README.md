# FitTrack

FitTrack is a planned Android phone app for workout logs, activity, sleep estimates, weight, calorie intake and progress. Core records should work offline.

The Kotlin shell has five tabs and three labeled dashboard placeholders. It does not collect fitness data. The [Room storage layer](docs/adr/007-room-persistence.md) is wired lazily and has no UI entry point. Device verification for FT-006 is pending. See the [iteration plan and backlog](docs/07-backlog.md). Run the read-only environment check from PowerShell at the repository root.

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
