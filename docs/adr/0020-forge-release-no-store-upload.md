# 0020. Releases go to GitHub Releases; no store upload

Status: accepted (2026-11-03), amended 2026-11-14 by ADR-0040 and ADR-0045

## Context
Fastlane tooling and Gradle Play Publisher were dropped. F-Droid and IzzyOnDroid build or fetch on their own.

## Decision
`ciRelease` builds a signed universal APK + AAB, the desktop `.deb`, `.rpm` and `.tar.gz` (ADR-0045), and a CycloneDX SBOM. `scripts/ci/publish-release.sh` runs `gh release create`, and build provenance is attested. `docs/RELEASING.md` holds an F-Droid recipe and a Flathub recipe (ADR-0046).

## Consequences
Play publishing is an adaptation point: fastlane supply (same metadata layout), manual upload, or GPP with a copy task.
