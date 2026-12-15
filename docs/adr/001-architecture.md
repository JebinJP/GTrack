# ADR-001 — Layered MVVM and unidirectional data flow

## Status

Proposed for owner review, 2026-12-14

## Context

Screen logic will grow as logging starts.

## Decision

Render immutable state in Compose and send actions to a ViewModel when screen logic arrives. Collect StateFlow with lifecycle awareness. Keep business rules and repository contracts in plain Kotlin domain code. Data implements contracts and owns mapping. Core contains theme and navigation.

## Alternatives considered

Database calls in composables couple rendering to storage. A ViewModel mirroring the current tab would duplicate state.

## Consequences

The shell uses Navigation Compose as the single owner of selection. Domain, data and ViewModel classes wait for real responsibilities.
