# 0024. POSIX scaffolder with thin agent skills

Status: accepted (2026-11-03)

## Context
Agents must start from correct wiring. A Gradle task generator is slow and clashes with the configuration cache.

## Decision
`scripts/new-feature.sh <name> [--screen <Name>]` copies `scripts/templates/feature/` with `sed` substitution, registers modules, and generates Contract, VM, Route/Screen, previews, a Roborazzi test, a fake repository and a VM test. `.agents/skills/{add-feature,add-screen,release}` (symlinked to `.claude/skills`) only wrap the scripts. `scripts/install-skills.sh` installs the Android CLI skills.

## Consequences
CI generates a throwaway feature and runs `ciCheck`, so templates can't rot (`scripts/ci/check-scaffolder.sh`, the `scaffolder` job).

- A Feature name is `[a-z][a-z0-9]*`, because it becomes a package segment; screen names are PascalCase. Both are capped (20 and 24) so the generated lines fit ktlint's 120 columns.
- Each screen has its own key file with its own `SerializersModule` container and its own entry installer, so adding a screen only adds files. The only edits are appended strings and, for a new Feature, `settings.gradle.kts` and `app/shared`.
- A new Feature's first screen loads from the Feature's repository. A screen added to an existing Feature can't know that repository's API, so it has no repository: a text field and a back arrow, which shows a side effect.
- The base package is read from `BASE_PACKAGE` in build-logic, so renaming the package (ticket 22) changes it in one place.
- Kotlin templates end in `.template`, so ktlint, detekt and Konsist don't read them. The script runs `spotlessApply` on its output, which orders the imports for any base package, and records the new screen's goldens.
