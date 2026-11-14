# 0047. No ProGuard for the desktop release; packaging runs on the Gradle JDK

Status: accepted (2026-11-14)

## Context
Compose shrinks desktop release builds with ProGuard by default. Its bundled ProGuard predates Kotlin 2.4, likely ignores the keep rules that libraries ship, and reads `jmods` from the JDK, which Temurin 25 doesn't include. The package tasks also ignore the Gradle toolchain and use the JDK that runs Gradle.

## Decision
ProGuard is disabled for the desktop release build type. CI runs Gradle on JDK 25 for packaging. Spike S15 confirms that packaging works on Temurin 25; if it doesn't, the desktop job runs on JetBrains Runtime 25. Compose Hot Reload stays bundled but optional, because it needs JetBrains Runtime.

## Consequences
A larger download, though the bundled Java runtime dominates the size. No JDK vendor is pinned, so ADR-0005 stands. Enabling ProGuard is an adaptation point: override the ProGuard version, write keep rules and package on a JDK that ships `jmods`.
