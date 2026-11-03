# 0005. JDK 25 toolchain, bytecode target 21

Status: accepted (2026-11-03)

## Context
The user wants the newest compatible JVM. Gradle supports a Java 25 toolchain since 9.1 and AGP 9.5 has fixed JDK 25 issues, but Android `targetCompatibility = 25` through D8/R8 is unverified.

## Decision
Foojay-provisioned JDK 25 runs Gradle and the compilers (local and CI). Bytecode target is 21 for Android and `jvm()`.

## Consequences
Spike S12 tests target 25 and an F-Droid build on a distro JDK 25. If S12 passes, the target moves to 25 under the freshness policy; if it fails, it stays at 21 with a catalog comment.
