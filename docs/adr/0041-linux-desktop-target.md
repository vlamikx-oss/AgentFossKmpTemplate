# 0041. Linux desktop as the second target, from the walking skeleton

Status: accepted (2026-11-14)

## Context
With web gone, the `jvm()` target already declared in every shared module (ADR-0003) can back a real app. Each operating system must package on its own runner, and only Linux can be verified by the owner.

## Decision
`:app:desktop` ships in v1 and exists from the walking skeleton, so every feature ticket is checked on Android and desktop. Linux x64 is the only supported, CI-tested and packaged desktop. Windows, macOS and Linux arm64 are adaptation points: the code should run, but nothing is packaged or tested. `./gradlew :app:desktop:run` is the fast run loop for agents and developers, because it needs no emulator.

## Consequences
Desktop-only polish comes in later tickets: packaging (ADR-0045) and the desktop shell (ADR-0050). The accepted desktop limits are in ADR-0048.
