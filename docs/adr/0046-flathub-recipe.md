# 0046. Flathub recipe in the docs, not built in CI

Status: accepted (2026-11-14)

## Context
Flathub is the main Linux app store. It requires FOSS apps to build from source with no network, using a pre-generated list of every dependency, and that list changes on each dependency update.

## Decision
`docs/RELEASING.md` holds a Flatpak manifest recipe, next to the F-Droid recipe: an offline Gradle build fed by `flatpak-gradle-generator` sources, with the Android modules left out of that build. CI doesn't build it.

## Consequences
The recipe can go stale between releases. Building it in CI would mean regenerating the dependency list on every Renovate update.
