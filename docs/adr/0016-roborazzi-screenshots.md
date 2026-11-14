# 0016. Roborazzi screenshot tests in androidHostTest

Status: accepted (2026-11-03), amended 2026-11-14 by ADR-0040 and ADR-0049

## Context
Compose Preview Screenshot Testing's standalone plugin is unmaintained. Roborazzi supports Android-KMP host tests; its desktop support is experimental.

## Decision
Roborazzi + ATF accessibility checks in each `presentation` `androidHostTest`. Matrix: phone, foldable, tablet and desktop × light/dark + font scale 2.0. Goldens in plain Git (not LFS).

## Consequences
No desktop goldens: shared UI tests on the JVM cover desktop behaviour (ADR-0049). Keep the matrix small per screen to limit repo growth.
