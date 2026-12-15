# Contributing to FitTrack

## Workflow

Review the [backlog](docs/07-backlog.md), SRS and workflows, then agree on acceptance examples, design, implementation tasks and tests with the owner. Record design tradeoffs under docs/adr. Work on one approved slice at a time.

Branch from main using feature/FT-102-exercises, fix/FT-102-validation, refactor/workout-repository, docs/update-architecture or chore/project-setup. Keep main stable. Inspect git status, git diff and new files before review. Use Conventional Commits such as `test(navigation): verify dashboard selection`. Codex needs explicit permission to commit, push, merge or publish. Preserve history and remotes.

## Kotlin conventions

Follow [Kotlin conventions](https://kotlinlang.org/docs/coding-conventions.html). Use lowercase packages, PascalCase for classes, interfaces, composables and their files, camelCase for functions and variables, and UPPER_SNAKE_CASE for constants. Prefer names such as ExerciseEntity, CreateExerciseUseCase, ExerciseViewModel, ExerciseUiState and ExerciseScreen. Keep code focused, use immutable properties by default and avoid unexplained abbreviations.

## Verification and review

Run the [PowerShell checks](docs/08-foundation.md). Favor JVM tests for state, validation and calculations. Use kotlinx-coroutines-test for asynchronous state. Add Room integration and migration tests with persistence. Use Compose tests for visible behavior and device checks for platform boundaries. Keep fixtures synthetic.

A PR to main should link its task, requirement IDs, acceptance examples, changes, test names, actual results, unrun checks, privacy impact and remaining risks. Include screenshots for UI changes when available. Review the diff, CI output and device evidence. Resolve failures and obtain owner approval before merge. Update the changelog before tagging a release. No automated deployment.
