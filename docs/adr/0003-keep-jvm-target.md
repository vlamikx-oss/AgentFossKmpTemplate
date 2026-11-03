# 0003. Declare jvm() in all shared modules before a desktop app exists

Status: accepted (2026-11-03)

## Context
Desktop is deferred. Host tests and Roborazzi benefit from a JVM target.

## Decision
`agentfoss.kmp.library` declares `androidLibrary`, `jvm()` and `wasmJs`. No `:app:desktop` yet.

## Consequences
Fast commonTest on JVM and Room in-memory tests. A third compile target in CI. `nonWebMain` hierarchy group (android + jvm). Desktop later costs one module.
