---
name: release
description: Cuts a release of the app with the release scripts, as docs/RELEASING.md describes. Use when asked to release, publish, tag or bump the version of the app.
---

# Release

Follow "Cutting a release" in `docs/RELEASING.md`, step by step. The commands it runs are:

1. `scripts/ci/install-tool.sh git-cliff`, once, then `scripts/ci/changelog.sh`.
2. `./gradlew ciRelease`, with the signing variables set. If it fails, do what the `Fix:` of each `[AF-RELEASE-…]`
   line says.

Pushing the tag publishes the release, so ask the user before you push it.
