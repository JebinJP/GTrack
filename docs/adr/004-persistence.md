# ADR-004 — Defer persistence

## Status

Proposed for owner review, 2026-12-14

## Context

The foundation brief supersedes the earlier Room milestone. There are no records yet.

## Decision

Add Room for relational records and DataStore for preferences only with approved data requirements. Put DAOs, entities and mappers behind data repositories.

## Alternatives considered

A single preferences file cannot enforce relational integrity. Empty database scaffolding would commit to a schema prematurely.

## Consequences

Before storing records define units, schema migration tests, in-memory DAO tests, export and deletion behavior.
