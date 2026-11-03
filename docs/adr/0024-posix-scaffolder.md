# 0024. POSIX scaffolder with thin agent skills

Status: accepted (2026-11-03)

## Context
Agents must start from correct wiring. A Gradle task generator is slow and clashes with the configuration cache.

## Decision
`scripts/new-feature.sh <name> [--screen <Name>]` copies `scripts/templates/feature/` with `sed` substitution, registers modules, and generates Contract, VM, Route/Screen, previews, a Roborazzi test, a fake repository and a VM test. `.agents/skills/{add-feature,add-screen,release}` (symlinked to `.claude/skills`) only wrap the scripts. `scripts/install-skills.sh` installs the Android CLI skills.

## Consequences
CI generates a throwaway feature and runs `ciCheck`, so templates can't rot.
