# 0008. DataStore for preferences

Status: accepted (2026-11-03), amended 2026-11-14 by ADR-0040

## Context
Settings need a multiplatform key-value store.

## Decision
DataStore 1.3.0 (`datastore-preferences-core`) on both targets. On desktop the file lives in the per-user config folder from `AppDirs` (ADR-0050).

## Consequences
Settings only, never blobs (stated in AGENTS.md).
