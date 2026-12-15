# ADR-002 — Constructor injection

## Status

Proposed for owner review, 2026-12-14

## Context

The shell has no services to construct.

## Decision

Pass dependencies explicitly through constructors. Introduce an application container for shared instances once needed.

## Alternatives considered

Hilt adds a plugin and generated code. A service locator hides dependencies.

## Consequences

Tests can pass fakes. Revisit Hilt when factory or lifetime management becomes repetitive.
