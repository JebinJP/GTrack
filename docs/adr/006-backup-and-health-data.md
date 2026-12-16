# ADR-006 — Backup exclusions and health data privacy

## Status

Accepted for implementation on 2026-12-16. Extends ADR-005 and addresses NFR-006 and NFR-008.

## Context

Future workout, nutrition and sleep records can reveal sensitive information. The shell stores no health records. [Android backup guidance](https://developer.android.com/identity/data/autobackup) describes differences in device transfer behavior across manufacturers even when app backup is disabled.

## Decision

Keep allowBackup disabled. Exclude the entire app storage scope from legacy full backup and from cloud and device transfer under Android 12+ extraction rules. Cover files, databases, preferences, root directories, their device-protected equivalents and app-specific external files. Do not enable cross-platform migration.

Collect only the data required by an approved feature. Default to credential-protected internal storage. Keep health records out of shared storage, logs, analytics and network traffic. Require separate review for any permission, export, migration or change to these exclusions. Use synthetic fixtures in tests.

## Alternatives considered

Default backup simplifies recovery but exposes sensitive records to additional systems. The manifest flag alone leaves device-transfer behavior dependent on the manufacturer. Selective inclusion would require ongoing review as the schema changes.

## Consequences

Uninstall, loss or replacement can permanently remove records. Explain this before collecting user data and design user-controlled export separately. Verify packaged exclusions and exercise backup and transfer with synthetic records on supported Android versions before shipping persistence. XML inspection alone cannot establish vendor behavior.
