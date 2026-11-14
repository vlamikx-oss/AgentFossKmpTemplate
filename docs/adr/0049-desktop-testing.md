# 0049. Desktop testing: shared UI tests and a packaged-app smoke test

Status: accepted (2026-11-14)

## Context
Roborazzi's desktop support is experimental. `runComposeUiTest` on the JVM renders offscreen with the desktop renderer. Some problems, such as a bundled Java runtime that lacks a module, show only in the packaged app.

## Decision
Shared UI tests on the JVM cover desktop behaviour. Android-host Roborazzi goldens stay the only visual gate, including the desktop-size layout, and there are no desktop goldens. `verify` starts the packaged desktop app on a virtual display with a smoke-test flag; it must draw its first frame and exit cleanly.

## Consequences
Desktop-specific rendering isn't pixel-checked. Spikes S13 (UI tests without a display) and S14 (packaged app on a virtual display) confirm the setup.
