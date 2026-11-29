# 0032. fastlane metadata layout as store metadata source

Status: accepted (2026-11-03)

## Context
v2 chose Triple-T, but F-Droid supports the fastlane layout best, IzzyOnDroid and fastlane supply read it, and it is the layout FOSS Android apps commonly use.

## Decision
`fastlane/metadata/android/<locale>/` is the single source for listing text, images and `changelogs/<versionCode>.txt` (written by git-cliff). No Gradle plugin and no Ruby tooling.

## Consequences
Gradle Play Publisher dropped. Play publishing is a documented adaptation point.
