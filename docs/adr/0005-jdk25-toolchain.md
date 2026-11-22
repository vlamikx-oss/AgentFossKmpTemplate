# 0005. JDK 25 toolchain and bytecode target

Status: accepted (2026-11-03), amended 2026-11-14 by ADR-0047, amended 2026-11-16 on the JDK that runs Gradle, amended
2026-11-22 by spike S12 (bytecode target 25)

## Context
The user wants the newest compatible JVM. Gradle supports a Java 25 toolchain since 9.1 and AGP 9.5 has fixed JDK 25 issues, but Android `targetCompatibility = 25` through D8/R8 is unverified.

## Decision
A foojay-provisioned JDK 25 toolchain runs the compilers, locally and in CI. Bytecode target is 25 for Android and `jvm()` (21 until spike S12 passed). No JDK vendor is pinned.

Gradle itself runs on JDK 25 too, on every machine. `gradle/gradle-daemon-jvm.properties` says so, and it wins over `JAVA_HOME`. It names a version and no vendor, so any JDK 25 on the machine will do. If there is none, Gradle downloads the build the file links to.

## Consequences
Spike S12 passed on 2026-11-22, so the target is 25 under the freshness policy. D8 and R8 (AGP 9.5.1) take class files of version 69, and the minified app runs. The release built on Debian trixie's packaged `openjdk-25-jdk-headless` (25.0.5.1), as F-Droid's build server would, is byte-identical to one built on Temurin 25.0.4. The desktop app bundles its own Java runtime, so users never need a JDK 25 themselves. Desktop packaging ignores the toolchain and uses the JDK that runs Gradle, so CI runs Gradle on JDK 25 (ADR-0047).

Android Studio (Panda 1 and later) uses that file by default, and it generated it the first time it opened the project. The file is committed, so a new clone or worktree doesn't differ from the others, and local builds, CI and desktop packaging all run Gradle on the same Java version. `./gradlew updateDaemonJvm` refreshes the download links.
