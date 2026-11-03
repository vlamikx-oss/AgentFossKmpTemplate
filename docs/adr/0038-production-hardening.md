# 0038. R8, accessibility, updates and coverage

Status: accepted (2026-11-03)

## Context
Production apps need minify safety, accessibility and quality gates. Play-only APIs conflict with FOSS.

## Decision
Rely on library consumer R8 rules, verified by a Maestro smoke test on the minified APK in `verify`. ATF checks on every Roborazzi capture plus one keyboard-only UI test per screen. No in-app update or review. Kover 70% on domain, data and ViewModels.

## Consequences
An emulator job in CI (slower verify). Updates come via F-Droid/IzzyOnDroid.
