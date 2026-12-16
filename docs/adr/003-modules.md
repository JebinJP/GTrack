# ADR-003 — One application module

## Status

Proposed for owner review, 2026-12-14

## Context

The first release targets Android phones only.

## Decision

Keep :app and the conventional main, test and androidTest source sets. Add packages when used.

## Alternatives considered

One module per layer adds build wiring before independent builds are useful.

## Consequences

Review imports to maintain boundaries. Require evidence of reuse, isolation or build cost before splitting.
