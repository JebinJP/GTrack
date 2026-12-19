# Changelog

## Unreleased

- Verified FT-104A on Android 16 with 21 connected tests and 13 manual checks, including active workout recovery, cold restart and completed details restored after a low-memory exit.

- FT-104A adds local workout logging, exercise suggestions, resume and read-only history. The revised unreleased Room schema replaces the FT-006 placeholder at version 1. Existing development databases are incompatible. See ADR-008.

- Added Room exercise storage, constructor injection, schema v1 and five instrumented repository tests. Device execution is pending. The UI is unchanged.

- Prepared the FitTrack Android shell, Material 3 dashboard placeholders and five navigation tabs.
- Added Gradle Wrapper, Kotlin build configuration, JVM and device tests, and a GitHub Actions verification workflow.
- Verified local debug assembly, two JVM tests and lint with six warnings. Documented architecture, setup and contribution rules.
- Recovered from INSTALL_FAILED_USER_RESTRICTED on an Android 16 phone. Verified cold launch and passed both connected Compose tests for dashboard placeholders and navigation. Manual lifecycle checks remain pending.
