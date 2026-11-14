# 0042. Keep common code portable

Status: accepted (2026-11-14)

## Context
Android and desktop both run on the JVM, so JVM-only shortcuts such as mocking libraries would now work in tests. Another platform may be added later.

## Decision
Keep the cheap portability rules. Every `NavKey` serializer is registered explicitly; desktop needs this anyway, because the reflection overload of `rememberNavBackStack` exists on Android only. Tests use fakes, never a mocking library (`[AF-TEST-01]`). No extra compile-only target runs in CI to prove portability.

## Consequences
Adding a platform later needs no migration of tests or navigation. The compiler keeps JDK APIs out of commonMain, but without a guard target a behaviour that only works on the JVM could go unnoticed.
