# ADR-008 Local workout logging

## Status

Accepted for FT-104A. Supersedes the placeholder exercise model in ADR-007.

## Context

An interrupted workout needs to survive process loss. History should retain the names and ordering recorded at the time. The initial database has never shipped.

## Decision

Replace the development schema at version 1 with workouts, exercise instances and sets. Each workout keeps a start timestamp and time zone. A null finish timestamp identifies the active workout. Room serializes the active lookup and insert in one transaction. All mutations check the active parent inside their transaction. Unique parent and ordinal pairs preserve order. Store weight as whole grams.

Names belong to the session. Match normalized prior names literally, returning the five most recent distinct matches. Repeated names within a session remain separate exercises. A session can finish only when every exercise has at least one set and the session contains an exercise.

The graph-scoped ViewModel holds drafts. Room owns accepted data. Navigation carries only IDs into completed details. Existing backup exclusions apply. No network, telemetry or permission is needed for logging.

## Alternatives considered

A reusable exercise catalog would expand scope and introduce rename semantics. Saving only on Finish would lose accepted work. Floating point weights would complicate exact round trips.

## Consequences

An existing FT-006 database has a different identity hash. Use a clean test profile. Never clear records automatically or enable destructive fallback. Resolve any existing data with the owner before upgrading. After release, version schema changes and test explicit migrations.

Unsubmitted form text may be lost on process death. History is immutable in this slice. There is no recovery from device loss through sync or backups.
