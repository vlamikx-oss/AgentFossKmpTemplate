# 0020. Releases go to GitHub Releases; no store upload

Status: accepted (2026-11-03)

## Context
Fastlane tooling and Gradle Play Publisher were dropped. F-Droid and IzzyOnDroid build or fetch on their own.

## Decision
`ciRelease` builds a signed universal APK + AAB, the web zip and a CycloneDX SBOM. `scripts/ci/publish-release.sh` runs `gh release create`, and build provenance is attested. `docs/RELEASING.md` holds an F-Droid recipe.

## Consequences
Play publishing is an adaptation point: fastlane supply (same metadata layout), manual upload, or GPP with a copy task.
