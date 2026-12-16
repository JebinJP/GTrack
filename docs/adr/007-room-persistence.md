# ADR-007 — Room persistence for local exercise records

## Status

Approved for FT-006 implementation on 2026-12-16. Supersedes the Room deferral in [ADR-004](004-persistence.md). DataStore remains deferred.

## Context

The first storage slice supports UC-02 and FT-102. FR-005 defines the exercise fields and FR-008 requires preserving references when archiving. NFR-004 and NFR-008 require durable history and private storage. This slice tests the storage boundary without exposing editing or collecting user records.

## Decision

Use Room 2.8.5 with KSP2 2.3.15 in the existing app module. FitTrackApplication lazily owns one AppContainer. Inject the database into the container and its DAO into RoomExerciseRepository. Keep the repository interface and Exercise in pure Kotlin. Data owns SQL, mapping and entities.

Use the private fittrack.db file and retain [ADR-006](006-backup-and-health-data.md) exclusions. Schema v1 has one exercises table. Zero requests a generated local ID. The caller uses the returned ID. Names are required and have no uniqueness constraint. archived_at stores nullable UTC epoch milliseconds. Null denotes an active record. Insert conflicts abort. Name validation, archive behavior, export and deletion need separate approval before user entry.

## Alternatives considered

Direct DAO access would leak Room types across the boundary. A throwaway table would leave a migration obligation. The current graph needs only constructor injection.

## Consequences

Preserve exported schema snapshots in app/schemas. Review generated SQL and add explicit migrations with migration tests before changing a released schema. Never use destructive fallback. Close each test database and delete only the unique synthetic test file. A reopen test exercises file persistence without proving process restoration, device restart or migration behavior.
