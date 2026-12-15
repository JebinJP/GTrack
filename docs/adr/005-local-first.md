# ADR-005 — Local-first privacy

## Status

Proposed for owner review, 2026-12-14

## Context

Fitness data is sensitive. The initial shell needs no personal information.

## Decision

Declare no permissions, disable app backup, and use static placeholder text. Keep future core workflows offline and defer any external exchange to explicit requirements.

## Alternatives considered

A backend or account would add access controls and network dependencies without supporting a shell requirement.

## Consequences

Review merged permissions before release. Revisit device transfer, backup exclusions, loss recovery and consent before collecting data.
