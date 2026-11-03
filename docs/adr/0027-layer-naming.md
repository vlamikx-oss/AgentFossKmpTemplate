# 0027. Layer naming: presentation; singular feature package

Status: accepted (2026-11-03)

## Context
`ui` would collide with the `core:ui` module.

## Decision
Feature layers are `api`/`domain`/`data`/`presentation`. Packages are `com.example.<app>.feature.<x>.<layer>`. The directory is `features/`.

## Consequences
Clean Architecture vocabulary, recorded in GLOSSARY.md.
