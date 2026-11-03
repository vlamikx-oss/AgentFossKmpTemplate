# 0017. Lint stack with detekt 2.0 pre-release

Status: accepted (2026-11-03)

## Context
detekt stable 1.23.8 can't analyse Kotlin 2.4 / AGP 9. 2.0 exists only as alpha. §1 allows pre-releases when no stable artifact provides the capability.

## Decision
Spotless + ktlint (format), detekt 2.0 alpha + compose-rules + coroutines rules (`SuspendFunSwallowedCancellation` enabled, `InjectDispatcher`), Konsist, and Android Lint.

## Consequences
A catalog comment names detekt 2.0.0 stable as the replacement. Renovate moves to it when it ships. Alpha breakage is possible.
