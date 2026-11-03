# 0018. No crash reporting or telemetry

Status: accepted (2026-11-03)

## Context
FOSS-first, with F-Droid anti-feature and privacy concerns.

## Decision
No telemetry or crash SDKs. `PRIVACY.md` says no data is collected. Release builds log only at Warn and above via Kermit to logcat/console. Opt-in ACRA with self-hosted Acrarium is a documented adaptation point.

## Consequences
Bugs come from user reports. Apps can add ACRA without an anti-feature.
