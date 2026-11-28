---
name: add-feature
description: Adds a new Feature (its api, domain, data and presentation modules and a first screen) with scripts/new-feature.sh. Use when asked to add, create or scaffold a feature, a module or a new area of the app.
---

# Add a Feature

Scaffold, don't improvise (ADR-0024). The script writes the wiring; you write what the Feature does.

1. Run `scripts/new-feature.sh <feature> [--screen <Screen>]` from the repository root. If it refuses, do what its
   `Fix:` says and run it again.
2. Do the steps it prints under `Next:`.
3. Run `./gradlew ciCheck` and fix what it reports with the `Fix:` of each `[AF-…]` line.
