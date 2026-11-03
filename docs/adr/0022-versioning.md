# 0022. Version literals validated against a formula

Status: accepted (2026-11-03)

## Context
A derived versionCode is rigid (no re-uploads). A manual one gets forgotten.

## Decision
`version.properties` holds `versionName` and `versionCode` literals, and Gradle computes nothing. Convention: `versionCode = MAJOR*1_000_000 + MINOR*1_000 + PATCH`. `ciRelease` fails on a formula mismatch or a tag ≠ `versionName`. git-cliff writes CHANGELOG.md (Keep a Changelog) and `fastlane/.../changelogs/<versionCode>.txt`.

## Consequences
Readable by any tool. Adaptation points: drop the check for hotfix codes, or add release-please.
