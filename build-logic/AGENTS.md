# build-logic/

The convention plugins. A module's build script applies one and adds dependencies; logic lives here, in Kotlin, never
in a module's `build.gradle.kts` or in a workflow file (`[AF-CI-01]`).

## Plugin map (registered in `build-logic/convention/build.gradle.kts`)

- `agentfoss.kmp.library`: Android and JVM targets, common tests on the JVM (ADR-0003, ADR-0044).
- `agentfoss.kmp.compose`: Compose Multiplatform and its resources. `agentfoss.android.hosttest`: Android host tests.
- `agentfoss.feature.api`, `.domain`, `.data`, `.presentation`: one per Layer, each with what that Layer may use.
- `agentfoss.screenshots`: Roborazzi with accessibility checks. `agentfoss.metro`: Metro DI.
- `agentfoss.apollo`: GraphQL operations. `agentfoss.apollo.schema`: the schema, in `core:network`.
- `agentfoss.serialization`: kotlinx.serialization outside a Feature. `agentfoss.room`: Room, with KSP.
- A module applies only these, never a third-party plugin by its ID: the plugins are on this build's classpath.
- `agentfoss.android.application`, `agentfoss.desktop.application`, `agentfoss.baselineprofile`: the apps.
- `agentfoss.quality`, root only: the checks across modules, `ciCheck` and the Layer rules.
- `agentfoss.architecture.tests`: the Konsist source rules in `architecture-tests`.

## Rules and checks

- Every rule is declared once, in `AgentRules.kt`. Adding one: declare it, make its check fail with its `message`,
  plant a violation in `scripts/ci/selftest-rules.sh`, and run `./gradlew generateRulesDoc` (`[AF-DOCS-01]`).
- A check joins `ciCheck` through `ciCheck(task)` in `CiCheck.kt`.
- Tasks stay configuration-cache safe: nothing reads `project` while a task runs.
- The checks have TestKit tests in `build-logic/convention/src/test/`, which `ciCheck` runs.

## Adding a dependency

1. Add the version and the library or plugin to `gradle/libs.versions.toml`; a build script names no version.
2. If it has to move with others (Kotlin with KSP, Metro and the Compose compiler; AGP; Room with SQLite), add it to
   that group in `renovate.json5`. Renovate automerges minor and patch updates outside those groups (ADR-0029).
3. Raise `android-minSdk` if it needs more (`[AF-BUILD-01]`), and record the dependency in an ADR.
4. For the desktop app, run `./gradlew :app:desktop:suggestRuntimeModules` and `./gradlew ciDesktopSmoke`
   (`[AF-RELEASE-06]`).
