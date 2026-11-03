# 0016. Roborazzi screenshot tests in androidHostTest

Status: accepted (2026-11-03)

## Context
Compose Preview Screenshot Testing's standalone plugin is unmaintained. Roborazzi supports Android-KMP host tests but not wasm.

## Decision
Roborazzi + ATF accessibility checks in each `presentation` `androidHostTest`. Matrix: phone, foldable, tablet and desktop × light/dark + font scale 2.0. Goldens in plain Git (not LFS).

## Consequences
No pixel goldens for web: a wasm `runComposeUiTest` smoke test covers it. Keep the matrix small per screen to limit repo growth.
