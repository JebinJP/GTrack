# FitTrack engineering rules

Follow [CONTRIBUTING.md](CONTRIBUTING.md) and [the current build guide](docs/08-foundation.md).
Use the existing skeleton. Do not regenerate the checkout. Keep Gradle versions fixed in gradle/libs.versions.toml and use AGP built-in Kotlin. Never apply org.jetbrains.kotlin.android alongside it.
Use the navigation back stack for selection. Introduce a ViewModel with immutable StateFlow when screen logic warrants one.
Do not collect data or add permissions without an approved requirement. Never install tools or change machine settings without owner approval.

Use PowerShell, Android CLI, SDK command-line tools and the repository Gradle Wrapper. Never use or require Android Studio. VS Code is optional. Application code is Kotlin only. Use Compose and Gradle Kotlin DSL.

1. Read the relevant scope, SRS rows, workflows and architecture in docs/02 through docs/08. Identify the backlog ID, acceptance criteria, risks and proposed tests. Obtain plan approval before implementation.
2. Work on a short-lived branch such as feature/FT-102-exercises. Keep one app module. Use immutable StateFlow screen state and events, constructor injection and domain repository contracts. Keep domain free of Android, Compose and Room. Keep database details in data. Document and seek approval for toolchain changes.
3. Run relevant tests, lint and a debug build using the commands in docs/08-foundation.md when the wrapper exists. Record actual commands, outcomes and skipped checks. Use synthetic test data. Never log or commit personal records, credentials, signing material or local paths.
4. Update traceability with test names, evidence and review status. Use Conventional Commits. Require review and approval before merge. Do not commit, push, merge or publish without explicit instructions.
