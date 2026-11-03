# 0008. DataStore for preferences

Status: accepted (2026-11-03)

## Context
Settings need a KMP key-value store that works on wasm.

## Decision
DataStore 1.3.0 (`datastore-preferences-core`). Web uses WebStorage (`localStorage`).

## Consequences
About 5 MB browser cap, so settings only, never blobs (stated in AGENTS.md).
