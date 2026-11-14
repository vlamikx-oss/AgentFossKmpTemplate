# 0034. Reproducible builds vs baseline profiles

Status: accepted (2026-11-03), amended 2026-11-14 by ADR-0045

## Context
F-Droid documents non-reproducible `baseline.prof`. AniHyou's `dexLayoutOptimization = true` takes the risky dex-rewriting path.

## Decision
Keep baseline profiles with `dexLayoutOptimization = false`. `-Pagentfoss.reproducible=true` disables every `*ArtProfile*` task, and the F-Droid recipe sets it. `ciRelease` with the flag builds twice and runs `apksigcopier compare`.

## Consequences
Release CI is slower. Builds with the reproducible flag carry no startup profile. This covers the Android APK only; desktop packages aren't checked for reproducibility (ADR-0045).
