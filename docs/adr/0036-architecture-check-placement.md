# 0036. Architecture checks: Konsist module, graph assert, DAGP report-only

Status: accepted (2026-11-03), amended 2026-11-14 by ADR-0041, amended 2026-11-21 after spike S9 (below)

## Context
Konsist needs a JVM test scanning all modules. DAGP's support for the Android-KMP plugin is undocumented.

## Decision
Konsist lives in `:architecture-tests` (not `core:testing`). module-graph-assert in the root covers `commonMainApi`/`commonMainImplementation`/`androidMainImplementation`/`jvmMainImplementation`. DAGP `buildHealth` is report-only until S9 passes.

## Consequences
module-graph-assert isn't Isolated-Projects-safe, which is acceptable since Isolated Projects is off.

## Amendment (2026-11-21): spike S9
- **module-graph-assert passed.** On the Android-KMP plugin it reads all four configurations. A planted `domain` → `api` dependency in `commonMain`, `androidMain` and `jvmMain` each failed `assertModuleGraph`. It stays the graph check; no convention-plugin task replaces it.
- **DAGP failed, so it stays report-only.** `buildHealth` runs on every module without an error, but its advice for KMP modules is wrong in ways that would break the build if followed:
  - it calls `lifecycle-runtime-compose` unused in a Presentation layer whose Routes call `collectAsStateWithLifecycle()`;
  - it tells `:app:shared` to move Feature dependencies from `commonMain` to `androidMain` only, which would break the desktop graph;
  - it asks for AndroidX artifacts next to the JetBrains ones they are the Android variant of;
  - it calls the desktop app's Compose runtime unused, though the app can't start without it.

  `buildHealth` is in `ciCheck` and fails on nothing. Retry the spike when DAGP documents Android-KMP support.
