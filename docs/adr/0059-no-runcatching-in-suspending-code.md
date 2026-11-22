# 0059. No `runCatching` in suspending code

Status: accepted (2026-11-22), by ticket 15.

## Context
`runCatching` catches every `Throwable`, `CancellationException` included. In a `suspend` function or a coroutine it turns a cancellation into a failed `Result`, so the coroutine keeps running after its scope was cancelled: a closed screen still loads, and a test hangs or passes for the wrong reason. detekt's `SuspendFunSwallowedCancellation` (ADR-0017) only sees direct calls in a suspend function.

## Decision
Suspending code uses `runSuspendCatching` from `core:common`, which rethrows a `CancellationException` and captures any other failure. `[AF-COROUTINE-01]` fails on `runCatching` in a `suspend` function and in a `launch` or `async` block, in main and test code.

## Consequences
Plain, non-suspending code may still use `runCatching`. The check reads source text, so a `runCatching` hidden behind a helper isn't caught.
