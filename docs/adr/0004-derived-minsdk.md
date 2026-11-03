# 0004. minSdk derived from dependencies, enforced mechanically

Status: accepted (2026-11-03)

## Context
Policy: newest stable everything. minSdk must never block an upgrade, and Renovate can't detect minSdk conflicts.

## Decision
minSdk = max minSdk of all dependencies. `checkMinSdkFloor` (in `ciCheck`) reads resolved AAR manifests and prints `[AF-BUILD-01] raise android-minSdk ... from X to Y (required by g:a:v)`. Lint `ObsoleteSdkInt`/`NewApi` are errors. `tools:overrideLibrary` is banned (`[AF-BUILD-02]`).

## Consequences
Upgrades may drop old devices, so record each bump in CHANGELOG. Dead SDK checks fail CI after a bump and must be deleted.
