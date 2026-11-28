---
name: add-screen
description: Adds a screen (NavKey, Contract, ViewModel, Route, Screen, previews and tests) to an existing Feature with scripts/new-feature.sh. Use when asked to add a screen, a page or a destination to a feature.
---

# Add a screen

Scaffold, don't improvise (ADR-0024). The script writes the wiring; you write what the screen does.

1. Run `scripts/new-feature.sh <feature> --screen <Screen>` from the repository root. If it refuses, do what its
   `Fix:` says and run it again.
2. Do the steps it prints under `Next:`.
3. Run `./gradlew ciCheck` and fix what it reports with the `Fix:` of each `[AF-…]` line.
