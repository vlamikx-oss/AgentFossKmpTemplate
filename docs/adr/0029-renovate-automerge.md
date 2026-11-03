# 0029. Renovate via the Mend app with selective automerge

Status: accepted (2026-11-03)

## Context
Newest-stable policy needs frequent updates. Coupled toolchain groups break builds.

## Decision
`renovate.json5`: `config:recommended`, stable only. Groups `kotlin` (Kotlin+KSP+Metro), `agp`, `compose-multiplatform`, `androidx-room`. Dependency Dashboard on. Automerge minor/patch on green `verify`, except the kotlin/agp/CMP groups and pre-releases. Majors are never automerged.

## Consequences
Low-risk updates land unattended. Coupled updates get human review.
