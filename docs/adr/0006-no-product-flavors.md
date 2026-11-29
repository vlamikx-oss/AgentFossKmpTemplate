# 0006. No product flavors

Status: accepted (2026-11-03)

## Context
Apps that ship both a FOSS build and a Google Play build often split them into foss/gms flavors. The template has no Play-only features and no store upload.

## Decision
A single variant set (debug/release), with no flavors.

## Consequences
Simpler build and CI. Apps that need Play-only SDKs add a `play` flavor themselves (documented adaptation point).
