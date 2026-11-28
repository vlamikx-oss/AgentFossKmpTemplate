---
name: release
description: Cuts a release of the app with the release scripts, as docs/RELEASING.md describes. Use when asked to release, publish, tag or bump the version of the app.
---

# Release

Do "Cutting a release" in `docs/RELEASING.md`, step by step. Its commands are `scripts/ci/changelog.sh` and
`./gradlew ciRelease`; when one fails, do what the `Fix:` of each `[AF-RELEASE-…]` line says.
