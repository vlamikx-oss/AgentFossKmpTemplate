# 0005. JDK 25 toolchain, bytecode target 21

Status: accepted (2026-11-03), amended 2026-11-14 by ADR-0047

## Context
The user wants the newest compatible JVM. Gradle supports a Java 25 toolchain since 9.1 and AGP 9.5 has fixed JDK 25 issues, but Android `targetCompatibility = 25` through D8/R8 is unverified.

## Decision
A foojay-provisioned JDK 25 toolchain runs the compilers, locally and in CI. Bytecode target is 21 for Android and `jvm()`. No JDK vendor is pinned.

## Consequences
Spike S12 tests target 25 and an F-Droid build on a distro JDK 25. If S12 passes, the target moves to 25 under the freshness policy; if it fails, it stays at 21 with a catalog comment. Desktop packaging ignores the toolchain and uses the JDK that runs Gradle, so CI runs Gradle on JDK 25 (ADR-0047).
