# 0046. Flathub recipe in the docs, not built in CI

Status: withdrawn (2026-11-28) by ADR-0063

## Context
Flathub is the main Linux app store. It requires FOSS apps to build from source with no network, using a pre-generated list of every dependency, and that list changes on each dependency update.

## Decision
`docs/RELEASING.md` holds a Flatpak manifest recipe, next to the F-Droid recipe: an offline Gradle build fed by `flatpak-gradle-generator` sources, with the Android modules left out of that build (amended below: they are configured, not built). CI doesn't build it.

## Consequences
The recipe can go stale between releases. Building it in CI would mean regenerating the dependency list on every Renovate update.

## Amendment (2026-11-28): ticket 25
- The Android modules aren't taken out of the build. With no Android SDK at all, `./gradlew
  :app:desktop:createReleaseDistributable` on Temurin 25 configures every module, the Android ones included, and builds
  only the desktop app: AGP needs no SDK until an Android task runs. So the recipe runs that one task, and the
  dependency list holds AGP's files, which the configuration needs, but no Android SDK.
- `flatpak-gradle-generator` is applied by an init script, so the build carries no Flatpak plugin. Its task covers one
  project, so the script applies it to every project, `build-logic` included, and `jq` merges the lists. It needs
  `--no-configuration-cache`.
- The offline build puts the downloaded files first in every build of the composite with a second init script, and the
  Gradle distribution is a source of its own, at the wrapper's checksum.
- Only the step without the SDK is checked; the offline Flatpak build isn't run anywhere.
