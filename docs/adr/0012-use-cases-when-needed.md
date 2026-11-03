# 0012. Use cases only when needed

Status: accepted (2026-11-03)

## Context
Pass-through use cases add noise, but necessity can't be checked mechanically.

## Decision
Create a use case only when logic spans repositories or is non-trivial. Konsist `[AF-DOMAIN-01]` enforces shape and placement: a single `operator fun invoke`, in `domain`, no framework imports.

## Consequences
Necessity is a review concern: the one documented exception to "every rule has a check".
