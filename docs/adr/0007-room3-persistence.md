# 0007. Room 3 everywhere, Apollo cache in memory

Status: accepted (2026-11-03)

## Context
Room 3.0 (stable since July 2026) supports wasm/js through `androidx.sqlite:sqlite-web`. SQLDelight was the alternative. Apollo's SQL cache would add a second SQL stack.

## Decision
Room 3 for app data on all targets. Entities, DAOs, `@Database`, migrations and builder config live in commonMain. The only platform code is `expect fun platformDatabaseBuilder()`: `nonWebMain` uses `BundledSQLiteDriver` (path differs per platform; the Android Context comes from DI), and `webMain` uses `WebWorkerSQLiteDriver` with androidx `worker.js`. The Apollo normalized cache is memory-only.

## Consequences
One SQL stack, and offline behaviour comes from repositories. The bundled driver ships native libs, giving a larger universal APK. Web needs worker packaging and must not override the single connection pool. Konsist: only one `actual` in `core:database`.
