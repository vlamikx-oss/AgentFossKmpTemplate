# 0036. Architecture checks: Konsist module, graph assert, DAGP report-only

Status: accepted (2026-11-03), amended 2026-11-14 by ADR-0041

## Context
Konsist needs a JVM test scanning all modules. DAGP's support for the Android-KMP plugin is undocumented.

## Decision
Konsist lives in `:architecture-tests` (not `core:testing`). module-graph-assert in the root covers `commonMainApi`/`commonMainImplementation`/`androidMainImplementation`/`jvmMainImplementation`. DAGP `buildHealth` is report-only until S9 passes.

## Consequences
module-graph-assert isn't Isolated-Projects-safe, which is acceptable since Isolated Projects is off.
